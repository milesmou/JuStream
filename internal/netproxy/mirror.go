package netproxy

import (
	"net/http"
	"net/url"
	"strings"
)

// releaseHost and releasePath are where MyDouyin publishes its signed
// release files (Cloudflare R2). Some mainland networks reset connections to
// it (#87), so a failed GET of a known file is tried again on GitHub, where
// every release is published too. Signatures and SHA-256 sums are checked by
// the callers, so the file's origin does not matter.
const (
	releaseHost = "dl.imclawd.tech"
	releasePath = "/mydouyin/"
)

// releaseMirrors maps a file name prefix to the GitHub repository whose
// latest release carries the same file.
var releaseMirrors = []struct{ prefix, repo string }{
	{"update-", "milesmou/JuStream"},
	{"mydouyin-", "milesmou/JuStream"},
	{"SHA256SUMS", "milesmou/JuStream"}, // the TV's update check (#304)
	{"tvbox-engine", "margbug01/xiugou-tv"},
}

// WithReleaseMirror tries acceleration mirrors for public JuStream release
// assets and retains the legacy R2 fallback for older release URLs.
func WithReleaseMirror(rt http.RoundTripper) http.RoundTripper {
	return releaseMirror{rt}
}

type releaseMirror struct{ rt http.RoundTripper }

func (m releaseMirror) RoundTrip(req *http.Request) (*http.Response, error) {
	if isJuStreamRelease(req) {
		return m.getJuStreamRelease(req)
	}
	resp, err := m.rt.RoundTrip(req)
	if err == nil || req.Method != http.MethodGet || req.Context().Err() != nil {
		return resp, err
	}
	alt := githubMirror(req.URL)
	if alt == nil {
		return resp, err
	}
	r := req.Clone(req.Context())
	r.URL, r.Host = alt, ""
	return m.rt.RoundTrip(r)
}

func githubMirror(u *url.URL) *url.URL {
	if u.Host != releaseHost || !strings.HasPrefix(u.Path, releasePath) {
		return nil
	}
	name := strings.TrimPrefix(u.Path, releasePath)
	if name == "" || strings.Contains(name, "/") {
		return nil
	}
	for _, m := range releaseMirrors {
		if strings.HasPrefix(name, m.prefix) {
			return &url.URL{Scheme: "https", Host: "github.com", Path: "/" + m.repo + "/releases/latest/download/" + name}
		}
	}
	return nil
}
