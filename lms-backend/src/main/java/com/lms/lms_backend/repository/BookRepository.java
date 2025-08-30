package com.lms.lms_backend.repository;

import com.lms.lms_backend.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {

    // You can add custom queries if needed, for example:
    Book findByIsbn(String isbn);
}
