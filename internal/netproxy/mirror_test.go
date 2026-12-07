package netproxy

import (
	"context"
	"errors"
	"io"
	"net/http"
	"slices"
	"strings"
	"testing"
	"time"
)

type fakeRT struct{ got []string }

func (f *fakeRT) RoundTrip(req *http.Request) (*http.Response, error) {
	f.got = append(f.got, req.URL.String())
	if req.URL.Host == releaseHost {
		return nil, errors.New("connection reset by peer")
	}
	return &http.Response{StatusCode: 200, Body: io.NopCloser(strings.NewReader("ok")), Request: req}, nil
}

type roundTripFunc func(*http.Request) (*http.Response, error)

func (f roundTripFunc) RoundTrip(req *http.Request) (*http.Response, error) { return f(req) }

func TestJuStreamReleaseFallsBackThroughMirrorsAndRedirects(t *testing.T) {
	const asset = "https://github.com/milesmou/JuStream/releases/download/v0.2.93/test%20asset.zip"
	const cdn = "https://release-assets.githubusercontent.com/test.zip"
	var got []string
	client := http.Client{Transport: WithReleaseMirror(roundTripFunc(func(req *http.Request) (*http.Response, error) {
		got = append(got, req.URL.String())
		resp := &http.Response{StatusCode: http.StatusOK, Header: make(http.Header), Body: io.NopCloser(strings.NewReader("asset"))}
		switch req.URL.Host {
		case "gh-proxy.com":
			resp.StatusCode = http.StatusFound
			resp.Header.Set("Location", cdn)
		case "release-assets.githubusercontent.com":
			resp.StatusCode = http.StatusBadGateway
		case "ghproxy.net":
			resp.Header.Set("Content-Type", "text/html; charset=utf-8")
		}
		return resp, nil
	}))}
	resp, err := client.Get(asset)
	if err != nil {
		t.Fatal(err)
	}
	defer resp.Body.Close()
	want := []string{"https://gh-proxy.com/" + asset, cdn, "https://ghproxy.net/" + asset, asset}
	if resp.StatusCode != http.StatusOK || !slices.Equal(got, want) {
		t.Fatalf("status = %d, requests = %v, want %v", resp.StatusCode, got, want)
	}
}

func TestJuStreamReleasePassesThroughPrivateRequests(t *testing.T) {
	const asset = "https://github.com/milesmou/JuStream/releases/latest/download/SHA256SUMS"
	for _, header := range []string{"Authorization", "Cookie", "Proxy-Authorization"} {
		req, err := http.NewRequest(http.MethodGet, asset, nil)
		if err != nil {
			t.Fatal(err)
		}
		req.Header.Set(header, "credential")
		if isJuStreamRelease(req) {
			t.Errorf("request with %s would be forwarded to a mirror", header)
		}
	}
}

func TestJuStreamReleaseHeaderTimeoutDoesNotLimitDownloadBody(t *testing.T) {
	req, err := http.NewRequestWithContext(t.Context(), http.MethodGet, "https://github.com/milesmou/JuStream/releases/latest/download/SHA256SUMS", nil)
	if err != nil {
		t.Fatal(err)
	}
	const timeout = 20 * time.Millisecond
	m := releaseMirror{roundTripFunc(func(r *http.Request) (*http.Response, error) {
		<-r.Context().Done()
		return nil, r.Context().Err()
	})}
	if _, err := m.getReleaseFrom(req, "gh-proxy.com", timeout); err == nil || !strings.Contains(err.Error(), "no release response") {
		t.Fatalf("expected header timeout, got %v", err)
	}
	var bodyCtx context.Context
	m.rt = roundTripFunc(func(r *http.Request) (*http.Response, error) {
		bodyCtx = r.Context()
		return &http.Response{StatusCode: http.StatusOK, Body: io.NopCloser(strings.NewReader("asset"))}, nil
	})
	resp, err := m.getReleaseFrom(req, "gh-proxy.com", 5*timeout)
	if err != nil {
		t.Fatal(err)
	}
	defer resp.Body.Close()
	select {
	case <-bodyCtx.Done():
		t.Fatal("request canceled before the response body was closed")
	case <-time.After(6 * timeout):
	}
	resp.Body.Close()
	if bodyCtx.Err() == nil {
		t.Fatal("closing the response did not cancel its context")
	}
}

func TestReleaseMirrorRetriesOnGitHub(t *testing.T) {
	for _, tc := range []struct{ url, want string }{
		{"https://dl.imclawd.tech/mydouyin/update-windows-amd64.json", "https://github.com/milesmou/JuStream/releases/latest/download/update-windows-amd64.json"},
		{"https://dl.imclawd.tech/mydouyin/mydouyin-0.2.76-to-0.2.77-windows-amd64.delta", "https://github.com/milesmou/JuStream/releases/latest/download/mydouyin-0.2.76-to-0.2.77-windows-amd64.delta"},
		{"https://dl.imclawd.tech/mydouyin/tvbox-engine.json", "https://github.com/margbug01/xiugou-tv/releases/latest/download/tvbox-engine.json"},
		{"https://dl.imclawd.tech/mydouyin/SHA256SUMS", "https://github.com/milesmou/JuStream/releases/latest/download/SHA256SUMS"},
		{"https://dl.imclawd.tech/mydouyin/mydouyin-tv-api22-0.2.91-armeabi-v7a.apk", "https://github.com/milesmou/JuStream/releases/latest/download/mydouyin-tv-api22-0.2.91-armeabi-v7a.apk"},
		{"https://dl.imclawd.tech/mydouyin/hg-playback.json", ""},
	} {
		f := &fakeRT{}
		req, _ := http.NewRequest(http.MethodGet, tc.url, nil)
		resp, err := WithReleaseMirror(f).RoundTrip(req)
		if tc.want == "" {
			if err == nil || len(f.got) != 1 {
				t.Errorf("%s: want the original error and no retry, got err=%v requests=%v", tc.url, err, f.got)
			}
			continue
		}
		if err != nil || resp.StatusCode != 200 || len(f.got) != 2 || f.got[1] != tc.want {
			t.Errorf("%s: err=%v requests=%v, want retry on %s", tc.url, err, f.got, tc.want)
		}
	}
}
