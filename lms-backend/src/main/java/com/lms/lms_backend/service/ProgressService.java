package com.lms.lms_backend.service;

import com.lms.lms_backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Progress = share of required work (assignments and mandatory quizzes) passed
@Service
@Transactional
public class ProgressService {
    private final TaskRepository tasks;
    private final SubmissionRepository submissions;
    private final ProgressRepository progress;

    public ProgressService(TaskRepository tasks, SubmissionRepository submissions, ProgressRepository progress) {
        this.tasks = tasks;
        this.submissions = submissions;
        this.progress = progress;
    }

    public void sync(Long courseId, String email) {
        var required = tasks.findByCourseIdOrderById(courseId).stream()
                .filter(t -> t.getKind().equals("ASSIGNMENT") || Boolean.TRUE.equals(t.getMandatory()))
                .toList();
        long passed = required.stream().filter(t -> {
            var score = submissions.findByTaskIdAndEmail(t.getId(), email).map(s -> s.getScore()).orElse(null);
            return t.passed(score);
        }).count();
        int percent = required.isEmpty() ? 0 : (int) (passed * 100 / required.size());
        progress.update(courseId, email, percent);
    }

    public void syncCourse(Long courseId) {
        var emails = progress.enrolled(courseId).stream().map(e -> e.getStudent().getEmail()).toList();
        emails.forEach(email -> sync(courseId, email));
    }
}
