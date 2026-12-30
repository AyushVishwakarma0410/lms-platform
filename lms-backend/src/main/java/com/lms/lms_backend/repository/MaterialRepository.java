package com.lms.lms_backend.repository;

import com.lms.lms_backend.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    List<Material> findByCourseIdOrderById(Long courseId);

    @Query("select count(e) > 0 from Enrollment e where e.course.id = :courseId and e.student.email = :email "
            + "and (e.status is null or e.status <> com.lms.lms_backend.model.EnrollmentStatus.WITHDRAWN)")
    boolean isEnrolled(@Param("courseId") Long courseId, @Param("email") String email);
}
