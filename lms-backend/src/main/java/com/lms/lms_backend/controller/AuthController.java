package com.lms.lms_backend.controller;

import com.lms.lms_backend.dto.LoginRequest;
import com.lms.lms_backend.dto.SignupRequest;
import com.lms.lms_backend.model.Role;
import com.lms.lms_backend.model.User;
import com.lms.lms_backend.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ---------------- LOGIN ----------------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        User user = userOpt.get();

        // NOTE: This checks plaintext password and should be replaced with a proper
        // password encoder (like BCrypt) in a production application.
        if (!request.getPassword().equals(user.getPassword())) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        // Return user object directly for frontend
        return ResponseEntity.ok(user);
    }

    // ---------------- SIGNUP ----------------
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {

        Optional<User> existing = userRepository.findByEmail(request.getEmail());
        if (existing.isPresent()) {
            return ResponseEntity.badRequest().body("Email already registered");
        }

        // --- Role Handling Implementation ---
        Role userRole = Role.STUDENT; // Default role if none provided or invalid
        String roleString = request.getRole();

        if (roleString != null && !roleString.trim().isEmpty()) {
            try {
                // Convert the incoming string (e.g., "STUDENT") to the enum
                userRole = Role.valueOf(roleString.toUpperCase());
            } catch (IllegalArgumentException e) {
                // If the provided role string doesn't match an enum constant
                return ResponseEntity.badRequest().body("Invalid user role specified: " + roleString);
            }
        }
        // --- End Role Handling ---

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(userRole); // Set the validated/default role

        userRepository.save(user);

        return ResponseEntity.ok(user);
    }
}