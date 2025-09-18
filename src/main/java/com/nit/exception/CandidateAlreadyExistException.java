package com.nit.exception;

/**
 * Exception thrown when a candidate with the given email already exists.
 */
public class CandidateAlreadyExistException extends RuntimeException {

    /**
     * Constructs a new CandidateAlreadyExistException with the specified message.
     *
     * @param message the detail message
     */
    public CandidateAlreadyExistException(String message) {
        super(message);
    }
}
