package com.lms.lms_backend.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/*
 * Key Difference
 * nullable = false → Database guarantee (last line of defense)
 * @NotBlank, @NotNull, @Size, etc. → Application validation
 * (stops bad input earlier with user-friendly errors)
 */

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Column(nullable = false, unique = true)
    private String title;

    @NotBlank(message = "Description is required")
    @Column(nullable = false)
    private String description;

    @NotBlank(message = "Instructor is required")
    @Column(nullable = false)
    private String instructor;

    @NotNull(message = "Starting Date is required")
    @FutureOrPresent(message = "Start date must be today or in the future")
    @Column(nullable = false)
    private LocalDate startDate;

    @NotNull(message = "Ending Date is required")
    @Future(message = "End date must be in the future")
    @Column(nullable = false)
    private LocalDate endDate;

    @Max(value = 500, message = "Capacity cannot exceed 500")
    @Positive(message = "Capacity is required")
    @Column(nullable = false)
    private int capacity;

    // One-to-Many relationship with Enrollment
    @JsonIgnore
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Enrollment> enrollments = new HashSet<>();

    // Set by the server, never taken from the request
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String tutorEmail;

    public String getTutorEmail() { return tutorEmail; }
    public void setTutorEmail(String tutorEmail) { this.tutorEmail = tutorEmail; }

    private String certificateMode; // LMS or TUTOR
    @Transient private String assignmentTitle;
    @Transient private String assignmentInstructions;
    public String getCertificateMode() { return certificateMode; }
    public void setCertificateMode(String m) { certificateMode = m; }
    public String getAssignmentTitle() { return assignmentTitle; }
    public void setAssignmentTitle(String t) { assignmentTitle = t; }
    public String getAssignmentInstructions() { return assignmentInstructions; }
    public void setAssignmentInstructions(String t) { assignmentInstructions = t; }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Boolean certificatesEnabled; // off until the tutor switches it on
    public Boolean getCertificatesEnabled() { return certificatesEnabled; }
    public void setCertificatesEnabled(Boolean on) { certificatesEnabled = on; }

    // No-arg constructor
    public Course() {}

    // Parameterized constructor
    public Course(String title, String description, String instructor,
                  LocalDate startDate, LocalDate endDate, int capacity) {
        this.title = title;
        this.description = description;
        this.instructor = instructor;
        this.startDate = startDate;
        this.endDate = endDate;
        this.capacity = capacity;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public Set<Enrollment> getEnrollments() { return enrollments; }
    public void setEnrollments(Set<Enrollment> enrollments) { this.enrollments = enrollments; }
}
