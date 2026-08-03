package com.lms.backend.student.exception;

import java.util.UUID;

public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(UUID studentId) {
        super("Student not found with ID: " + studentId);
    }
}
