package com.lms.lms_backend.repository;

import com.lms.lms_backend.model.TutorApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TutorApplicationRepository extends JpaRepository<TutorApplication, Long> {
    Optional<TutorApplication> findByToken(String token);
    boolean existsByEmailAndStatusAndExpiresAtAfter(String email, String status, java.time.LocalDateTime now);
}
