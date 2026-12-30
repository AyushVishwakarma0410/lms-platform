package com.lms.lms_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "materials")
public class Material {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long courseId;
    private Integer module;
    private String title;
    private String type;   // BOOK, NOTES or VIDEO
    private String url;    // YouTube link, null for uploaded files
    @JsonIgnore
    private String storedName;

    public boolean isFile() {
        return storedName != null;
    }
}
