package core

import (
	"context"
	"net/http"
	"net/http/httptest"
	"os"
	"path/filepath"
	"testing"

	"douyin/internal/dy"
	"douyin/internal/media"
)

// An FLV-only live room plays through the TV's FLV-to-HLS proxy.
func TestPlayLiveFLVOnlyRoom(t *testing.T) {
	flv, err := os.ReadFile(filepath.Join("..", "..", "testdata", "flv", "avc_aac.flv"))
	if err != nil {
		t.Fatal(err)
	}
	srv := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, _ *http.Request) {
		w.Header().Set("Content-Type", "video/x-flv")
		_, _ = w.Write(flv)
	}))
	defer srv.Close()
	v := dy.Video{ID: "live:1", Live: &dy.Live{RoomID: "1", Streams: []dy.LiveStream{{Name: "原画", FLV: srv.URL + "/s_or4.flv"}}}}
	scope := newScope(&env{})
	defer scope.release()
	var s PlaySession
	if err := playLive(context.Background(), scope, &s, v, "原画", media.StreamOptions{}); err != nil {
		t.Fatalf("playLive: %v", err)
	}
	if s.StreamURL == "" || len(s.Qualities) != 1 || !s.Qualities[0].Active {
		t.Fatalf("stream %q, qualities %+v", s.StreamURL, s.Qualities)
	}
}
