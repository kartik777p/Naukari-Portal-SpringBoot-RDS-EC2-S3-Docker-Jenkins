package com.nit.exception;

import com.nit.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CandidateAlreadyExistException.class)
    public ResponseEntity<ErrorResponse> handleCandidateAlreadyExist(CandidateAlreadyExistException ex) {
        log.warn("CandidateAlreadyExistException: {}", ex.getMessage());
        return buildErrorResponse(ex.getMessage(), "CANDIDATE_EXISTS", HttpStatus.CONFLICT);
    }

    @ExceptionHandler(EmailNotNullException.class)
    public ResponseEntity<ErrorResponse> handleEmailNotNull(EmailNotNullException ex) {
        log.warn("EmailNotNullException: {}", ex.getMessage());
        return buildErrorResponse(ex.getMessage(), "EMAIL_MUST_BE_NOT_NULL", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CandidateNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCandidateNotFound(CandidateNotFoundException ex) {
        log.warn("CandidateNotFoundException: {}", ex.getMessage());
        return buildErrorResponse(ex.getMessage(), "CANDIDATE_NOT_FOUND", HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex) {
        log.error("Unhandled exception occurred", ex); // logs message + stack trace
        return buildErrorResponse("Internal Server Error: " + ex.getMessage(), "INTERNAL_ERROR", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Utility method to build error response
     */
    private ResponseEntity<ErrorResponse> buildErrorResponse(String message, String code, HttpStatus status) {
        ErrorResponse error = ErrorResponse.builder()
                .status(status.value())
                .message(message)
                .code(code)
                .timestamp(LocalDateTime.now())
                .build();

        // Log full error object for debugging
        log.debug("Returning error response: {}", error);

        return ResponseEntity.status(status).body(error);
    }
}
