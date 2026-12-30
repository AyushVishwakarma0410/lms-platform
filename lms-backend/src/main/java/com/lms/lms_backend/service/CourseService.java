package com.lms.lms_backend.service;

import com.lms.lms_backend.controller.CourseController;
import com.lms.lms_backend.model.Course;
import com.lms.lms_backend.repository.CourseRepository;
import org.springframework.stereotype.Service;
import com.lms.lms_backend.exception.CourseNotFoundException;


import java.util.List;
import java.util.Optional;


@Service
public class CourseService {

    private final CourseRepository courseRepository;

    // Constructor Injection (recommended in Spring)
    public CourseService(CourseRepository courseRepository){
        this.courseRepository = courseRepository;
    }

    public List<Course> getAllCourses(){
        return courseRepository.findAll();
    }

    public Optional<Course> getCourseById(Long id){
        return courseRepository.findById(id);
    }

    public Course createCourse(Course course){
        return courseRepository.save(course);
    }

    public Course updateCourse(Long id,Course updatedCourse){
        return courseRepository.findById(id).map(course -> {
            course.setTitle(updatedCourse.getTitle());
            course.setDescription(updatedCourse.getDescription());
            course.setInstructor(updatedCourse.getInstructor());
            course.setStartDate(updatedCourse.getStartDate());
            course.setEndDate(updatedCourse.getEndDate());
            course.setCapacity(updatedCourse.getCapacity());
            course.setCertificateMode(updatedCourse.getCertificateMode());
            return courseRepository.save(course);
        }).orElseThrow(() -> new CourseNotFoundException(id));
    }
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new CourseNotFoundException(id);
        }
        courseRepository.deleteById(id);
    }


}
