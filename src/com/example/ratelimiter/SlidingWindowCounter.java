package com.example.ratelimiter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SlidingWindowCounter implements RateLimiter {
    private final RateLimitConfig config;
    private final Map<String, SlidingState> windows = new ConcurrentHashMap<>();

    public SlidingWindowCounter(RateLimitConfig config) {
        this.config = config;
    }

    @Override
    public synchronized boolean allowRequest(String key) {
        long now = System.currentTimeMillis();
        long windowSize = config.getWindowSizeMillis();
        long currentWindowStart = (now / windowSize) * windowSize;
        long previousWindowStart = currentWindowStart - windowSize;

        SlidingState state = windows.get(key);
        if (state == null) {
            state = new SlidingState(currentWindowStart, 0, 0);
            windows.put(key, state);
        }

        // Roll forward if we've moved past the current window
        if (state.currentWindowStart < previousWindowStart) {
            // Both windows are stale
            state = new SlidingState(currentWindowStart, 0, 0);
            windows.put(key, state);
        } else if (state.currentWindowStart == previousWindowStart) {
            // Current window became the previous window
            state = new SlidingState(currentWindowStart, 0, state.currentCount);
            windows.put(key, state);
        }

        // Calculate weighted count
        double elapsedInCurrent = now - currentWindowStart;
        double previousWeight = 1.0 - (elapsedInCurrent / windowSize);
        double effectiveCount = state.previousCount * previousWeight + state.currentCount;

        if (effectiveCount < config.getMaxRequests()) {
            state.currentCount++;
            return true;
        }
        return false;
    }

    private static class SlidingState {
        long currentWindowStart;
        int currentCount;
        int previousCount;

        SlidingState(long currentWindowStart, int currentCount, int previousCount) {
            this.currentWindowStart = currentWindowStart;
            this.currentCount = currentCount;
            this.previousCount = previousCount;
        }
    }
}
