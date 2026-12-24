package com.reservation.dao;

import com.reservation.config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Data access object for user authentication lookups.
 */
public class UserDao {
    private final Database database;

    public UserDao(Database database) {
        this.database = database;
    }

    public record UserRecord(int id, String username, String passwordHash, String salt) {
    }

    public Optional<UserRecord> findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, salt FROM users WHERE username = ?";
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new UserRecord(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("salt")
                ));
            }
        }
    }
}
