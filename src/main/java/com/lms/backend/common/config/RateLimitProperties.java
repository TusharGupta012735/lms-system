package com.lms.backend.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security.rate-limit")
public class RateLimitProperties {

    private int authenticationRequestsPerMinute = 10;
    private int failedLoginAttempts = 5;
    private int lockoutMinutes = 15;

    public int getAuthenticationRequestsPerMinute() {
        return authenticationRequestsPerMinute;
    }

    public void setAuthenticationRequestsPerMinute(int authenticationRequestsPerMinute) {
        this.authenticationRequestsPerMinute = authenticationRequestsPerMinute;
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public int getLockoutMinutes() {
        return lockoutMinutes;
    }

    public void setLockoutMinutes(int lockoutMinutes) {
        this.lockoutMinutes = lockoutMinutes;
    }
}
