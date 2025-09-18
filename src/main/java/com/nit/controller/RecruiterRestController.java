package com.nit.controller;

import com.nit.service.NaukariPortalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import com.nit.model.Candidate;

@RestController
@RequestMapping("/recruiter")
public class RecruiterRestController {

    @Autowired
    private NaukariPortalService naukariPortalService;

    // API TO GET ALL CANDIDATES
    @GetMapping("/candidates")
    public ResponseEntity<List<Candidate>> getAllCandidates() {
        List<Candidate> candidates = naukariPortalService.fetchAllCandidates();
        return new ResponseEntity<>(candidates, HttpStatus.OK);
    }

    // API TO GET RESUME URL BY CANDIDATE EMAIL
    @GetMapping("/candidate/resume-url")
    public ResponseEntity<String> getResumeUrl(@RequestParam String email) {
        String resumeUrl = naukariPortalService.downloadResumeUrl(email);
        return new ResponseEntity<>(resumeUrl, HttpStatus.OK);
    }
}
