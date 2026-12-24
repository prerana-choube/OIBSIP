package com.reservation.model;

/**
 * Immutable representation of a train record from the trains table.
 */
public record Train(String trainNumber, String trainName) {
}
