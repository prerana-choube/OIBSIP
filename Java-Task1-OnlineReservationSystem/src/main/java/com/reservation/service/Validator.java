package com.reservation.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Validates all reservation form inputs and PNR queries against PRD rules.
 */
public class Validator {
    public static final List<String> CLASSES = List.of(
            "Sleeper",
            "AC 3 Tier",
            "AC 2 Tier",
            "AC First",
            "Second Sitting"
    );

    public static final List<String> STATIONS = List.of(
            "Ahmedabad",
            "Amritsar",
            "Bengaluru",
            "Bhopal",
            "Chennai Central",
            "Guwahati",
            "Howrah",
            "Hyderabad",
            "Jaipur",
            "Kolkata",
            "Lucknow",
            "Mumbai Central",
            "New Delhi",
            "Pune"
    );

    private static final Pattern PASSENGER_NAME_PATTERN = Pattern.compile("^[A-Za-z. ]{2,50}$");
    private static final Pattern TRAIN_NUMBER_PATTERN = Pattern.compile("^\\d{5}$");
    private static final Pattern PNR_PATTERN = Pattern.compile("^\\d{10}$");
    private static final DateTimeFormatter STRICT_DATE =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    public Map<String, String> validateBooking(
            String passengerName,
            String trainNumber,
            String classType,
            String journeyDate,
            String source,
            String destination
    ) {
        return validateBooking(passengerName, trainNumber, classType, journeyDate, source, destination, LocalDate.now());
    }

    public Map<String, String> validateBooking(
            String passengerName,
            String trainNumber,
            String classType,
            String journeyDate,
            String source,
            String destination,
            LocalDate today
    ) {
        Map<String, String> errors = new LinkedHashMap<>();

        String name = trim(passengerName);
        if (name.isEmpty()) {
            errors.put("passengerName", "Passenger name is required.");
        } else if (!PASSENGER_NAME_PATTERN.matcher(name).matches()) {
            errors.put("passengerName", "Use letters, spaces, and periods only (2–50 characters).");
        }

        String trainNo = trim(trainNumber);
        if (trainNo.isEmpty()) {
            errors.put("trainNumber", "Train number is required.");
        } else if (!TRAIN_NUMBER_PATTERN.matcher(trainNo).matches()) {
            errors.put("trainNumber", "Train number must be exactly 5 digits.");
        }

        String travelClass = trim(classType);
        if (travelClass.isEmpty()) {
            errors.put("classType", "Travel class is required.");
        } else if (!CLASSES.contains(travelClass)) {
            errors.put("classType", "Select a valid travel class.");
        }

        String dateText = trim(journeyDate);
        if (dateText.isEmpty()) {
            errors.put("journeyDate", "Journey date is required.");
        } else {
            try {
                LocalDate date = LocalDate.parse(dateText, STRICT_DATE);
                if (date.isBefore(today)) {
                    errors.put("journeyDate", "Journey date must be today or later.");
                }
            } catch (DateTimeParseException e) {
                errors.put("journeyDate", "Use a real calendar date in yyyy-MM-dd format.");
            }
        }

        String src = trim(source);
        if (src.isEmpty()) {
            errors.put("source", "Source station is required.");
        } else if (!STATIONS.contains(src)) {
            errors.put("source", "Select a source station from the list.");
        }

        String dst = trim(destination);
        if (dst.isEmpty()) {
            errors.put("destination", "Destination station is required.");
        } else if (!STATIONS.contains(dst)) {
            errors.put("destination", "Select a destination station from the list.");
        } else if (!src.isEmpty() && src.equals(dst)) {
            errors.put("destination", "Source and destination must be different.");
        }

        return errors;
    }

    public Optional<String> validatePnr(String pnr) {
        String trimmed = trim(pnr);
        if (trimmed.isEmpty()) {
            return Optional.of("PNR is required.");
        }
        if (!PNR_PATTERN.matcher(trimmed).matches()) {
            return Optional.of("PNR must be exactly 10 digits.");
        }
        return Optional.empty();
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
