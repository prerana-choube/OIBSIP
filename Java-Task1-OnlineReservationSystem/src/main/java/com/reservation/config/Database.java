package com.reservation.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Provides SQLite database connections with foreign key enforcement enabled.
 */
public class Database {
    public static final String DEFAULT_URL = "jdbc:sqlite:reservation.db";

    private final String url;

    public Database() {
        this(DEFAULT_URL);
    }

    public Database(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    /**
     * Opens a new connection and enables SQLite foreign key constraints.
     */
    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(url);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
            stmt.execute("PRAGMA busy_timeout = 5000");
        }
        return connection;
    }
}
