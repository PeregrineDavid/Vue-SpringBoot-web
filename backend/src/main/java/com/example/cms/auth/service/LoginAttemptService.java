package com.example.cms.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录失败锁定：同账号连续失败 N 次锁定 M 分钟（手册 §7.4）。
 * 单实例内存实现；多实例部署时应换成共享存储。
 */
@Service
public class LoginAttemptService {

    private record Attempt(int failures, Instant lockedUntil) {
    }

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();
    private final int maxFailures;
    private final Duration lockDuration;

    public LoginAttemptService(
            @Value("${cms.login.max-failures:5}") int maxFailures,
            @Value("${cms.login.lock-minutes:15}") long lockMinutes) {
        this.maxFailures = maxFailures;
        this.lockDuration = Duration.ofMinutes(lockMinutes);
    }

    public boolean isLocked(String username) {
        Attempt attempt = attempts.get(username);
        if (attempt == null || attempt.lockedUntil() == null) {
            return false;
        }
        if (Instant.now().isAfter(attempt.lockedUntil())) {
            attempts.remove(username);
            return false;
        }
        return true;
    }

    public void onFailure(String username) {
        attempts.compute(username, (key, current) -> {
            int failures = current == null ? 1 : current.failures() + 1;
            if (failures >= maxFailures) {
                return new Attempt(failures, Instant.now().plus(lockDuration));
            }
            return new Attempt(failures, null);
        });
    }

    public void onSuccess(String username) {
        attempts.remove(username);
    }
}
