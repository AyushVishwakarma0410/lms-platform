package com.lms.lms_backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
public class StudentDashboardController {

    @GetMapping("/dashboard")
    public String getStudentDashboard() {
        return "Welcome to the Student Dashboard!";
    }
}
