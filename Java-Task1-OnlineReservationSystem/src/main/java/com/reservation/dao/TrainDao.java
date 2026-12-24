package com.reservation.dao;

import com.reservation.config.Database;
import com.reservation.model.Train;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data access object for train lookups.
 */
public class TrainDao {
    private final Database database;

    public TrainDao(Database database) {
        this.database = database;
    }

    public Optional<Train> findByNumber(String trainNumber) throws SQLException {
        String sql = "SELECT train_number, train_name FROM trains WHERE train_number = ?";
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trainNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Train(
                        rs.getString("train_number"),
                        rs.getString("train_name")
                ));
            }
        }
    }

    public List<Train> findAll() throws SQLException {
        String sql = "SELECT train_number, train_name FROM trains ORDER BY train_number";
        List<Train> trains = new ArrayList<>();
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                trains.add(new Train(
                        rs.getString("train_number"),
                        rs.getString("train_name")
                ));
            }
        }
        return trains;
    }
}
