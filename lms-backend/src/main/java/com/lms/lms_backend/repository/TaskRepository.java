package com.lms.lms_backend.repository;

import com.lms.lms_backend.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByCourseIdOrderById(Long courseId);
}
