package com.nit.exception;

import software.amazon.awssdk.services.s3.model.S3Exception;

public class ResumeUploadException extends RuntimeException {
    public ResumeUploadException(String s) {
    }
}
