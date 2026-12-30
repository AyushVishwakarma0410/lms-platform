package com.lms.lms_backend.repository;

import com.lms.lms_backend.model.HelpMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface HelpMessageRepository extends JpaRepository<HelpMessage, Long> {
    List<HelpMessage> findByEmailOrderById(String email);
}
