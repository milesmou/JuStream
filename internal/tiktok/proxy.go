package tiktok

import (
	"net/http"
	"net/url"

	"douyin/internal/netproxy"
)

func (c *Client) proxyFor(_ *http.Request) (*url.URL, error) {
	return nil, nil
}

func newTransport(_ func(*http.Request) (*url.URL, error)) *http.Transport {
	return netproxy.NewTransport()
}
