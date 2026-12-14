package com.example.bookstore;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.bookstore.domain.Category;
import com.example.bookstore.domain.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class CategoryRepositoryTest {

    @Autowired
    private CategoryRepository categories;

    @Test
    void createCategory() {
        Category category = categories.save(new Category("Poetry"));
        assertThat(category.getId()).isNotNull();
    }

    @Test
    void searchByName() {
        categories.save(new Category("Poetry"));
        assertThat(categories.findByName("Poetry")).hasSize(1);
    }

    @Test
    void deleteCategory() {
        Category category = categories.save(new Category("Poetry"));
        categories.delete(category);
        assertThat(categories.findByName("Poetry")).isEmpty();
    }
}
