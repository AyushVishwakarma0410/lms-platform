package com.lms.lms_backend.model;

import jakarta.persistence.*;
import lombok.Data;

@Data @Entity
@Table(name = "submissions", uniqueConstraints = @UniqueConstraint(columnNames = {"taskId", "email"}),
       indexes = @Index(columnList = "courseId"))
public class Submission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "taskId") private Long taskId;
    @Column(name = "courseId") private Long courseId;
    @Column(name = "email") private String email;
    private String name;
    @Column(length = 4000)
    private String answer;
    private Integer score; // percentage, null until graded
    private String feedback;
    private Integer attempts;
    private String retake; // REQUESTED, ALLOWED or DENIED
    private Boolean pending; // a new attempt is waiting for marking
    @Transient private boolean graded;
}
