package com.lms.lms_backend.service;

import com.lms.lms_backend.dto.EnrollmentRequestDTO;
import com.lms.lms_backend.dto.EnrollmentResponseDTO;
import com.lms.lms_backend.dto.EnrollmentUpdateDTO;
import com.lms.lms_backend.exception.ResourceNotFoundException;
import com.lms.lms_backend.exception.ConflictException;
import com.lms.lms_backend.model.Enrollment;
import com.lms.lms_backend.model.Student;
import com.lms.lms_backend.model.Course;
import com.lms.lms_backend.model.EnrollmentStatus;
import com.lms.lms_backend.repository.EnrollmentRepository;
import com.lms.lms_backend.repository.StudentRepository;
import com.lms.lms_backend.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private com.lms.lms_backend.repository.ProgressRepository progressRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             StudentRepository studentRepository,
                             CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional
    public EnrollmentResponseDTO enroll(EnrollmentRequestDTO req) {
        Long sid = req.getStudentId();
        Long cid = req.getCourseId();

        // Lock first: other enrollments for this course wait here
        Course course = progressRepository.lockCourse(cid)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", cid));
        Enrollment existing = progressRepository.find(sid, cid).orElse(null);
        if (existing != null && existing.getStatus() != EnrollmentStatus.WITHDRAWN) {
            throw new ConflictException("Student already enrolled in this course");
        }
        if (progressRepository.enrolled(cid).size() >= course.getCapacity()) {
            throw new ConflictException("This course is full");
        }
        Student student = studentRepository.findById(sid)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", sid));

        Enrollment e = existing != null ? existing : new Enrollment(student, course);
        if (existing != null) e.setStatus(EnrollmentStatus.ENROLLED); // rejoining
        if (req.getNotes() != null) e.setNotes(req.getNotes());

        Enrollment saved = enrollmentRepository.save(e);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public EnrollmentResponseDTO getById(Long id) {
        Enrollment e = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", "id", id));
        return toResponse(e);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponseDTO> getByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId).stream()
                .filter(e -> e.getStatus() != EnrollmentStatus.WITHDRAWN)
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponseDTO> getByCourse(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId).stream()
                .filter(e -> e.getStatus() != EnrollmentStatus.WITHDRAWN)
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public EnrollmentResponseDTO update(Long id, EnrollmentUpdateDTO req) {
        Enrollment e = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", "id", id));

        if (req.getStatus() != null) e.setStatus(req.getStatus());
        if (req.getGrade() != null) e.setGrade(req.getGrade());
        if (req.getNotes() != null) e.setNotes(req.getNotes());

        return toResponse(enrollmentRepository.save(e));
    }

    @Transactional
    public void withdraw(Long id) {
        Enrollment e = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", "id", id));
        e.setStatus(com.lms.lms_backend.model.EnrollmentStatus.WITHDRAWN);
        enrollmentRepository.save(e);
    }

    private EnrollmentResponseDTO toResponse(Enrollment e) {
        EnrollmentResponseDTO r = new EnrollmentResponseDTO();
        r.setId(e.getId());
        r.setStudentId(e.getStudent().getId());
        r.setCourseId(e.getCourse().getId());
        r.setStatus(e.getStatus());
        r.setEnrolledAt(e.getEnrolledAt());
        r.setProgress(e.getProgress());
        r.setGrade(e.getGrade());
        r.setNotes(e.getNotes());
        return r;
    }
}
