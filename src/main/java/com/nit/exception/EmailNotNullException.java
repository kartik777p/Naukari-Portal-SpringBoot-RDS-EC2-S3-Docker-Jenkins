package com.nit.exception;

/**
 * Thrown when the provided email is null or empty.
 */
public class EmailNotNullException extends RuntimeException {
    public EmailNotNullException(String message) {
        super(message);
    }
}
