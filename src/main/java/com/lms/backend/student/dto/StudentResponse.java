package com.lms.backend.student.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.lms.backend.student.entity.StudentStatus;

public record StudentResponse(
        UUID id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String rollNumber,
        StudentStatus status,
        Long userId,
        Long batchId,
        String batchName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
