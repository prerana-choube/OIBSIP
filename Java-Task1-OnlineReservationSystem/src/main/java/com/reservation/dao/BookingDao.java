package com.reservation.dao;

import com.reservation.config.Database;
import com.reservation.model.Booking;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Data access object for ticket bookings.
 */
public class BookingDao {
    private final Database database;

    public BookingDao(Database database) {
        this.database = database;
    }

    public boolean existsByPnr(String pnr) throws SQLException {
        String sql = "SELECT 1 FROM bookings WHERE pnr = ?";
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void insert(Booking booking) throws SQLException {
        String sql = """
                INSERT INTO bookings (
                    pnr, passenger_name, train_number, class_type,
                    journey_date, source, destination, booked_by
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, booking.pnr());
            ps.setString(2, booking.passengerName());
            ps.setString(3, booking.trainNumber());
            ps.setString(4, booking.classType());
            ps.setString(5, booking.journeyDate());
            ps.setString(6, booking.source());
            ps.setString(7, booking.destination());
            ps.setInt(8, booking.bookedBy());
            ps.executeUpdate();
        }
    }

    public Optional<Booking> findByPnr(String pnr) throws SQLException {
        String sql = """
                SELECT b.pnr, b.passenger_name, b.train_number, t.train_name,
                       b.class_type, b.journey_date, b.source, b.destination,
                       b.booked_by, b.created_at
                FROM bookings b
                JOIN trains t ON b.train_number = t.train_number
                WHERE b.pnr = ?
                """;
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Booking(
                        rs.getString("pnr"),
                        rs.getString("passenger_name"),
                        rs.getString("train_number"),
                        rs.getString("train_name"),
                        rs.getString("class_type"),
                        rs.getString("journey_date"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getInt("booked_by"),
                        rs.getString("created_at")
                ));
            }
        }
    }

    public boolean deleteByPnr(String pnr) throws SQLException {
        String sql = "DELETE FROM bookings WHERE pnr = ?";
        try (Connection conn = database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            return ps.executeUpdate() > 0;
        }
    }
}
