package com.nit.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "CANDIDATE_DTLS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Candidate personal details
    private String firstName;
    private String lastName;
    private String email;
    private String phone;

    // Experience and salary information
    private Double totalYearsOfExperience; // e.g., 3.5 years
    private Double currentCTC;             // current CTC in lakhs
    private Double expectedCTC;            // expected CTC in lakhs

    // Notice period details
    private Boolean servingNoticePeriod;   // true if candidate is serving notice
    private LocalDate lastWorkingDay;      // optional, relevant if serving notice

    // Resume / file metadata
    private String fileName;               // original file name of resume
    private String s3Key;                  // S3 object key for the uploaded resume
    private String fileType;               // MIME type of the resume (e.g., application/pdf)
    private LocalDate uploadDate;          // date of upload

    // Pre-signed S3 URL for resume download
    // We use @Lob and columnDefinition = "TEXT" for the following reasons:
    // Pre-signed AWS S3 URLs can be very long (often > 255 characters).
    // Without @Lob/TEXT, a default VARCHAR column may truncate the URL, causing
    //    "Data too long for column" errors when saving to the database.
    // @Lob tells JPA/Hibernate to treat this field as a Large Object, and
    //    columnDefinition = "TEXT" ensures the DB column can store up to 65,535 characters.
    //  This allows storing secure, temporary pre-signed URLs safely in the database.
    @Lob
    @Column(name = "resume_url", columnDefinition = "TEXT")
    private String resumeUrl;

    // Summary:
    // - @Lob = Large Object, suitable for long strings
    // - TEXT column in MySQL stores large text without truncation
    // - Ensures pre-signed URLs for S3 downloads are stored safely
}
