package com.lms.backend.auth.entity;

import java.util.Arrays;

public enum Role {
    ROLE_ADMIN,
    ROLE_STUDENT;

    public static Role from(String value) {
        String normalizedRole = value == null ? "" : value.trim().toUpperCase();
        if (!normalizedRole.startsWith("ROLE_")) {
            normalizedRole = "ROLE_" + normalizedRole;
        }

        final String requestedRole = normalizedRole;
        return Arrays.stream(values())
                .filter(role -> role.name().equals(requestedRole))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Supported roles are ADMIN and STUDENT"));
    }
}
