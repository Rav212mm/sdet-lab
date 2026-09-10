package com.sdetlab.db;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Tag;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@Feature("Testy integracyjne — baza danych PostgreSQL")
@Tag("db")
@Tag("integration")
class UserRepositoryTest {

    // static = jeden kontener dla wszystkich testów w klasie (szybciej)
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    private static Connection connection;
    private UserRepository repository;

    @BeforeAll
    static void setupConnection() throws SQLException {
        connection = DriverManager.getConnection(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword()
        );
    }

    @BeforeEach
    void setup() throws SQLException {
        repository = new UserRepository(connection);
        repository.createTable();
    }

    @AfterEach
    void cleanup() throws SQLException {
        try (var stmt = connection.createStatement()) {
            stmt.execute("TRUNCATE TABLE users RESTART IDENTITY");
        }
    }

    @AfterAll
    static void closeConnection() throws SQLException {
        if (connection != null) connection.close();
    }

    @Test
    @Description("Wstawienie użytkownika i odnalezienie go po email")
    void shouldInsertAndFindUser() throws SQLException {
        repository.insertUser("Jan Kowalski", "jan@example.com");

        User found = repository.findByEmail("jan@example.com");

        assertThat(found).isNotNull();
        assertThat(found.name()).isEqualTo("Jan Kowalski");
        assertThat(found.email()).isEqualTo("jan@example.com");
    }

    @Test
    @Description("Liczba użytkowników po wstawieniu dwóch rekordów wynosi 2")
    void shouldCountUsers() throws SQLException {
        repository.insertUser("Anna Nowak", "anna@example.com");
        repository.insertUser("Piotr Wiśniewski", "piotr@example.com");

        int count = repository.countUsers();

        assertThat(count).isEqualTo(2);
    }

    @Test
    @Description("Szukanie nieistniejącego użytkownika zwraca null")
    void shouldReturnNullWhenUserNotFound() throws SQLException {
        User found = repository.findByEmail("notexist@example.com");

        assertThat(found).isNull();
    }
}
