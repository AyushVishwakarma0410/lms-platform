package com.lms.lms_backend.repository;

import com.lms.lms_backend.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    // Extra queries can be defined here if needed (e.g., findByTitle)
}
