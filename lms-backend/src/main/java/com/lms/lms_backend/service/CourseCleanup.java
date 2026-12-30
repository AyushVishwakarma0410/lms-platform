package com.lms.lms_backend.service;

import com.lms.lms_backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class CourseCleanup {
    private final TaskRepository tasks;
    private final SubmissionRepository submissions;
    private final MaterialRepository materials;
    private final CertificateRepository certificates;

    public CourseCleanup(TaskRepository tasks, SubmissionRepository submissions,
                         MaterialRepository materials, CertificateRepository certificates) {
        this.tasks = tasks;
        this.submissions = submissions;
        this.materials = materials;
        this.certificates = certificates;
    }

    @Transactional
    public void clean(Long courseId) {
        submissions.deleteAll(submissions.findByCourseId(courseId));
        tasks.deleteAll(tasks.findByCourseIdOrderById(courseId));
        for (var m : materials.findByCourseIdOrderById(courseId)) {
            if (m.getStoredName() != null) {
                try {
                    Files.deleteIfExists(Path.of("uploads", m.getStoredName()));
                } catch (IOException e) {
                    System.out.println("Could not delete " + m.getStoredName());
                }
            }
            materials.delete(m);
        }
        // Issued certificates stay, so their verification links keep working
        certificates.deleteAll(certificates.findAll().stream()
                .filter(c -> c.getCourseId().equals(courseId) && !"ISSUED".equals(c.getStatus())).toList());
    }
}
