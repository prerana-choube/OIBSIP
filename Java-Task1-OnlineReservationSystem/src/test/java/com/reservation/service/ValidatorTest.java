package com.reservation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ValidatorTest {
    private final Validator validator = new Validator();
    private final LocalDate today = LocalDate.of(2026, 12, 25);

    @Test
    void validBookingProducesNoErrors() {
        Map<String, String> errors = validator.validateBooking(
                "A. Sharma", "12951", "AC 2 Tier", "2026-12-25",
                "Mumbai Central", "New Delhi", today
        );
        assertTrue(errors.isEmpty());
    }

    @Test
    void emptyFieldsAreRejected() {
        Map<String, String> errors = validator.validateBooking("", "  ", "", "", "", "", today);
        assertEquals(6, errors.size());
    }

    @Test
    void invalidPassengerNameIsRejected() {
        assertTrue(validator.validateBooking("A", "12951", "Sleeper", "2026-12-26", "Pune", "Jaipur", today)
                .containsKey("passengerName"));
        assertTrue(validator.validateBooking("Ravi123", "12951", "Sleeper", "2026-12-26", "Pune", "Jaipur", today)
                .containsKey("passengerName"));
    }

    @Test
    void invalidTrainNumberFormatIsRejected() {
        assertTrue(validator.validateBooking("Ravi Kumar", "1234", "Sleeper", "2026-12-26", "Pune", "Jaipur", today)
                .containsKey("trainNumber"));
        assertTrue(validator.validateBooking("Ravi Kumar", "12A45", "Sleeper", "2026-12-26", "Pune", "Jaipur", today)
                .containsKey("trainNumber"));
    }

    @Test
    void invalidOrPastJourneyDateIsRejected() {
        assertTrue(validator.validateBooking("Ravi Kumar", "12951", "Sleeper", "2026-02-30", "Pune", "Jaipur", today)
                .containsKey("journeyDate"));
        assertTrue(validator.validateBooking("Ravi Kumar", "12951", "Sleeper", "2026-12-24", "Pune", "Jaipur", today)
                .containsKey("journeyDate"));
        assertTrue(validator.validateBooking("Ravi Kumar", "12951", "Sleeper", "26-12-2026", "Pune", "Jaipur", today)
                .containsKey("journeyDate"));
    }

    @Test
    void invalidClassAndSameStationsAreRejected() {
        Map<String, String> errors = validator.validateBooking(
                "Ravi Kumar", "12951", "First Class Luxury", "2026-12-26", "Jaipur", "Jaipur", today
        );
        assertTrue(errors.containsKey("classType"));
        assertTrue(errors.containsKey("destination"));
    }

    @Test
    void validatePnrRequiresExactlyTenDigits() {
        assertTrue(validator.validatePnr("1234567890").isEmpty());
        assertTrue(validator.validatePnr("12345").isPresent());
        assertTrue(validator.validatePnr("123456789a").isPresent());
        assertTrue(validator.validatePnr("  ").isPresent());
    }
}
