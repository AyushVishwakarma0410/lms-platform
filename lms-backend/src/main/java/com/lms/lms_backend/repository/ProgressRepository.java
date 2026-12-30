package com.lms.lms_backend.repository;

import com.lms.lms_backend.model.Enrollment;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProgressRepository extends org.springframework.data.repository.Repository<Enrollment, Long> {
    @Query("select e from Enrollment e join fetch e.student where e.course.id = :courseId "
            + "and (e.status is null or e.status <> com.lms.lms_backend.model.EnrollmentStatus.WITHDRAWN)")
    List<Enrollment> enrolled(@Param("courseId") Long courseId);

    // Holds the course row until the enrollment is saved, so two students cannot take the last seat
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Course c where c.id = :id")
    java.util.Optional<com.lms.lms_backend.model.Course> lockCourse(@Param("id") Long id);

    @Query("select e from Enrollment e where e.student.id = :studentId and e.course.id = :courseId")
    java.util.Optional<Enrollment> find(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Enrollment e set e.progress = :progress where e.course.id = :courseId "
            + "and e.student.id in (select s.id from Student s where s.email = :email)")
    void update(@Param("courseId") Long courseId, @Param("email") String email, @Param("progress") int progress);
}
