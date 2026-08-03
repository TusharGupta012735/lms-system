package com.lms.backend.auth.dto;

public record AuthResponse(Long userId, String token, String tokenType, String role) {

    public AuthResponse(Long userId, String token, String role) {
        this(userId, token, "Bearer", role);
    }
}
