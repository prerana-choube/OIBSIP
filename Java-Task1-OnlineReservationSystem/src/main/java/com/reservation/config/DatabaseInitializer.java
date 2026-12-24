package com.reservation.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Creates database tables from schema.sql and seeds sample trains and a demo user.
 * Safe to run repeatedly on every application startup.
 */
public class DatabaseInitializer {
    private static final String SCHEMA_RESOURCE = "/schema.sql";
    private static final String PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int PBKDF2_ITERATIONS = 65536;
    private static final int PBKDF2_KEY_LENGTH = 256;
    private static final int SALT_BYTES = 16;

    private static final Map<String, String> SAMPLE_TRAINS = createSampleTrains();

    private final Database database;

    public DatabaseInitializer(Database database) {
        this.database = database;
    }

    /**
     * Initializes tables and seeds default data if missing.
     */
    public void initialize() throws SQLException {
        String schemaSql = loadSchemaSql();
        try (Connection conn = database.getConnection()) {
            runSchema(conn, schemaSql);
            seedTrains(conn);
            seedDemoUser(conn, "admin", "admin123");
        }
    }

    private String loadSchemaSql() {
        InputStream stream = DatabaseInitializer.class.getResourceAsStream(SCHEMA_RESOURCE);
        if (stream == null) {
            throw new IllegalStateException("Could not find " + SCHEMA_RESOURCE + " on classpath");
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + SCHEMA_RESOURCE, e);
        }
        return sb.toString();
    }

    private void runSchema(Connection conn, String schemaSql) throws SQLException {
        String[] statements = schemaSql.split(";");
        try (Statement stmt = conn.createStatement()) {
            for (String raw : statements) {
                String sql = raw.trim();
                if (!sql.isEmpty()) {
                    stmt.execute(sql);
                }
            }
        }
    }

    private void seedTrains(Connection conn) throws SQLException {
        String sql = "INSERT OR IGNORE INTO trains (train_number, train_name) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Map.Entry<String, String> entry : SAMPLE_TRAINS.entrySet()) {
                ps.setString(1, entry.getKey());
                ps.setString(2, entry.getValue());
                ps.executeUpdate();
            }
        }
    }

    private void seedDemoUser(Connection conn, String username, String plainPassword) throws SQLException {
        String existsSql = "SELECT 1 FROM users WHERE username = ?";
        try (PreparedStatement check = conn.prepareStatement(existsSql)) {
            check.setString(1, username);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }

        byte[] saltBytes = generateSalt();
        String salt = Base64.getEncoder().encodeToString(saltBytes);
        String passwordHash = hashPassword(plainPassword, saltBytes);

        String insertSql = "INSERT INTO users (username, password_hash, salt) VALUES (?, ?, ?)";
        try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
            insert.setString(1, username);
            insert.setString(2, passwordHash);
            insert.setString(3, salt);
            insert.executeUpdate();
        }
    }

    /**
     * Generates a cryptographically strong random salt.
     */
    public static byte[] generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    /**
     * Hashes a plain-text password using PBKDF2WithHmacSHA256.
     */
    public static String hashPassword(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Password hashing failed", e);
        }
    }

    private static Map<String, String> createSampleTrains() {
        Map<String, String> trains = new LinkedHashMap<>();
        trains.put("12951", "Mumbai Rajdhani Express");
        trains.put("12301", "Howrah Rajdhani Express");
        trains.put("12002", "Bhopal Shatabdi Express");
        trains.put("12009", "Mumbai Shatabdi Express");
        trains.put("22436", "Vande Bharat Express");
        trains.put("12627", "Karnataka Express");
        trains.put("12841", "Coromandel Express");
        trains.put("12903", "Golden Temple Mail");
        trains.put("12621", "Tamil Nadu Express");
        trains.put("12423", "Dibrugarh Rajdhani Express");
        return trains;
    }
}
