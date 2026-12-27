package com.lms.lms_backend.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import com.lms.lms_backend.dto.EnrollmentRequestDTO;
import com.lms.lms_backend.dto.EnrollmentResponseDTO;
import com.lms.lms_backend.dto.EnrollmentUpdateDTO;
import com.lms.lms_backend.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    // -------------------------------
    // Create Enrollment
    // -------------------------------
    @PreAuthorize("@access.student(#req.studentId)")
    @PostMapping
    public ResponseEntity<EnrollmentResponseDTO> create(@Valid @RequestBody EnrollmentRequestDTO req) {
        EnrollmentResponseDTO resp = service.enroll(req);
        return ResponseEntity.status(201).body(resp);
    }

    // -------------------------------
    // Get Enrollment by ID
    // -------------------------------
    @PreAuthorize("hasAnyRole('TUTOR','ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentResponseDTO> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    // -------------------------------
    // Get Enrollments by Student ID
    // -------------------------------
    @PreAuthorize("@access.student(#studentId)")
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<EnrollmentResponseDTO>> getByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(service.getByStudent(studentId));
    }

    // -------------------------------
    // Get Enrollments by Course ID
    // -------------------------------
    @PreAuthorize("@access.course(#courseId)")
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<EnrollmentResponseDTO>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(service.getByCourse(courseId));
    }

    // -------------------------------
    // Update Enrollment
    // -------------------------------
    @PreAuthorize("@access.grade(#id)")
    @PatchMapping("/{id}")
    public ResponseEntity<EnrollmentResponseDTO> patch(
            @PathVariable Long id,
            @Valid @RequestBody EnrollmentUpdateDTO req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    // -------------------------------
    // Withdraw Enrollment
    // -------------------------------
    @PreAuthorize("@access.enrollment(#id)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> withdraw(@PathVariable Long id) {
        service.withdraw(id);
        return ResponseEntity.noContent().build();
    }
}
