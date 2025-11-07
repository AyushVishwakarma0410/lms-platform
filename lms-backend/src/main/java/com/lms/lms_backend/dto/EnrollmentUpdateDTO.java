package com.lms.lms_backend.dto;

import com.lms.lms_backend.model.EnrollmentStatus;

public class EnrollmentUpdateDTO {
    private EnrollmentStatus status;
    private Integer progress;
    private String grade;
    private String notes;

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }

    public Integer getProgress() {
        return progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
