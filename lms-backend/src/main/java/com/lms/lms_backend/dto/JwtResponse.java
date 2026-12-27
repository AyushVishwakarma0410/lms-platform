package com.lms.lms_backend.dto;

public record JwtResponse(String token, Long id, String name, String email, String role, Long studentId) {
}
