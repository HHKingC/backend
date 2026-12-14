package com.example.bookstore;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.bookstore.domain.User;
import com.example.bookstore.domain.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository users;

    private User saveUser() {
        return users.save(new User("tester", "hash", "tester@example.com", "USER"));
    }

    @Test
    void createUser() {
        assertThat(saveUser().getId()).isNotNull();
    }

    @Test
    void searchByUsername() {
        saveUser();
        assertThat(users.findByUsername("tester"))
                .get()
                .extracting(User::getEmail)
                .isEqualTo("tester@example.com");
    }

    @Test
    void deleteUser() {
        users.delete(saveUser());
        assertThat(users.findByUsername("tester")).isEmpty();
    }
}
