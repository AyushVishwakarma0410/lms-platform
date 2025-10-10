package com.lms.lms_backend.exception;

public class CourseNotFoundException extends RuntimeException {
  public CourseNotFoundException(Long id) {
    super("Course not found with id " + id);
  }
}
