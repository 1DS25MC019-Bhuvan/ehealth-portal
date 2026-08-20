package com.example.ehealth.exception;

/**
 * Thrown whenever we look up something (a doctor, patient, appointment,
 * prescription...) by id and it doesn't exist in the database.
 * Caught by GlobalExceptionHandler and turned into a 404 response.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
