package com.reservation.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DatabaseInitializerTest {

    @TempDir
    Path tempDir;

    @Test
    void initializeCreatesTablesSeedsDataAndIsIdempotent() throws SQLException {
        String dbUrl = "jdbc:sqlite:" + tempDir.resolve("test.db");
        Database database = new Database(dbUrl);
        DatabaseInitializer initializer = new DatabaseInitializer(database);

        initializer.initialize();
        initializer.initialize();

        try (Connection conn = database.getConnection()) {
            assertEquals(10, countRows(conn, "trains"));
            assertEquals(1, countRows(conn, "users"));
            assertEquals(0, countRows(conn, "bookings"));

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT password_hash, salt FROM users WHERE username = ?")) {
                ps.setString(1, "admin");
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertNotEquals("admin123", rs.getString("password_hash"));
                    assertTrue(rs.getString("salt").length() > 0);
                }
            }
        }
    }

    @Test
    void foreignKeysAreEnabledOnEveryConnection() throws SQLException {
        String dbUrl = "jdbc:sqlite:" + tempDir.resolve("fk-test.db");
        Database database = new Database(dbUrl);

        try (Connection conn = database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA foreign_keys")) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
    }

    private int countRows(Connection conn, String tableName) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            assertTrue(rs.next());
            return rs.getInt(1);
        }
    }
}
