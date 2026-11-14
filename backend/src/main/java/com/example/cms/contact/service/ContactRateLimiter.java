package com.example.cms.contact.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 留言限流：单 IP 每小时的滑动窗口计数（手册 §7.4：10 次/小时）。
 * 单实例内存实现，与登录锁定一致；多实例部署需换共享存储。
 */
@Service
public class ContactRateLimiter {

    private final Map<String, Deque<Instant>> hits = new ConcurrentHashMap<>();
    private final int limit;
    private final Duration window;

    public ContactRateLimiter(
            @Value("${cms.contact.rate-limit:10}") int limit,
            @Value("${cms.contact.rate-window-minutes:60}") long windowMinutes) {
        this.limit = limit;
        this.window = Duration.ofMinutes(windowMinutes);
    }

    public boolean tryAcquire(String ip) {
        Instant now = Instant.now();
        Deque<Instant> queue = hits.computeIfAbsent(ip, key -> new ArrayDeque<>());
        synchronized (queue) {
            Instant threshold = now.minus(window);
            while (!queue.isEmpty() && queue.peekFirst().isBefore(threshold)) {
                queue.pollFirst();
            }
            if (queue.size() >= limit) {
                return false;
            }
            queue.addLast(now);
            return true;
        }
    }

    /** 供测试使用。 */
    public void reset(String ip) {
        hits.remove(ip);
    }
}
