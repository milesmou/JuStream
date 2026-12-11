package app

import (
	"context"
	"fmt"
	"net/http"
	"net/http/httptest"
	"testing"
	"time"

	"douyin/internal/media"
	"douyin/internal/plugin"
)

func TestDongpianProbesDirectLinesConcurrently(t *testing.T) {
	t.Parallel()
	slowStarted := make(chan struct{})
	slowCanceled := make(chan struct{})
	srv := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		if r.Header.Get("Range") != "bytes=0-1023" || r.Header.Get("Referer") != "https://www.dongpian.ai/" {
			t.Error("probe did not send the expected request headers")
		}
		switch r.URL.Path {
		case "/slow":
			close(slowStarted)
			<-r.Context().Done()
			close(slowCanceled)
		case "/fast":
			// This line can only respond while the slow line is in flight.
			select {
			case <-slowStarted:
				w.Header().Set("Content-Type", "application/vnd.apple.mpegurl")
				fmt.Fprint(w, "#EXTM3U\n")
			case <-r.Context().Done():
			}
		default:
			t.Errorf("unexpected probe of %s", r.URL.Path)
			w.WriteHeader(http.StatusInternalServerError)
		}
	}))
	defer srv.Close()

	lines := []plugin.LineOption{
		{ID: "current", URL: srv.URL + "/current"},
		{ID: "official", URL: srv.URL + "/official", ResolveRequired: true},
		{ID: "slow", URL: srv.URL + "/slow"},
		{ID: "slow-alias", URL: srv.URL + "/slow"},
		{ID: "fast", URL: srv.URL + "/fast"},
	}
	winner, ok := fastestDongpianLine(context.Background(), lines, lines[0].URL, media.StreamOptions{
		Client: srv.Client(), Headers: map[string]string{"Referer": "https://www.dongpian.ai/"},
	})
	if !ok || winner.ID != "fast" {
		t.Fatalf("winner = %q, ok = %v; want fast", winner.ID, ok)
	}
	select {
	case <-slowCanceled:
	case <-time.After(3 * time.Second):
		t.Fatal("the slow probe was not canceled")
	}
}
