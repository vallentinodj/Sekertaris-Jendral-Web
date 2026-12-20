package com.immapa.management.service;

import com.immapa.management.exception.BadRequestException;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory sliding-window rate limiter for public aspiration submissions.
 * Does NOT log or persist IP addresses, fingerprints, or submission contents.
 */
@Service
public class PublicRateLimiterService {

    private static final int MAX_REQUESTS_PER_WINDOW = 15;
    private static final long WINDOW_MILLIS = 60_000L;

    private final ConcurrentHashMap<String, Deque<Long>> buckets = new ConcurrentHashMap<>();

    public void checkAllowed(String tokenKey) {
        long now = System.currentTimeMillis();
        Deque<Long> timestamps = buckets.computeIfAbsent(tokenKey, k -> new ArrayDeque<>());

        synchronized (timestamps) {
            while (!timestamps.isEmpty() && (now - timestamps.peekFirst()) > WINDOW_MILLIS) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= MAX_REQUESTS_PER_WINDOW) {
                throw new BadRequestException("Terlalu banyak pengiriman dalam waktu singkat. Silakan coba lagi beberapa saat.");
            }
            timestamps.addLast(now);
        }
    }
}
