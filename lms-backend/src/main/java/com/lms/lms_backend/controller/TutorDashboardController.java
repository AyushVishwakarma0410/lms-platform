package com.lms.lms_backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tutor")
public class TutorDashboardController {

    @GetMapping("/dashboard")
    public String getTutorDashboard() {
        return "Welcome to the Tutor Dashboard!";
    }
}
