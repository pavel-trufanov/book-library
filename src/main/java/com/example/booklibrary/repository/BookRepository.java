package com.example.booklibrary.repository;

import com.example.booklibrary.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * Searches for books whose title contains the given text, ignoring case.
     * <p>
     * This is a Spring Data JPA "derived query": Spring generates the SQL from
     * the method name alone, so no implementation is needed here. For example,
     * findByTitleContainingIgnoreCase("the") matches "The Hobbit",
     * "The Great Gatsby", etc.
     * <p>
     * (Provided for you — your task is to expose this through the service and a
     * new controller endpoint. See TASK.md.)
     */
    List<Book> findByTitleContainingIgnoreCase(String title);

}
