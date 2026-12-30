package com.lms.lms_backend.repository;

import com.lms.lms_backend.model.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    List<Certificate> findByEmail(String email);
    Optional<Certificate> findByCourseIdAndEmail(Long courseId, String email);
    Optional<Certificate> findByCodeAndStatus(String code, String status);
}
