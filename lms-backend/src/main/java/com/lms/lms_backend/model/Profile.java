package com.lms.lms_backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data @Entity @Table(name = "profiles")
public class Profile {
    @Id private String email;
    private LocalDate dob;
    private String phone;
    private String institution;
    private String institutionEmail;
}
