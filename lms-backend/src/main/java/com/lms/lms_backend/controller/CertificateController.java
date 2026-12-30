package com.lms.lms_backend.controller;

import com.lms.lms_backend.model.Certificate;
import com.lms.lms_backend.repository.*;
import com.lms.lms_backend.security.Access;
import com.lms.lms_backend.service.Completion;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/certificates")
public class CertificateController {
    private static final Path FOLDER = Path.of("uploads");
    private final CertificateRepository certificates;
    private final CourseRepository courses;
    private final UserRepository users;
    private final Completion completion;
    private final Access access;

    public CertificateController(CertificateRepository certificates, CourseRepository courses,
                                 UserRepository users, Completion completion, Access access) {
        this.certificates = certificates;
        this.courses = courses;
        this.users = users;
        this.completion = completion;
        this.access = access;
    }

    @PostMapping("/course/{courseId}")
    public ResponseEntity<?> request(@PathVariable Long courseId, Authentication auth) {
        Integer percentage = completion.percentage(courseId, auth.getName());
        if (percentage == null) return ResponseEntity.badRequest().body("Complete the course first");
        var course = courses.findById(courseId).orElseThrow();
        Certificate c = certificates.findByCourseIdAndEmail(courseId, auth.getName()).orElseGet(Certificate::new);
        if ("ISSUED".equals(c.getStatus())) return ResponseEntity.ok(c);
        c.setCourseId(courseId);
        c.setEmail(auth.getName());
        c.setName(users.findByEmail(auth.getName()).orElseThrow().getName());
        c.setCourseTitle(course.getTitle());
        c.setInstructor(course.getInstructor());
        c.setPercentage(percentage);
        c.setStatus("REQUESTED");
        c.setReason(null);
        return ResponseEntity.ok(certificates.save(c));
    }

    // Students get their own; tutors get their courses'; admins get all
    @GetMapping
    public List<Certificate> list(Authentication auth) {
        boolean student = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));
        return student ? certificates.findByEmail(auth.getName())
                : certificates.findAll().stream().filter(c -> access.course(c.getCourseId())).toList();
    }

    @PostMapping("/{id}/decide")
    public ResponseEntity<?> decide(@PathVariable Long id, @RequestParam boolean approve,
                                    @RequestParam(required = false) String reason,
                                    @RequestParam(required = false) MultipartFile file) throws IOException {
        Certificate c = certificates.findById(id).orElse(null);
        if (c == null) return ResponseEntity.notFound().build();
        if (!access.course(c.getCourseId())) return ResponseEntity.status(403).build();
        if (!"REQUESTED".equals(c.getStatus())) return ResponseEntity.badRequest().body("Already decided");
        if (!approve) {
            c.setStatus("REJECTED");
            c.setReason(reason);
            return ResponseEntity.ok(certificates.save(c));
        }
        if (!Boolean.TRUE.equals(courses.findById(c.getCourseId()).orElseThrow().getCertificatesEnabled())) {
            return ResponseEntity.badRequest().body("Certificates are switched off for this course");
        }
        boolean byTutor = "TUTOR".equals(courses.findById(c.getCourseId()).orElseThrow().getCertificateMode());
        if (byTutor) {
            if (file == null || file.isEmpty() || !String.valueOf(file.getOriginalFilename()).toLowerCase().endsWith(".pdf")) {
                return ResponseEntity.badRequest().body("Upload the certificate as a PDF");
            }
            c.setStoredName(UUID.randomUUID() + ".pdf");
            Files.createDirectories(FOLDER);
            try (var in = file.getInputStream()) { Files.copy(in, FOLDER.resolve(c.getStoredName())); }
        }
        c.setStatus("ISSUED");
        c.setCode(UUID.randomUUID().toString());
        c.setIssuedOn(LocalDate.now());
        return ResponseEntity.ok(certificates.save(c));
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<FileSystemResource> file(@PathVariable Long id, Authentication auth) {
        Certificate c = certificates.findById(id).orElse(null);
        if (c == null || !c.isUploaded()) return ResponseEntity.notFound().build();
        if (!c.getEmail().equals(auth.getName()) && !access.course(c.getCourseId())) return ResponseEntity.status(403).build();
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).body(new FileSystemResource(FOLDER.resolve(c.getStoredName())));
    }

    record Proof(String name, String courseTitle, String instructor, LocalDate issuedOn) {}

    @GetMapping("/verify/{code}")
    public ResponseEntity<Proof> verify(@PathVariable String code) {
        return ResponseEntity.of(certificates.findByCodeAndStatus(code, "ISSUED")
                .map(c -> new Proof(c.getName(), c.getCourseTitle(), c.getInstructor(), c.getIssuedOn())));
    }
}
