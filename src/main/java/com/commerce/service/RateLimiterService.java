package com.commerce.service;

import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {

    private static final int MAX_TOKENS = 5;
    private static final long REFILL_INTERVAL_MS = 2000; // 1 token every 2 seconds

    private static class TokenBucket {
        double tokens = MAX_TOKENS;
        long lastRefillTime = System.currentTimeMillis();

        synchronized boolean tryConsume() {
            long now = System.currentTimeMillis();
            double tokensToAdd = (double) (now - lastRefillTime) / REFILL_INTERVAL_MS;
            if (tokensToAdd > 0) {
                tokens = Math.min(MAX_TOKENS, tokens + tokensToAdd);
                lastRefillTime = now;
            }
            if (tokens >= 1.0) {
                tokens -= 1.0;
                return true;
            }
            return false;
        }
    }

    private final ConcurrentHashMap<Long, TokenBucket> userBuckets = new ConcurrentHashMap<>();

    public boolean isAllowed(Long userId) {
        return userBuckets.computeIfAbsent(userId, id -> new TokenBucket()).tryConsume();
    }
}
