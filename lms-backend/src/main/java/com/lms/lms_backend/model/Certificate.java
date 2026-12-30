package com.lms.lms_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data @Entity
@Table(name = "certificates", uniqueConstraints = @UniqueConstraint(columnNames = {"courseId", "email"}))
public class Certificate {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "courseId") private Long courseId;
    @Column(name = "email") private String email;
    private String name;
    private String courseTitle;
    private String instructor;
    private int percentage;
    private String status; // REQUESTED, ISSUED or REJECTED
    private String reason;
    private String code;
    private LocalDate issuedOn;
    @JsonIgnore private String storedName; // set when the tutor uploads a PDF
    public boolean isUploaded() { return storedName != null; }
}
