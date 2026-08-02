package com.lms.backend.auth.dto;

public record AuthResponse(String token, String tokenType, String role) {

    public AuthResponse(String token, String role) {
        this(token, "Bearer", role);
    }
}
