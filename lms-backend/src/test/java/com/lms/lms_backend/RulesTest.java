package com.lms.lms_backend;

import com.lms.lms_backend.model.*;
import com.lms.lms_backend.repository.*;
import com.lms.lms_backend.service.Completion;
import com.lms.lms_backend.service.Modules;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:lms;MODE=MySQL;NON_KEYWORDS=VALUE,KEY,TYPE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "jwt.secret=test-secret-that-is-long-enough-for-signing-tokens-1234567890",
        "spring.mail.username=test", "spring.mail.password=test", "gemini.api-key="})
@AutoConfigureMockMvc
class RulesTest {
    @Autowired MockMvc mvc;
    @Autowired CourseRepository courses;
    @Autowired StudentRepository students;
    @Autowired TaskRepository tasks;
    @Autowired SubmissionRepository submissions;
    @Autowired Modules modules;
    @Autowired Completion completion;

    private Course course(String title, int seats) {
        Course c = new Course();
        c.setTitle(title);
        c.setDescription("A course used by the tests");
        c.setInstructor("Tutor");
        c.setStartDate(LocalDate.now().plusDays(1));
        c.setEndDate(LocalDate.now().plusDays(30));
        c.setCapacity(seats);
        c.setTutorEmail("owner@test.com");
        c.setCertificatesEnabled(true);
        return courses.save(c);
    }

    private Student student(String email) {
        Student s = new Student();
        s.setName("Student");
        s.setEmail(email);
        s.setPassword("password123");
        return students.save(s);
    }

    private int enroll(Student s, Course c) {
        try {
            return mvc.perform(post("/api/enrollments").with(user(s.getEmail()).roles("STUDENT"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"studentId\":" + s.getId() + ",\"courseId\":" + c.getId() + "}"))
                    .andReturn().getResponse().getStatus();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void lastSeatGoesToOnlyOneStudent() {
        Course c = course("One seat", 1);
        Student a = student("a@test.com"), b = student("b@test.com");
        var first = CompletableFuture.supplyAsync(() -> enroll(a, c));
        var second = CompletableFuture.supplyAsync(() -> enroll(b, c));
        long won = java.util.stream.Stream.of(first.join(), second.join()).filter(status -> status < 300).count();
        assertEquals(1, won);
    }

    @Test
    void anotherTutorCannotSeeTheCoursework() throws Exception {
        Course c = course("Owned", 5);
        int status = mvc.perform(get("/api/work/course/" + c.getId()).with(user("other@test.com").roles("TUTOR")))
                .andReturn().getResponse().getStatus();
        assertEquals(403, status);
    }

    @Test
    void passingOpensTheNextModuleAndCompletesTheCourse() {
        Course c = course("Modules", 5);
        Task t = new Task();
        t.setCourseId(c.getId());
        t.setKind("ASSIGNMENT");
        t.setTitle("First");
        t = tasks.save(t);
        assertEquals(1, modules.openUpTo(c.getId(), "m@test.com"));
        assertNull(completion.percentage(c.getId(), "m@test.com"));

        Submission s = new Submission();
        s.setTaskId(t.getId());
        s.setCourseId(c.getId());
        s.setEmail("m@test.com");
        s.setScore(80);
        submissions.save(s);
        assertEquals(Integer.MAX_VALUE, modules.openUpTo(c.getId(), "m@test.com"));
        assertEquals(80, completion.percentage(c.getId(), "m@test.com"));
    }
}
