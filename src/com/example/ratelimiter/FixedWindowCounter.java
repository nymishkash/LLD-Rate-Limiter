package com.example.ratelimiter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class FixedWindowCounter implements RateLimiter {
    private final RateLimitConfig config;
    private final Map<String, WindowState> windows = new ConcurrentHashMap<>();

    public FixedWindowCounter(RateLimitConfig config) {
        this.config = config;
    }

    @Override
    public synchronized boolean allowRequest(String key) {
        long now = System.currentTimeMillis();
        long windowStart = (now / config.getWindowSizeMillis()) * config.getWindowSizeMillis();

        WindowState state = windows.get(key);

        if (state == null || state.windowStart != windowStart) {
            state = new WindowState(windowStart, 1);
            windows.put(key, state);
            return true;
        }

        if (state.count < config.getMaxRequests()) {
            state.count++;
            return true;
        }

        return false;
    }

    private static class WindowState {
        final long windowStart;
        int count;

        WindowState(long windowStart, int initialCount) {
            this.windowStart = windowStart;
            this.count = initialCount;
        }
    }
}
