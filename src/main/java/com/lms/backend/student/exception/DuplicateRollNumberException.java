package com.lms.backend.student.exception;

public class DuplicateRollNumberException extends RuntimeException {

    public DuplicateRollNumberException(String rollNumber) {
        super("A student already exists with roll number: " + rollNumber);
    }
}
