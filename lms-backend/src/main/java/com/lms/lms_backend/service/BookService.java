package com.lms.lms_backend.service;

import com.lms.lms_backend.repository.BookRepository;
import com.lms.lms_backend.model.Book;
import com.lms.lms_backend.exception.BookNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
public class BookService {

    private final BookRepository bookRepository;

    // constructor injection
    public BookService(BookRepository bookRepository){
        this.bookRepository = bookRepository;
    }

    // create / save book
    @Transactional
    public Book addBook(Book book){
        return bookRepository.save(book);
    }

    // get All books
    public List<Book> getAllBooks(){
        return bookRepository.findAll();
    }

    // get book by id
    public Book getBookById(Long id){
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book not found with id:" + id));
    }

    //update book
    @Transactional
    public Book updateBook(Long id, Book updateBook){
        Book book = getBookById(id);
        book.setTitle(updateBook.getTitle());
        book.setAuthor(updateBook.getAuthor());
        book.setIsbn(updateBook.getIsbn());
        book.setPublishedYear(updateBook.getPublishedYear());
        book.setAvailableCopies(updateBook.getAvailableCopies());
        return bookRepository.save(book);
    }

    // delete book
    @Transactional
    public void deleteBook(Long id){
        if(!bookRepository.existsById(id)){
            throw new BookNotFoundException("Book not found with id : "+ id);
        }

        bookRepository.deleteById(id);
    }


}
