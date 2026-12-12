package app

import (
	"testing"
	"time"

	"github.com/egoist/mygo/ui"
)

func TestHGPictureFreezeRecovery(t *testing.T) {
	p := &streamPlayer{engine: &ui.VideoPlayer{}}
	hp := &hgPlayer{pl: players{vp: p}}
	a := &app{hg: &hgApp{player: hp}}
	start := time.Now()
	for i := 0; i <= 4; i++ {
		now := start.Add(time.Duration(i) * 500 * time.Millisecond)
		pos := 10*time.Second + now.Sub(start)
		p.watchState(now, true, false, true, pos, 42)
		a.hgTickAt(hp, pos, time.Minute, now)
		if hp.seeking != (i == 4) {
			t.Fatalf("tick %d seeking=%v", i, hp.seeking)
		}
	}
	if hp.seekTarget != 12*time.Second || !hp.pictureWatch.recovered {
		t.Fatalf("expected one resync at 12s, got %v", hp.seekTarget)
	}
	hp.seeking = false
	for i := 3; i <= 5; i++ {
		now := start.Add(time.Duration(i) * time.Second)
		pos := 10*time.Second + now.Sub(start)
		p.watchState(now, true, false, true, pos, 42)
		if hp.pictureFrozen(now, pos, time.Minute) != (i == 5) || !hp.pictureWatch.recovered {
			t.Fatalf("unexpected retry state at %ds", i)
		}
	}
	p.watchState(start.Add(6*time.Second), true, false, true, 16*time.Second, 43)
	if hp.pictureFrozen(p.lastUpdate, p.lastPos, time.Minute) || hp.pictureWatch.recovered {
		t.Fatal("new picture did not clear recovery")
	}
}

func TestHGPictureFreezeGuards(t *testing.T) {
	for _, mode := range []string{"playing", "paused", "dragging", "seeking", "buffering", "muted", "hidden", "end", "stopped", "startup"} {
		t.Run(mode, func(t *testing.T) {
			p := &streamPlayer{engine: &ui.VideoPlayer{}}
			hp := &hgPlayer{pl: players{vp: p}}
			now := time.Now()
			for i := 0; i <= 8; i++ {
				now = now.Add(500 * time.Millisecond)
				pos, pictures := time.Duration(i)*500*time.Millisecond, uint64(1)
				if mode == "playing" {
					pictures += uint64(i)
				}
				if mode == "startup" {
					pictures = 0
				}
				if mode == "stopped" {
					pos = time.Second
				}
				if mode == "hidden" {
					now = now.Add(time.Second)
				}
				if mode == "end" {
					pos = 59*time.Second + pos/5
				}
				hp.paused, hp.dragging, hp.seeking = mode == "paused", mode == "dragging", mode == "seeking"
				p.watchState(now, true, mode == "buffering", mode != "muted", pos, pictures)
				if hp.pictureFrozen(now, pos, time.Minute) {
					t.Fatalf("false stall at tick %d", i)
				}
			}
		})
	}
}
