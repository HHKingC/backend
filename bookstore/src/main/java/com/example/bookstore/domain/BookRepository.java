package com.example.bookstore.domain;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends CrudRepository<Book, Long> {

    // http://localhost:8080/api/books/search/findByTitle?title=Animal%20Farm
    List<Book> findByTitle(@Param("title") String title);
}
