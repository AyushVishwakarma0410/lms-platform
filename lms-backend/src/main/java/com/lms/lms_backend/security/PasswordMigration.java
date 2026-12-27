package com.lms.lms_backend.security;

import com.lms.lms_backend.repository.StudentRepository;
import com.lms.lms_backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Hashes old plain-text passwords at startup. Already hashed ones are skipped.
@Component
public class PasswordMigration implements CommandLineRunner {
    private final UserRepository users;
    private final StudentRepository students;
    private final PasswordEncoder encoder;

    public PasswordMigration(UserRepository users, StudentRepository students, PasswordEncoder encoder) {
        this.users = users;
        this.students = students;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        users.findAll().stream().filter(u -> plain(u.getPassword())).forEach(u -> {
            u.setPassword(encoder.encode(u.getPassword()));
            users.save(u);
        });
        students.findAll().stream().filter(s -> plain(s.getPassword())).forEach(s -> {
            s.setPassword(encoder.encode(s.getPassword()));
            students.save(s);
        });
    }

    private boolean plain(String p) {
        return p != null && !p.startsWith("$2");
    }
}
