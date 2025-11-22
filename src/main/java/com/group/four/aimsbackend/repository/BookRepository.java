package com.group.four.aimsbackend.repository;

import com.group.four.aimsbackend.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByAuthorsContaining(String author);
    List<Book> findByPublisher(String publisher);
    List<Book> findByGenre(String genre);
}