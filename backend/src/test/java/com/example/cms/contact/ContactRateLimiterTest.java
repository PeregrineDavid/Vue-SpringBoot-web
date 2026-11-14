package com.example.cms.contact.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ContactRateLimiterTest {

    @Test
    void blocksAfterLimitWithinWindow() {
        ContactRateLimiter limiter = new ContactRateLimiter(3, 60);
        String ip = "10.0.0.8";
        assertThat(limiter.tryAcquire(ip)).isTrue();
        assertThat(limiter.tryAcquire(ip)).isTrue();
        assertThat(limiter.tryAcquire(ip)).isTrue();
        assertThat(limiter.tryAcquire(ip)).isFalse();
    }

    @Test
    void countersArePerIp() {
        ContactRateLimiter limiter = new ContactRateLimiter(1, 60);
        assertThat(limiter.tryAcquire("a")).isTrue();
        assertThat(limiter.tryAcquire("a")).isFalse();
        assertThat(limiter.tryAcquire("b")).isTrue();
    }

    @Test
    void resetClearsCounter() {
        ContactRateLimiter limiter = new ContactRateLimiter(1, 60);
        limiter.tryAcquire("c");
        limiter.reset("c");
        assertThat(limiter.tryAcquire("c")).isTrue();
    }
}
