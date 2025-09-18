package com.nit.repository;

import com.nit.model.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ICandidateRepository extends JpaRepository<Candidate, Long> {

    // Check if candidate exists by email
    Boolean existsByEmail(String email);

    // Find candidate by email
    Optional<Candidate> findByEmail(String email);
}
