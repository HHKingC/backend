package com.example.bookstore;

import com.example.bookstore.domain.Book;
import com.example.bookstore.domain.BookRepository;
import com.example.bookstore.domain.Category;
import com.example.bookstore.domain.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BookstoreApplication {
    public static void main(String[] args) {
        SpringApplication.run(BookstoreApplication.class, args);
    }

    @Bean
    public CommandLineRunner demoData(BookRepository repository, CategoryRepository categoryRepository) {
        return args -> {
            Category fiction = categoryRepository.save(new Category("Fiction"));
            Category scifi = categoryRepository.save(new Category("Sci-fi"));
            categoryRepository.save(new Category("Non-fiction"));

            repository.save(new Book("A Farewell to Arms", "Ernest Hemingway", 1929, "1232323-21", 19.90, fiction));
            repository.save(new Book("Animal Farm", "George Orwell", 1945, "2212343-5", 14.50, scifi));
        };
    }
}
