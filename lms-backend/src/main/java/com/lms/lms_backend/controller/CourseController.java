package com.lms.lms_backend.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import com.lms.lms_backend.model.Course;
import com.lms.lms_backend.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;
    @org.springframework.beans.factory.annotation.Autowired
    private com.lms.lms_backend.service.CourseCleanup cleanup;
    @org.springframework.beans.factory.annotation.Autowired
    private com.lms.lms_backend.repository.TaskRepository tasks;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public List<Course> getAllCourses() {
        return courseService.getAllCourses();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
        return courseService.getCourseById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @org.springframework.transaction.annotation.Transactional
    public ResponseEntity<Course> createCourse(@Valid @RequestBody Course course, Authentication auth) {
        course.setId(null); // a new course must never overwrite an existing one
        course.setTutorEmail(auth.getName());
        if (course.getAssignmentTitle() == null || course.getAssignmentTitle().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        Course savedCourse = courseService.createCourse(course);
        var task = new com.lms.lms_backend.model.Task();
        task.setCourseId(savedCourse.getId());
        task.setKind("ASSIGNMENT");
        task.setTitle(course.getAssignmentTitle());
        task.setInstructions(course.getAssignmentInstructions());
        tasks.save(task);
        return ResponseEntity
                .status(HttpStatus.CREATED)   // 201 instead of 200
                .body(savedCourse);
    }


    @PreAuthorize("@access.course(#id)")
    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(@PathVariable Long id, @RequestBody Course course) {
        try {
            return ResponseEntity.ok(courseService.updateCourse(id, course));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        cleanup.clean(id);
        return ResponseEntity.noContent().build();
    }
}
