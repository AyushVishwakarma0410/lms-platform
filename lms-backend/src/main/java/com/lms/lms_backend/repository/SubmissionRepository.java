package com.lms.lms_backend.repository;

import com.lms.lms_backend.model.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByCourseId(Long courseId);
    Optional<Submission> findByTaskIdAndEmail(Long taskId, String email);
    void deleteByTaskId(Long taskId);
}
