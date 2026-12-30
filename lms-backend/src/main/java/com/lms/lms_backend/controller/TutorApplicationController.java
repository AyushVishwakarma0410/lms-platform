package com.lms.lms_backend.controller;

import com.lms.lms_backend.model.*;
import com.lms.lms_backend.repository.*;
import com.lms.lms_backend.service.Mailer;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth/tutor")
public class TutorApplicationController {
    @org.springframework.beans.factory.annotation.Value("${app.site-url:http://localhost:5173}")
    private String site;
    private static final String PUBLIC_MAIL = ".*@(gmail|yahoo|outlook|hotmail|icloud|proton|protonmail|rediffmail)\\..*";

    private final TutorApplicationRepository applications;
    private final UserRepository users;
    private final ProfileRepository profiles;
    private final PasswordEncoder encoder;
    private final Mailer mailer;

    public TutorApplicationController(TutorApplicationRepository applications, UserRepository users,
                                      ProfileRepository profiles, PasswordEncoder encoder, Mailer mailer) {
        this.applications = applications;
        this.users = users;
        this.profiles = profiles;
        this.encoder = encoder;
        this.mailer = mailer;
    }

    record Application(String name, String email, String password, LocalDate dob, String phone,
                       String institution, String institutionEmail) {}

    @PostMapping("/apply")
    public ResponseEntity<String> apply(@RequestBody Application a) {
        for (String s : new String[]{a.name(), a.email(), a.password(), a.phone(), a.institution(), a.institutionEmail()}) {
            if (s == null || s.isBlank()) return ResponseEntity.badRequest().body("All fields are required");
        }
        String institutionEmail = a.institutionEmail().trim().toLowerCase();
        if (institutionEmail.matches(PUBLIC_MAIL) || institutionEmail.equalsIgnoreCase(a.email())) {
            return ResponseEntity.badRequest().body("Use your institution's official email address");
        }
        if (users.findByEmail(a.email()).isPresent()
                || applications.existsByEmailAndStatusAndExpiresAtAfter(a.email(), "PENDING", LocalDateTime.now())) {
            return ResponseEntity.badRequest().body("This email already has an account or a pending request");
        }
        TutorApplication t = new TutorApplication();
        t.setName(a.name());
        t.setEmail(a.email());
        t.setPasswordHash(encoder.encode(a.password()));
        t.setDob(a.dob());
        t.setPhone(a.phone());
        t.setInstitution(a.institution());
        t.setInstitutionEmail(institutionEmail);
        t.setToken(UUID.randomUUID().toString());
        t.setStatus("PENDING");
        t.setExpiresAt(LocalDateTime.now().plusDays(7));
        applications.save(t);
        mailer.send(institutionEmail, "Please verify a tutor",
                a.name() + " asked to teach on LAERVIK as a member of " + a.institution()
                        + ".\nReview the details (valid for 7 days): " + site + "/review/" + t.getToken());
        return ResponseEntity.ok("Request sent to your institution. You will get an email once it is approved.");
    }

    @GetMapping("/review/{token}")
    public ResponseEntity<TutorApplication> view(@PathVariable String token) {
        return ResponseEntity.of(applications.findByToken(token));
    }

    // A POST, so that mail scanners opening the link cannot approve anyone
    @PostMapping("/review/{token}")
    @Transactional
    public ResponseEntity<String> decide(@PathVariable String token, @RequestParam boolean approve) {
        TutorApplication t = applications.findByToken(token).orElse(null);
        if (t == null || !"PENDING".equals(t.getStatus()) || t.getExpiresAt().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body("This request is no longer open");
        }
        if (approve) {
            if (users.findByEmail(t.getEmail()).isPresent()) {
                return ResponseEntity.badRequest().body("An account with this email already exists");
            }
            User user = new User();
            user.setName(t.getName());
            user.setEmail(t.getEmail());
            user.setPassword(t.getPasswordHash());
            user.setRole(Role.TUTOR);
            users.save(user);
            Profile p = new Profile();
            p.setEmail(t.getEmail());
            p.setDob(t.getDob());
            p.setPhone(t.getPhone());
            p.setInstitution(t.getInstitution());
            p.setInstitutionEmail(t.getInstitutionEmail());
            profiles.save(p);
        }
        t.setStatus(approve ? "APPROVED" : "REJECTED");
        mailer.send(t.getEmail(), "Your tutor request", approve
                ? "Your institution approved your request. Log in at " + site + "/login"
                : "Your institution did not approve your request.");
        return ResponseEntity.ok(approve ? "Approved. The tutor has been emailed." : "Rejected.");
    }
}
