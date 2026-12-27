package com.lms.lms_backend.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import com.lms.lms_backend.exception.EmailAlreadyExistsException;
import com.lms.lms_backend.exception.StudentNotFoundException;
import com.lms.lms_backend.model.Student;
import com.lms.lms_backend.repository.StudentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private PasswordEncoder encoder;

    // Constructor injection
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // ✅ Create / save student with duplicate email check
    @Transactional
    public Student addStudent(Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new EmailAlreadyExistsException("Email already registered: " + student.getEmail());
        }
        student.setPassword(encoder.encode(student.getPassword()));
        return studentRepository.save(student);
    }

    // ✅ Get all students
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // ✅ Get student by ID
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));
    }

    // ✅ Update student
    @Transactional
    public Student updateStudent(Long id, Student updatedStudent) {
        Student student = getStudentById(id);

        // If email changed, check for duplicate again
        if (!student.getEmail().equals(updatedStudent.getEmail())
                && studentRepository.existsByEmail(updatedStudent.getEmail())) {
            throw new EmailAlreadyExistsException("Email already registered: " + updatedStudent.getEmail());
        }

        student.setName(updatedStudent.getName());
        student.setEmail(updatedStudent.getEmail());
        if (updatedStudent.getPassword() != null) student.setPassword(encoder.encode(updatedStudent.getPassword()));
        student.setEnrolledCourses(updatedStudent.getEnrolledCourses());

        return studentRepository.save(student);
    }

    // ✅ Delete student
    @Transactional
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }
}
