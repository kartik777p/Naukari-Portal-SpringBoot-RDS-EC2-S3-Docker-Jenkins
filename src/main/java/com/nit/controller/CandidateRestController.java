package com.nit.controller;

import com.nit.model.Candidate;
import com.nit.service.NaukariPortalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@RestController
@RequestMapping("/candidate")
public class CandidateRestController {

    @Autowired
    private NaukariPortalService naukariPortalService;

    /**
     * Upload candidate resume and details
     *
     * Note:
     * - We use @RequestParam for both files and form fields.
     * - @RequestBody cannot be mixed with MultipartFile because
     *   @RequestBody expects JSON, while Multipart requires multipart/form-data.
     */
    @PostMapping("/upload")
    public ResponseEntity<Candidate> uploadCandidate(
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam(value = "totalYearsOfExperience", required = false) Double totalYearsOfExperience,
            @RequestParam(value = "currentCTC", required = false) Double currentCTC,
            @RequestParam(value = "expectedCTC", required = false) Double expectedCTC,
            @RequestParam(value = "servingNoticePeriod", required = false) Boolean servingNoticePeriod,
            @RequestParam(value = "lastWorkingDay", required = false) String lastWorkingDay, // yyyy-MM-dd
            @RequestParam("resume") MultipartFile resume
    ) {
        // Build Candidate object
        Candidate candidate = new Candidate();
        candidate.setFirstName(firstName);
        candidate.setLastName(lastName);
        candidate.setEmail(email);
        candidate.setPhone(phone);
        candidate.setTotalYearsOfExperience(totalYearsOfExperience);
        candidate.setCurrentCTC(currentCTC);
        candidate.setExpectedCTC(expectedCTC);
        candidate.setServingNoticePeriod(servingNoticePeriod);

        if (lastWorkingDay != null && !lastWorkingDay.isEmpty()) {
            candidate.setLastWorkingDay(LocalDate.parse(lastWorkingDay));
        }

        // Call service: upload resume to S3 + save candidate to DB
        Candidate savedCandidate = naukariPortalService.uploadCandidateResume(candidate, resume);

        // Return candidate object with HTTP 201
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCandidate);
    }
}
