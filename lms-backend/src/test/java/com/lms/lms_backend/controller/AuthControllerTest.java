package com.lms.lms_backend.controller;

import com.lms.lms_backend.dto.SignupRequest;
import com.lms.lms_backend.model.Student;
import com.lms.lms_backend.model.User;
import com.lms.lms_backend.repository.StudentRepository;
import com.lms.lms_backend.repository.UserRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    private final UserRepository users = mock(UserRepository.class);
    private final StudentRepository students = mock(StudentRepository.class);
    private final AuthController controller = new AuthController(users, students);

    private SignupRequest request(String role) {
        SignupRequest r = mock(SignupRequest.class);
        when(r.getName()).thenReturn("Asha");
        when(r.getEmail()).thenReturn("asha@example.com");
        when(r.getPassword()).thenReturn("secret123");
        when(r.getRole()).thenReturn(role);
        return r;
    }

    @Test
    void studentSignupCreatesBothRecords() {
        var response = controller.signup(request("STUDENT"));

        assertEquals(200, response.getStatusCode().value());
        verify(users).save(any(User.class));
        verify(students).save(any(Student.class));
    }

    @Test
    void adminSignupIsRejected() {
        var response = controller.signup(request("ADMIN"));

        assertEquals(403, response.getStatusCode().value());
        verify(users, never()).save(any(User.class));
    }
}