package com.lms.lms_backend.service;

import com.lms.lms_backend.repository.*;
import org.springframework.stereotype.Component;

@Component
public class Completion {
    private final TaskRepository tasks;
    private final SubmissionRepository submissions;
    @org.springframework.beans.factory.annotation.Autowired
    private CourseRepository courses;

    public Completion(TaskRepository tasks, SubmissionRepository submissions) {
        this.tasks = tasks;
        this.submissions = submissions;
    }

    // Average assignment score, or null if the course is not complete yet
    public Integer percentage(Long courseId, String email) {
        if (!courses.findById(courseId).map(c -> Boolean.TRUE.equals(c.getCertificatesEnabled())).orElse(false)) return null;
        int total = 0, count = 0;
        for (var t : tasks.findByCourseIdOrderById(courseId)) {
            boolean assignment = t.getKind().equals("ASSIGNMENT");
            if (!assignment && !Boolean.TRUE.equals(t.getMandatory())) continue;
            var score = submissions.findByTaskIdAndEmail(t.getId(), email).map(s -> s.getScore()).orElse(null);
            if (!t.passed(score)) return null;
            if (assignment) { total += score; count++; }
        }
        return count == 0 ? null : total / count;
    }
}
