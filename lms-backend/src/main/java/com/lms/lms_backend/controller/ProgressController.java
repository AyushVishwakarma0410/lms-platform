package com.lms.lms_backend.controller;

import com.lms.lms_backend.repository.CourseRepository;
import com.lms.lms_backend.repository.ProgressRepository;
import com.lms.lms_backend.security.Access;
import com.lms.lms_backend.service.ProgressService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/progress")
@PreAuthorize("hasAnyRole('TUTOR','ADMIN')")
public class ProgressController {
    private final CourseRepository courses;
    private final ProgressRepository progress;
    private final ProgressService service;
    private final Access access;
    @org.springframework.beans.factory.annotation.Autowired
    private com.lms.lms_backend.repository.SubmissionRepository submissions;

    public ProgressController(CourseRepository courses, ProgressRepository progress,
                              ProgressService service, Access access) {
        this.courses = courses;
        this.progress = progress;
        this.service = service;
        this.access = access;
    }

    private static int number(Integer value) { return value == null ? 0 : value; }

    record Row(String name, String email, int progress) {}
    record Group(Long courseId, String title, boolean certificates, List<Row> students, int completionRate, Integer averageScore) {}

    @GetMapping
    public List<Group> overview() {
        return courses.findAll().stream().filter(c -> access.course(c.getId())).map(c -> {
            Long id = c.getId();
            String title = c.getTitle();
            boolean on = Boolean.TRUE.equals(c.getCertificatesEnabled());
            service.syncCourse(id);
            var rows = progress.enrolled(id).stream().map(e -> new Row(e.getStudent().getName(),
                    e.getStudent().getEmail(), number(e.getProgress()))).toList();
            int rate = rows.isEmpty() ? 0 : (int) (rows.stream().filter(r -> r.progress() == 100).count() * 100 / rows.size());
            var scores = submissions.findByCourseId(id).stream().filter(s -> s.getScore() != null).mapToInt(s -> s.getScore()).average();
            return new Group(id, title, on, rows, rate, scores.isPresent() ? (int) Math.round(scores.getAsDouble()) : null);
        }).toList();
    }

    @PreAuthorize("@access.course(#courseId)")
    @PatchMapping("/course/{courseId}/certificates")
    public ResponseEntity<Void> toggle(@PathVariable Long courseId, @RequestParam boolean on) {
        var course = courses.findById(courseId).orElseThrow();
        course.setCertificatesEnabled(on);
        courses.save(course);
        return ResponseEntity.noContent().build();
    }
}
