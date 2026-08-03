package com.lms.backend.student.exception;

public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("A student already exists with email: " + email);
    }
}
