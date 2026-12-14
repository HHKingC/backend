package com.example.bookstore;

import com.example.bookstore.domain.Book;
import com.example.bookstore.domain.BookRepository;
import com.example.bookstore.domain.Category;
import com.example.bookstore.domain.CategoryRepository;
import com.example.bookstore.domain.User;
import com.example.bookstore.domain.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class BookstoreApplication {
    public static void main(String[] args) {
        SpringApplication.run(BookstoreApplication.class, args);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CommandLineRunner demoData(BookRepository repository, CategoryRepository categoryRepository,
            UserRepository userRepository, PasswordEncoder encoder) {
        return args -> {
            userRepository.save(new User("user", encoder.encode("user"), "user@example.com", "USER"));
            userRepository.save(new User("admin", encoder.encode("admin"), "admin@example.com", "ADMIN"));

            Category fiction = categoryRepository.save(new Category("Fiction"));
            Category scifi = categoryRepository.save(new Category("Sci-fi"));
            categoryRepository.save(new Category("Non-fiction"));

            repository.save(new Book("A Farewell to Arms", "Ernest Hemingway", 1929, "1232323-21", 19.90, fiction));
            repository.save(new Book("Animal Farm", "George Orwell", 1945, "2212343-5", 14.50, scifi));
        };
    }
}
