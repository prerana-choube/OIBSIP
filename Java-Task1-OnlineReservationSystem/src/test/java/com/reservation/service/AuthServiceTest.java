package com.reservation.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.reservation.config.Database;
import com.reservation.config.DatabaseInitializer;
import com.reservation.dao.UserDao;
import java.nio.file.Path;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AuthServiceTest {

    @TempDir
    Path tempDir;

    private AuthService authService;

    @BeforeEach
    void setUp() throws SQLException {
        Database database = new Database("jdbc:sqlite:" + tempDir.resolve("auth.db"));
        new DatabaseInitializer(database).initialize();
        authService = new AuthService(new UserDao(database));
    }

    @Test
    void validCredentialsSucceed() throws SQLException {
        assertTrue(authService.login("admin", "admin123").isPresent());
    }

    @Test
    void invalidCredentialsFail() throws SQLException {
        assertTrue(authService.login("admin", "wrong").isEmpty());
        assertTrue(authService.login("nobody", "admin123").isEmpty());
        assertTrue(authService.login("", "").isEmpty());
    }
}
