package com.lms.lms_backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data @Entity @Table(name = "tasks")
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long courseId;
    private String kind; // QUIZ or ASSIGNMENT
    private String title;
    @Column(length = 4000)
    private String instructions;
    private Boolean mandatory;
    private Boolean requiresPrevious;
    private Integer module;
    private LocalDate dueDate;
    private Integer maxAttempts;
    private String retake; // UNLIMITED, LIMITED or REQUEST
    private Integer maxMarks;
    private Integer passMarks;
    @ElementCollection(fetch = FetchType.EAGER) @OrderColumn
    private List<Question> questions = new ArrayList<>();

    public int total() {
        return maxMarks == null || maxMarks < 1 ? 100 : maxMarks;
    }

    // Scores are stored as percentages, so compare in percent
    public boolean passed(Integer score) {
        int needed = passMarks == null ? (kind.equals("QUIZ") ? 60 : 40) : Math.round(passMarks * 100f / total());
        return score != null && score >= needed;
    }

    @Data @Embeddable
    public static class Question {
        private String prompt;
        private String a;
        private String b;
        private String c;
        private String d;
        private Integer correct; // CHOICE: 0 to 3
        private String type; // CHOICE, FILL, TRUEFALSE or WRITTEN
        private String fillAnswer; // FILL text, or "true" / "false"
        private Integer marks;
        private String grader; // WRITTEN: TUTOR or AI
        @Column(length = 2000)
        private String modelAnswer;

        public int worth() {
            return marks == null || marks < 1 ? 1 : marks;
        }
    }
}
