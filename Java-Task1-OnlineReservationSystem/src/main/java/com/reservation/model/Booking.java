package com.reservation.model;

/**
 * Immutable representation of a ticket booking.
 * {@code trainName} is populated via a JOIN with the trains table.
 */
public record Booking(
        String pnr,
        String passengerName,
        String trainNumber,
        String trainName,
        String classType,
        String journeyDate,
        String source,
        String destination,
        int bookedBy,
        String createdAt
) {
}
