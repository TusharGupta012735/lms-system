package com.lms.backend.student.exception;

public class ReferencedResourceNotFoundException extends RuntimeException {

    public ReferencedResourceNotFoundException(String resourceName, Object resourceId) {
        super(resourceName + " not found with ID: " + resourceId);
    }
}
