package com.lms.lms_backend.service;

import com.lms.lms_backend.repository.*;
import org.springframework.stereotype.Component;

// A module opens once all required work in the modules before it is passed
@Component
public class Modules {
    private final TaskRepository tasks;
    private final SubmissionRepository submissions;

    public Modules(TaskRepository tasks, SubmissionRepository submissions) {
        this.tasks = tasks;
        this.submissions = submissions;
    }

    public static int number(Integer module) {
        return module == null ? 1 : module;
    }

    public int openUpTo(Long courseId, String email) {
        return tasks.findByCourseIdOrderById(courseId).stream()
                .filter(t -> t.getKind().equals("ASSIGNMENT") || Boolean.TRUE.equals(t.getMandatory()))
                .filter(t -> {
                    var score = submissions.findByTaskIdAndEmail(t.getId(), email).map(s -> s.getScore()).orElse(null);
                    return !t.passed(score);
                })
                .mapToInt(t -> number(t.getModule())).min().orElse(Integer.MAX_VALUE);
    }

    // True while the assignment just before this item (by module, then creation) is not passed
    public boolean waitingForPrevious(com.lms.lms_backend.model.Task task, String email) {
        if (!Boolean.TRUE.equals(task.getRequiresPrevious())) return false;
        var previous = tasks.findByCourseIdOrderById(task.getCourseId()).stream()
                .filter(t -> t.getKind().equals("ASSIGNMENT"))
                .filter(t -> number(t.getModule()) < number(task.getModule())
                        || (number(t.getModule()) == number(task.getModule()) && t.getId() < task.getId()))
                .max(java.util.Comparator.<com.lms.lms_backend.model.Task>comparingInt(t -> number(t.getModule()))
                        .thenComparing(t -> t.getId()));
        return previous.map(p -> !p.passed(submissions.findByTaskIdAndEmail(p.getId(), email)
                .map(x -> x.getScore()).orElse(null))).orElse(false);
    }
}
