package com.reservation.service;

import com.reservation.dao.BookingDao;
import com.reservation.dao.TrainDao;
import com.reservation.model.Booking;
import com.reservation.model.Train;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Handles train lookups, validated booking creation with PNR retry,
 * PNR fetching, and cancellation.
 */
public class BookingService {
    private static final int MAX_PNR_ATTEMPTS = 10;

    private final BookingDao bookingDao;
    private final TrainDao trainDao;
    private final Validator validator;
    private final PnrGenerator pnrGenerator;

    public BookingService(
            BookingDao bookingDao,
            TrainDao trainDao,
            Validator validator,
            PnrGenerator pnrGenerator
    ) {
        this.bookingDao = bookingDao;
        this.trainDao = trainDao;
        this.validator = validator;
        this.pnrGenerator = pnrGenerator;
    }

    public record BookingResult(Booking booking, Map<String, String> errors) {
        public boolean isSuccess() {
            return booking != null && errors.isEmpty();
        }

        public static BookingResult success(Booking booking) {
            return new BookingResult(booking, Map.of());
        }

        public static BookingResult failure(Map<String, String> errors) {
            return new BookingResult(null, Map.copyOf(errors));
        }
    }

    public Optional<Train> findTrain(String trainNumber) throws SQLException {
        String trimmed = Validator.trim(trainNumber);
        if (trimmed.length() != 5) {
            return Optional.empty();
        }
        return trainDao.findByNumber(trimmed);
    }

    public List<Train> findAllTrains() throws SQLException {
        return trainDao.findAll();
    }

    public BookingResult book(
            String passengerName,
            String trainNumber,
            String classType,
            String journeyDate,
            String source,
            String destination,
            int bookedBy
    ) throws SQLException {
        String name = Validator.trim(passengerName);
        String trainNo = Validator.trim(trainNumber);
        String travelClass = Validator.trim(classType);
        String date = Validator.trim(journeyDate);
        String src = Validator.trim(source);
        String dst = Validator.trim(destination);

        Map<String, String> errors = new LinkedHashMap<>(
                validator.validateBooking(name, trainNo, travelClass, date, src, dst)
        );

        Optional<Train> trainOpt = Optional.empty();
        if (!errors.containsKey("trainNumber")) {
            trainOpt = trainDao.findByNumber(trainNo);
            if (trainOpt.isEmpty()) {
                errors.put("trainNumber", "Train not found");
            }
        }

        if (!errors.isEmpty()) {
            return BookingResult.failure(errors);
        }

        Train train = trainOpt.get();
        for (int attempt = 0; attempt < MAX_PNR_ATTEMPTS; attempt++) {
            String pnr = pnrGenerator.generate();
            if (bookingDao.existsByPnr(pnr)) {
                continue;
            }
            Booking candidate = new Booking(
                    pnr, name, train.trainNumber(), train.trainName(),
                    travelClass, date, src, dst, bookedBy, null
            );
            try {
                bookingDao.insert(candidate);
                Booking saved = bookingDao.findByPnr(pnr).orElse(candidate);
                return BookingResult.success(saved);
            } catch (SQLException e) {
                if (isUniqueConstraintViolation(e)) {
                    continue;
                }
                throw e;
            }
        }
        throw new SQLException("Could not generate a unique PNR after " + MAX_PNR_ATTEMPTS + " attempts.");
    }

    public Optional<String> validatePnr(String pnr) {
        return validator.validatePnr(pnr);
    }

    public Optional<Booking> findByPnr(String pnr) throws SQLException {
        String cleanPnr = Validator.trim(pnr);
        if (validator.validatePnr(cleanPnr).isPresent()) {
            return Optional.empty();
        }
        return bookingDao.findByPnr(cleanPnr);
    }

    public boolean cancelBooking(String pnr) throws SQLException {
        String cleanPnr = Validator.trim(pnr);
        if (validator.validatePnr(cleanPnr).isPresent()) {
            return false;
        }
        return bookingDao.deleteByPnr(cleanPnr);
    }

    private boolean isUniqueConstraintViolation(SQLException e) {
        String msg = e.getMessage();
        return msg != null && msg.toUpperCase().contains("UNIQUE");
    }
}
