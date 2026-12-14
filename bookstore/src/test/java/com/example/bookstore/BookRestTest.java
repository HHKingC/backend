package com.example.bookstore;

import static org.assertj.core.api.Assertions.assertThat;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.bookstore.domain.Book;
import com.example.bookstore.domain.BookRepository;
import com.example.bookstore.domain.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // changes are rolled back after each test
class BookRestTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private BookRepository books;

    @Autowired
    private CategoryRepository categories;

    private Book existingBook() {
        return books.findByTitle("Animal Farm").get(0);
    }

    @Test
    @WithMockUser
    void getAllBooks() throws Exception {
        mvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].title").exists());
    }

    @Test
    @WithMockUser
    void getBookById() throws Exception {
        mvc.perform(get("/books/{id}", existingBook().getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Animal Farm"))
                .andExpect(jsonPath("$.category.name").value("Sci-fi"))
                .andExpect(jsonPath("$.category.books").doesNotExist());
    }

    @Test
    @WithMockUser
    void unknownBookReturns404() throws Exception {
        mvc.perform(get("/books/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void booksRequireLogin() throws Exception {
        mvc.perform(get("/books"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void apiRequiresLogin() throws Exception {
        mvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void apiSearchByTitle() throws Exception {
        mvc.perform(get("/api/books/search/findByTitle")
                        .param("title", "Animal Farm")
                        .with(httpBasic("user", "user")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.books[0].title").value("Animal Farm"));
    }

    @Test
    void apiAddBook() throws Exception {
        Long categoryId = categories.findByName("Fiction").get(0).getId();
        String json = """
                {"title": "REST book", "author": "Tester", "publicationYear": 2000,
                 "isbn": "222-2", "price": 12.5,
                 "category": "http://localhost/api/categories/%d"}
                """.formatted(categoryId);

        mvc.perform(post("/api/books")
                        .with(httpBasic("user", "user"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        assertThat(books.findByTitle("REST book")).hasSize(1);
    }

    @Test
    void userCannotDelete() throws Exception {
        mvc.perform(delete("/api/books/{id}", existingBook().getId())
                        .with(httpBasic("user", "user")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanDelete() throws Exception {
        Long id = existingBook().getId();

        mvc.perform(delete("/api/books/{id}", id)
                        .with(httpBasic("admin", "admin")))
                .andExpect(status().isNoContent());

        assertThat(books.existsById(id)).isFalse();
    }
}
