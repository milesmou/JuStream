package netproxy

import (
	"context"
	"fmt"
	"io"
	"net/http"
	"net/url"
	"strings"
	"time"
)

const releaseHeaderTimeout = 3 * time.Second

var githubReleaseMirrors = [...]string{"gh-proxy.com", "ghproxy.net"}

// Public release files can go through a third party without forwarding credentials.
func isJuStreamRelease(req *http.Request) bool {
	u := req.URL
	if req.Method != http.MethodGet || (req.Body != nil && req.Body != http.NoBody) ||
		u.Scheme != "https" || u.Host != "github.com" || u.User != nil || u.RawQuery != "" ||
		req.Header.Get("Authorization") != "" || req.Header.Get("Cookie") != "" || req.Header.Get("Proxy-Authorization") != "" {
		return false
	}
	asset, ok := strings.CutPrefix(u.EscapedPath(), "/milesmou/JuStream/releases/")
	parts := strings.Split(asset, "/")
	return ok && len(parts) == 3 && parts[2] != "" &&
		(parts[0] == "latest" && parts[1] == "download" || parts[0] == "download" && parts[1] != "")
}

func (m *releaseMirror) getJuStreamRelease(req *http.Request) (*http.Response, error) {
	for _, host := range githubReleaseMirrors {
		if err := req.Context().Err(); err != nil {
			return nil, err
		}
		resp, err := m.getReleaseFrom(req, host, releaseHeaderTimeout)
		if err == nil && (resp.StatusCode == http.StatusOK || resp.StatusCode == http.StatusPartialContent) {
			return resp, err
		}
		if resp != nil {
			resp.Body.Close()
		}
	}
	if err := req.Context().Err(); err != nil {
		return nil, err
	}
	return m.getReleaseFrom(req, "github.com", releaseHeaderTimeout)
}

// Follow redirects within each attempt so a broken redirect or CDN response
// can fall through to the next mirror. Limit the wait for headers only.
func (m *releaseMirror) getReleaseFrom(req *http.Request, host string, timeout time.Duration) (*http.Response, error) {
	ctx, cancel := context.WithCancel(req.Context())
	r := req.Clone(ctx)
	if host != "github.com" {
		r.URL = &url.URL{
			Scheme:  "https",
			Host:    host,
			Path:    "/https://github.com" + req.URL.Path,
			RawPath: "/https://github.com" + req.URL.EscapedPath(),
		}
	}
	r.Host = ""
	client := http.Client{Transport: m.rt, CheckRedirect: func(next *http.Request, via []*http.Request) error {
		if len(via) < 10 && next.URL.Scheme == "https" && next.URL.User == nil {
			switch next.URL.Host {
			case host, "github.com", "release-assets.githubusercontent.com", "objects.githubusercontent.com", "github-releases.githubusercontent.com":
				return nil
			}
		}
		return fmt.Errorf("unexpected release redirect from %s", host)
	}}
	timer := time.AfterFunc(timeout, cancel)
	resp, err := client.Do(r)
	if !timer.Stop() {
		if resp != nil && err == nil {
			resp.Body.Close()
		}
		cancel()
		return nil, fmt.Errorf("%s: no release response within %s", host, timeout)
	}
	if err != nil {
		cancel()
		return nil, err
	}
	if resp.StatusCode == http.StatusOK && strings.HasPrefix(strings.ToLower(resp.Header.Get("Content-Type")), "text/html") {
		resp.Body.Close()
		cancel()
		return nil, fmt.Errorf("%s: received an HTML page instead of a release asset", host)
	}
	resp.Body = releaseBody{resp.Body, cancel}
	return resp, nil
}

type releaseBody struct {
	io.ReadCloser
	cancel context.CancelFunc
}

func (b releaseBody) Close() error {
	defer b.cancel()
	return b.ReadCloser.Close()
}
