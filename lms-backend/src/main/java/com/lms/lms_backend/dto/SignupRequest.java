package com.lms.lms_backend.dto;

import com.lms.lms_backend.model.Role; // Keep import for clarity if needed elsewhere

public class SignupRequest {
    private String name;
    private String email;
    private String password;
    private String role; // CHANGED to String to avoid deserialization errors

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Updated getters/setters to use String
    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}