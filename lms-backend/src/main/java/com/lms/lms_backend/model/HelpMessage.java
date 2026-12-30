package com.lms.lms_backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data @Entity @Table(name = "help_messages")
public class HelpMessage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String email; // owner of the conversation
    private boolean fromAdmin;
    @Column(length = 2000)
    private String text;
    private LocalDateTime sentAt;
}
