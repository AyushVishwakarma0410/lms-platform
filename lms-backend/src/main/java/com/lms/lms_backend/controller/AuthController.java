package com.lms.lms_backend.controller;

import com.lms.lms_backend.dto.LoginRequest;
import com.lms.lms_backend.dto.SignupRequest;
import com.lms.lms_backend.model.Role;
import com.lms.lms_backend.model.Student;
import com.lms.lms_backend.model.User;
import com.lms.lms_backend.repository.StudentRepository;
import com.lms.lms_backend.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;

    public AuthController(UserRepository userRepository, StudentRepository studentRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
    }

    // ---------------- LOGIN ----------------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());

        // NOTE: plaintext password check; replace with BCrypt before deploying.
        if (userOpt.isEmpty() || !userOpt.get().getPassword().equals(request.getPassword())) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        return ResponseEntity.ok(userOpt.get());
    }

    // ---------------- SIGNUP ----------------
    @PostMapping("/signup")
    @Transactional // saves both records, or neither
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already registered");
        }

        Role role = Role.STUDENT;
        String roleString = request.getRole();
        if (roleString != null && !roleString.isBlank()) {
            try {
                role = Role.valueOf(roleString.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body("Invalid user role specified: " + roleString);
            }
        }
        if (role == Role.ADMIN) {
            return ResponseEntity.status(403).body("Admin accounts cannot be created by signup");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(role);
        userRepository.save(user);

        if (role == Role.STUDENT && !studentRepository.existsByEmail(request.getEmail())) {
            Student student = new Student();
            student.setName(request.getName());
            student.setEmail(request.getEmail());
            student.setPassword(request.getPassword());
            studentRepository.save(student);
        }

        return ResponseEntity.ok(user);
    }
}