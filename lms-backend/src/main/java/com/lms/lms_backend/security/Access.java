package com.lms.lms_backend.security;

import com.lms.lms_backend.repository.CourseRepository;
import com.lms.lms_backend.repository.EnrollmentRepository;
import com.lms.lms_backend.repository.StudentRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component("access")
@Transactional(readOnly = true)
public class Access {
    private final StudentRepository students;
    private final EnrollmentRepository enrollments;

    private final CourseRepository courses;

    public Access(StudentRepository students, EnrollmentRepository enrollments, CourseRepository courses) {
        this.courses = courses;
        this.students = students;
        this.enrollments = enrollments;
    }

    public boolean student(Long studentId) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) return true;
        return students.findByEmail(auth.getName()).map(s -> s.getId().equals(studentId)).orElse(false);
    }

    public boolean enrollment(Long id) {
        return enrollments.findById(id).map(e -> student(e.getStudent().getId())).orElse(false);
    }

    public boolean course(Long courseId) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) return true;
        return courses.findById(courseId).map(c -> auth.getName().equals(c.getTutorEmail())).orElse(false);
    }

    public boolean grade(Long enrollmentId) {
        return enrollments.findById(enrollmentId).map(e -> course(e.getCourse().getId())).orElse(false);
    }
}
