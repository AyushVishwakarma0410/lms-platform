package com.lms.lms_backend.controller;

import com.lms.lms_backend.dto.JwtResponse;
import com.lms.lms_backend.dto.LoginRequest;
import com.lms.lms_backend.dto.SignupRequest;
import com.lms.lms_backend.model.Role;
import com.lms.lms_backend.model.Student;
import com.lms.lms_backend.model.User;
import com.lms.lms_backend.repository.StudentRepository;
import com.lms.lms_backend.repository.UserRepository;
import com.lms.lms_backend.security.JwtTokenProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository users;
    private final StudentRepository students;
    private final PasswordEncoder encoder;
    private final JwtTokenProvider tokens;

    public AuthController(UserRepository users, StudentRepository students,
                          PasswordEncoder encoder, JwtTokenProvider tokens) {
        this.users = users;
        this.students = students;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    // Failed logins per email: after 5, wait 15 minutes
    private record Fails(int count, java.time.Instant since) {}
    private final java.util.Map<String, Fails> fails = new java.util.concurrent.ConcurrentHashMap<>();

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        String id = String.valueOf(request.getEmail()).toLowerCase();
        var now = java.time.Instant.now();
        fails.values().removeIf(f -> f.since().plusSeconds(900).isBefore(now));
        if (fails.containsKey(id) && fails.get(id).count() >= 5) {
            return ResponseEntity.status(429).body("Too many attempts. Try again in 15 minutes.");
        }
        User user = users.findByEmail(request.getEmail()).orElse(null);
        if (user == null || !encoder.matches(request.getPassword(), user.getPassword())) {
            fails.merge(id, new Fails(1, now), (old, one) -> new Fails(old.count() + 1, old.since()));
            return ResponseEntity.status(401).body("Invalid credentials");
        }
        fails.remove(id);
        return ResponseEntity.ok(session(user));
    }

    @PostMapping("/signup")
    @Transactional
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        if (users.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already registered");
        }
        String wanted = request.getRole() == null ? "STUDENT" : request.getRole().trim().toUpperCase();
        if (!wanted.equals("STUDENT")) {
            return ResponseEntity.status(403).body("Signup is for students. Tutors must apply for verification");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setRole(Role.valueOf(wanted));
        users.save(user);

        if (user.getRole() == Role.STUDENT && !students.existsByEmail(user.getEmail())) {
            Student student = new Student();
            student.setName(user.getName());
            student.setEmail(user.getEmail());
            student.setPassword(user.getPassword());
            students.save(student);
        }
        return ResponseEntity.ok(session(user));
    }

    private JwtResponse session(User user) {
        String role = user.getRole().name();
        Long studentId = students.findByEmail(user.getEmail()).map(Student::getId).orElse(null);
        return new JwtResponse(tokens.generateToken(user.getEmail(), role),
                user.getId(), user.getName(), user.getEmail(), role, studentId);
    }
}
