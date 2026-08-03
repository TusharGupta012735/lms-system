package com.lms.backend.auth.security;

import java.time.Duration;
import java.util.Locale;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.lms.backend.auth.exception.AccountLockedException;
import com.lms.backend.common.config.RateLimitProperties;

@Service
public class LoginAttemptService {

    private static final String LOGIN_ATTEMPT_KEY_PREFIX = "security:login-attempts:";

    private final StringRedisTemplate redisTemplate;
    private final RateLimitProperties rateLimitProperties;

    public LoginAttemptService(StringRedisTemplate redisTemplate, RateLimitProperties rateLimitProperties) {
        this.redisTemplate = redisTemplate;
        this.rateLimitProperties = rateLimitProperties;
    }

    public void assertNotLocked(String email) {
        String attempts = redisTemplate.opsForValue().get(keyFor(email));
        if (attempts != null && Integer.parseInt(attempts) >= rateLimitProperties.getFailedLoginAttempts()) {
            throw new AccountLockedException();
        }
    }

    public void recordFailedAttempt(String email) {
        String key = keyFor(email);
        Long attempts = redisTemplate.opsForValue().increment(key);
        if (attempts != null && attempts == 1) {
            redisTemplate.expire(key, Duration.ofMinutes(rateLimitProperties.getLockoutMinutes()));
        }
    }

    public void clearFailedAttempts(String email) {
        redisTemplate.delete(keyFor(email));
    }

    private String keyFor(String email) {
        return LOGIN_ATTEMPT_KEY_PREFIX + email.trim().toLowerCase(Locale.ROOT);
    }
}
