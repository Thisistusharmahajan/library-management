package com.example.library.repository;

import com.example.library.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    @Query("SELECT b FROM Book b WHERE LOWER(b.branch) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(b.subject) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Book> searchBooks(String search);
}