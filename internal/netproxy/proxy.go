// Package netproxy provides direct HTTP transports and release-mirror
// fallbacks for JuStream.
package netproxy

import (
	"net"
	"net/http"
	"time"
)

// NewTransport builds a direct http.Transport tuned for API and media traffic.
func NewTransport() *http.Transport {
	return &http.Transport{
		Proxy: nil,
		DialContext: (&net.Dialer{
			Timeout:   15 * time.Second,
			KeepAlive: 30 * time.Second,
		}).DialContext,
		ForceAttemptHTTP2:     true,
		ResponseHeaderTimeout: 20 * time.Second,
		MaxIdleConns:          32,
		MaxIdleConnsPerHost:   16,
		IdleConnTimeout:       60 * time.Second,
	}
}
