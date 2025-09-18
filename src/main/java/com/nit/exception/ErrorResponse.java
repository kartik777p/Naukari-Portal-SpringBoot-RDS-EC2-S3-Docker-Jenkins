package com.nit.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Standard structure for API error responses with status, message, code, and timestamp.
 */
@Data
@Builder
public class ErrorResponse {
    private int status;             // HTTP status code
    private String message;         // Error message
    private String code;            // Application-specific error code
    private LocalDateTime timestamp; // Error timestamp
}
