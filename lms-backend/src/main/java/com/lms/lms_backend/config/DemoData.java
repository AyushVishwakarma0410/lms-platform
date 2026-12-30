package com.lms.lms_backend.config;

import com.lms.lms_backend.model.*;
import com.lms.lms_backend.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Creates demo accounts only when app.demo.password is set
@Component
public class DemoData implements CommandLineRunner {
    private final UserRepository users;
    private final StudentRepository students;
    private final PasswordEncoder encoder;
    @Value("${app.demo.password:}")
    private String password;

    public DemoData(UserRepository users, StudentRepository students, PasswordEncoder encoder) {
        this.users = users;
        this.students = students;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (password.isBlank()) return;
        for (Role role : new Role[]{Role.TUTOR, Role.STUDENT}) { // never a public admin
            String name = "Demo " + role.name().toLowerCase();
            String email = role.name().toLowerCase() + "@demo.example";
            if (users.findByEmail(email).isPresent()) continue;
            User u = new User();
            u.setName(name);
            u.setEmail(email);
            u.setPassword(encoder.encode(password));
            u.setRole(role);
            users.save(u);
            if (role == Role.STUDENT && !students.existsByEmail(email)) {
                Student s = new Student();
                s.setName(name);
                s.setEmail(email);
                s.setPassword(u.getPassword());
                students.save(s);
            }
        }
    }
}
