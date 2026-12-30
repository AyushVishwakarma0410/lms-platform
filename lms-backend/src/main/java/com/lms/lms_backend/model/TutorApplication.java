package com.lms.lms_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @Entity @Table(name = "tutor_applications")
public class TutorApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    @JsonIgnore private String passwordHash;
    private LocalDate dob;
    private String phone;
    private String institution;
    private String institutionEmail;
    @JsonIgnore private String token;
    private String status; // PENDING, APPROVED or REJECTED
    private LocalDateTime expiresAt;
}
