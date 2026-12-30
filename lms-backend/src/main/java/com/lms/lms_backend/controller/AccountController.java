package com.lms.lms_backend.controller;

import com.lms.lms_backend.model.*;
import com.lms.lms_backend.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AccountController {
    private final ProfileRepository profiles;
    private final HelpMessageRepository messages;

    public AccountController(ProfileRepository profiles, HelpMessageRepository messages) {
        this.profiles = profiles;
        this.messages = messages;
    }

    @GetMapping("/profile")
    public Profile profile(Authentication auth) {
        return profiles.findById(auth.getName()).orElseGet(() -> {
            Profile p = new Profile();
            p.setEmail(auth.getName());
            return p;
        });
    }

    @PutMapping("/profile")
    public Profile save(@RequestBody Profile changes, Authentication auth) {
        Profile p = profile(auth);
        p.setDob(changes.getDob());
        p.setPhone(changes.getPhone());
        boolean tutor = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TUTOR"));
        if (!tutor) p.setInstitution(changes.getInstitution()); // a tutor's institution is verified
        return profiles.save(p);
    }

    record Text(String text) {}

    @GetMapping("/help")
    public List<HelpMessage> mine(Authentication auth) {
        return messages.findByEmailOrderById(auth.getName());
    }

    @PostMapping("/help")
    public ResponseEntity<?> ask(@RequestBody Text body, Authentication auth) {
        return add(auth.getName(), false, body.text());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/help/threads")
    public List<String> threads() {
        return messages.findAll().stream().map(HelpMessage::getEmail).distinct().toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/help/thread")
    public List<HelpMessage> thread(@RequestParam String email) {
        return messages.findByEmailOrderById(email);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/help/thread")
    public ResponseEntity<?> reply(@RequestParam String email, @RequestBody Text body) {
        return add(email, true, body.text());
    }

    private ResponseEntity<?> add(String email, boolean fromAdmin, String text) {
        if (text == null || text.isBlank() || text.length() > 2000) {
            return ResponseEntity.badRequest().body("Write a message of up to 2000 characters");
        }
        HelpMessage m = new HelpMessage();
        m.setEmail(email);
        m.setFromAdmin(fromAdmin);
        m.setText(text.trim());
        m.setSentAt(LocalDateTime.now());
        return ResponseEntity.ok(messages.save(m));
    }
}
