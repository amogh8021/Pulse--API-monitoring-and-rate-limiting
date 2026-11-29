package com.example.apimonitor.ratelimit;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

final class FixedWindowRateLimiter {

    private static final int MAX_KEYS = 10_000;
    private static final long WINDOW_NANOS = TimeUnit.MINUTES.toNanos(1);
    private final Map<String, Integer> requestCounts = new HashMap<>();
    private long windowStartedAt = System.nanoTime();

    synchronized int retryAfter(String key, int limit) {
        long now = System.nanoTime();
        long elapsed = now - windowStartedAt;
        if (elapsed >= WINDOW_NANOS) {
            requestCounts.clear();
            windowStartedAt = now;
            elapsed = 0;
        }

        Integer count = requestCounts.get(key);
        if (count == null && requestCounts.size() < MAX_KEYS) {
            requestCounts.put(key, 1);
            return 0;
        }
        if (count != null && count < limit) {
            requestCounts.put(key, count + 1);
            return 0;
        }
        long second = TimeUnit.SECONDS.toNanos(1);
        return (int) ((WINDOW_NANOS - elapsed + second - 1) / second);
    }
}
