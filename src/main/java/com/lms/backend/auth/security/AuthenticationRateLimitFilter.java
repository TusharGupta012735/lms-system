package com.lms.backend.auth.security;

import java.io.IOException;
import java.time.Duration;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.lms.backend.auth.exception.RateLimitExceededException;
import com.lms.backend.common.config.RateLimitProperties;
import com.lms.backend.common.exception.ApiError;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthenticationRateLimitFilter extends OncePerRequestFilter {

    private static final String AUTH_RATE_LIMIT_KEY_PREFIX = "security:auth-rate:";

    private final StringRedisTemplate redisTemplate;
    private final RateLimitProperties rateLimitProperties;
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    public AuthenticationRateLimitFilter(
            StringRedisTemplate redisTemplate,
            RateLimitProperties rateLimitProperties) {
        this.redisTemplate = redisTemplate;
        this.rateLimitProperties = rateLimitProperties;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = request.getServletPath();
        return !"/api/v1/auth/login".equals(path) && !"/api/v1/auth/register".equals(path);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String key = AUTH_RATE_LIMIT_KEY_PREFIX + request.getRemoteAddr();
        Long requestCount = redisTemplate.opsForValue().increment(key);
        if (requestCount != null && requestCount == 1) {
            redisTemplate.expire(key, Duration.ofMinutes(1));
        }

        if (requestCount != null && requestCount > rateLimitProperties.getAuthenticationRequestsPerMinute()) {
            writeRateLimitResponse(request, response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void writeRateLimitResponse(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(HttpHeaders.RETRY_AFTER, "60");
        objectMapper.writeValue(response.getOutputStream(), new ApiError(
                java.time.Instant.now(),
                HttpStatus.TOO_MANY_REQUESTS.value(),
                HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase(),
                new RateLimitExceededException().getMessage(),
                request.getRequestURI(),
                java.util.Map.of()));
    }
}
