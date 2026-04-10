package com.example.ratelimiter;

public class ExternalResourceService {
    private final RateLimiter rateLimiter;

    public ExternalResourceService(RateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    public String handleRequest(String clientKey, boolean needsExternalCall) {
        // Business logic runs first
        if (!needsExternalCall) {
            return "OK (no external call needed)";
        }

        // Only check rate limiter when external call is needed
        if (!rateLimiter.allowRequest(clientKey)) {
            return "REJECTED (rate limit exceeded for " + clientKey + ")";
        }

        return callExternalResource(clientKey);
    }

    private String callExternalResource(String clientKey) {
        return "OK (external call made for " + clientKey + ")";
    }
}
