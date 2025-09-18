package com.nit.service;

import com.nit.exception.*;
import com.nit.model.Candidate;
import com.nit.repository.ICandidateRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class NaukariPortalService {

    @Autowired
    private S3Client s3Client;

    @Autowired
    private S3Presigner s3Presigner;

    @Autowired
    private ICandidateRepository candidateRepository;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @Value("${aws.s3.presigned-url.expiry-minutes:10}")
    private long presignedUrlExpiryMinutes;

    /**
     * Uploads candidate resume to S3 and saves metadata to DB.
     */
    @Transactional
    public Candidate uploadCandidateResume(Candidate candidate, MultipartFile resume) {
        log.info("Starting upload for candidate: {} {}", candidate.getFirstName(), candidate.getLastName());

        if (candidate == null || resume == null) {
            log.error("Candidate or resume file is null");
            throw new IllegalArgumentException("Candidate and resume file must not be null");
        }

        if (candidateRepository.existsByEmail(candidate.getEmail())) {
            log.warn("Candidate already exists with email: {}", candidate.getEmail());
            throw new CandidateAlreadyExistException("Candidate already exists with email: " + candidate.getEmail());
        }

        try {
            // Generate unique S3 key
            String s3Key = "resumes/" + UUID.randomUUID() + "_" + resume.getOriginalFilename();

            // Upload file to S3 with encryption
            PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(s3Key)
                    .contentType(resume.getContentType())
                    .serverSideEncryption("AES256")
                    .build();

            s3Client.putObject(putRequest, RequestBody.fromInputStream(resume.getInputStream(), resume.getSize()));
            log.info("File uploaded successfully to S3: {}", s3Key);

            // Generate pre-signed URL
            GetObjectRequest getRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(s3Key)
                    .responseContentDisposition("attachment; filename=\"" + resume.getOriginalFilename() + "\"")
                    .build();

            PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(r -> r
                    .getObjectRequest(getRequest)
                    .signatureDuration(Duration.ofMinutes(presignedUrlExpiryMinutes)));

            // Save metadata to DB
            candidate.setS3Key(s3Key);
            candidate.setFileName(resume.getOriginalFilename());
            candidate.setFileType(resume.getContentType());
            candidate.setUploadDate(LocalDate.now());
            candidate.setResumeUrl(presignedRequest.url().toString());

            Candidate savedCandidate = candidateRepository.save(candidate);
            log.info("Candidate saved successfully with ID: {}", savedCandidate.getId());

            return savedCandidate;

        } catch (S3Exception e) {
            log.error("AWS S3 error for candidate {}: {}", candidate.getEmail(), e.awsErrorDetails().errorMessage());
            throw new ResumeUploadException("S3 upload failed: " + e.awsErrorDetails().errorMessage());
        } catch (IOException e) {
            log.error("I/O error for candidate {}: {}", candidate.getEmail(), e.getMessage(), e);
            throw new ResumeUploadException("I/O error occurred while uploading resume");
        } catch (Exception e) {
            log.error("Unexpected error for candidate {}: {}", candidate.getEmail(), e.getMessage(), e);
            throw new ResumeUploadException("Unexpected error occurred while uploading resume");
        }
    }

    /**
     * Fetch all candidates from DB.
     */
    public List<Candidate> fetchAllCandidates() {
        log.info("Fetching all candidates from DB");
        return candidateRepository.findAll();
    }

    /**
     * Generate pre-signed URL for candidate resume download.
     */
    public String downloadResumeUrl(String emailId) {
        log.info("Request received to download resume for email: {}", emailId);

        // Step 1: Validate email
        if (emailId == null || emailId.trim().isEmpty()) {
            log.error("Email is null or empty");
            throw new EmailNotNullException("Email must not be null or empty");
        }

        final String finalEmailId = emailId.trim(); // effectively final for lambda

        // Step 2: Fetch candidate
        Candidate candidate = candidateRepository.findByEmail(finalEmailId)
                .orElseThrow(() -> {
                    log.warn("Candidate not found with email: {}", finalEmailId);
                    return new CandidateNotFoundException("Candidate not found with email: " + finalEmailId);
                });

        try {
            // Step 3: Create S3 GetObjectRequest
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(candidate.getS3Key())
                    .responseContentDisposition("attachment; filename=\"" + candidate.getFileName() + "\"")
                    .build();

            // Step 4: Generate pre-signed URL
            PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(r -> r
                    .getObjectRequest(getObjectRequest)
                    .signatureDuration(Duration.ofMinutes(presignedUrlExpiryMinutes)));

            String presignedUrl = presignedRequest.url().toString();
            log.info("Successfully generated pre-signed URL for candidate {}", finalEmailId);

            return presignedUrl;

        } catch (S3Exception e) {
            log.error("S3 error while generating pre-signed URL for {}: {}", finalEmailId, e.awsErrorDetails().errorMessage());
            throw new ResumeAccessException("Unable to generate resume URL at this time");

        } catch (Exception e) {
            log.error("Unexpected error while generating resume URL for {}: {}", finalEmailId, e.getMessage(), e);
            throw new ResumeAccessException("Unexpected error occurred while generating resume URL");
        }
    }

}
