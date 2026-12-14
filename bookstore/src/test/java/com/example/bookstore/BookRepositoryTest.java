package com.example.bookstore;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.bookstore.domain.Book;
import com.example.bookstore.domain.BookRepository;
import com.example.bookstore.domain.Category;
import com.example.bookstore.domain.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class BookRepositoryTest {

    @Autowired
    private BookRepository books;

    @Autowired
    private CategoryRepository categories;

    private Book saveBook() {
        Category category = categories.save(new Category("Test category"));
        return books.save(new Book("Test book", "Tester", 2000, "111-1", 10.0, category));
    }

    @Test
    void createBook() {
        assertThat(saveBook().getId()).isNotNull();
    }

    @Test
    void searchByTitle() {
        saveBook();
        assertThat(books.findByTitle("Test book"))
                .extracting(Book::getAuthor)
                .containsExactly("Tester");
    }

    @Test
    void deleteBook() {
        Book book = saveBook();
        books.delete(book);
        assertThat(books.findByTitle("Test book")).isEmpty();
    }
}
