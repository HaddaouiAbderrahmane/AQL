package com.tp.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Testcontainers
public class UserServiceTest {

    @Container
    private static final MariaDBContainer<?> mariaDB = new MariaDBContainer<>("mariadb:10.6")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    private UserService userService;
    private JdbcUserRepository userRepository;

    @BeforeEach
    public void setUp() {
        String url = mariaDB.getJdbcUrl();
        String username = mariaDB.getUsername();
        String password = mariaDB.getPassword();

        userRepository = new JdbcUserRepository(url, username, password);
        userRepository.createUserTable();
        userService = new UserService(userRepository);
    }

    @Test
    public void testGetUserByIdWithTestcontainers() {
        // Arrange
        long userId = 1L;
        User expectedUser = new User(userId, "John Doe");
        userRepository.saveUser(expectedUser);

        // Act
        User result = userService.getUserById(userId);

        // Assert
        assertNotNull(result);
        assertEquals(expectedUser.getId(), result.getId());
        assertEquals(expectedUser.getName(), result.getName());
    }
}
