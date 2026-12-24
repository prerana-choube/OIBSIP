package com.reservation.service;

import com.reservation.config.DatabaseInitializer;
import com.reservation.dao.UserDao;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Optional;

/**
 * Authenticates users against salted PBKDF2 password hashes stored in SQLite.
 */
public class AuthService {
    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * Verifies username and password. Returns the user id if valid, or empty otherwise.
     */
    public Optional<Integer> login(String username, String password) throws SQLException {
        String cleanUser = Validator.trim(username);
        if (cleanUser.isEmpty() || password == null || password.isEmpty()) {
            return Optional.empty();
        }

        Optional<UserDao.UserRecord> recordOpt = userDao.findByUsername(cleanUser);
        if (recordOpt.isEmpty()) {
            return Optional.empty();
        }

        UserDao.UserRecord user = recordOpt.get();
        byte[] salt = Base64.getDecoder().decode(user.salt());
        String expectedHash = user.passwordHash();
        String actualHash = DatabaseInitializer.hashPassword(password, salt);

        boolean matches = MessageDigest.isEqual(
                expectedHash.getBytes(StandardCharsets.UTF_8),
                actualHash.getBytes(StandardCharsets.UTF_8)
        );
        return matches ? Optional.of(user.id()) : Optional.empty();
    }
}
