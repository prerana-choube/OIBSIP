package com.reservation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.reservation.config.Database;
import com.reservation.config.DatabaseInitializer;
import com.reservation.dao.BookingDao;
import com.reservation.dao.TrainDao;
import com.reservation.dao.UserDao;
import com.reservation.model.Booking;
import com.reservation.service.BookingService.BookingResult;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BookingServiceTest {

    @TempDir
    Path tempDir;

    private BookingService bookingService;
    private BookingDao bookingDao;
    private TrainDao trainDao;
    private int adminUserId;
    private String tomorrow;

    @BeforeEach
    void setUp() throws SQLException {
        Database database = new Database("jdbc:sqlite:" + tempDir.resolve("booking.db"));
        new DatabaseInitializer(database).initialize();

        bookingDao = new BookingDao(database);
        trainDao = new TrainDao(database);
        adminUserId = new AuthService(new UserDao(database)).login("admin", "admin123").orElseThrow();
        bookingService = new BookingService(bookingDao, trainDao, new Validator(), new PnrGenerator());
        tomorrow = LocalDate.now().plusDays(1).toString();
    }

    @Test
    void bookFetchAndCancelLifecycleWorks() throws SQLException {
        BookingResult result = bookingService.book(
                "Priya Nair", "12951", "AC 3 Tier", tomorrow,
                "Mumbai Central", "New Delhi", adminUserId
        );

        assertTrue(result.isSuccess());
        Booking created = result.booking();
        assertTrue(created.pnr().matches("^\\d{10}$"));
        assertEquals("Mumbai Rajdhani Express", created.trainName());

        Optional<Booking> fetched = bookingService.findByPnr(created.pnr());
        assertTrue(fetched.isPresent());
        assertEquals("Priya Nair", fetched.get().passengerName());

        assertTrue(bookingService.cancelBooking(created.pnr()));
        assertTrue(bookingService.findByPnr(created.pnr()).isEmpty());
        assertFalse(bookingService.cancelBooking(created.pnr()));
    }

    @Test
    void unknownTrainIsRejectedWithoutSaving() throws SQLException {
        BookingResult result = bookingService.book(
                "Priya Nair", "99999", "Sleeper", tomorrow,
                "Pune", "Jaipur", adminUserId
        );
        assertFalse(result.isSuccess());
        assertEquals("Train not found", result.errors().get("trainNumber"));
    }

    @Test
    void retriesWhenPnrCollides() throws SQLException {
        Deque<String> fixedPnrs = new ArrayDeque<>();
        fixedPnrs.add("1111111111");
        fixedPnrs.add("1111111111");
        fixedPnrs.add("2222222222");

        PnrGenerator scriptedGenerator = new PnrGenerator() {
            @Override
            public String generate() {
                return fixedPnrs.removeFirst();
            }
        };

        BookingService service = new BookingService(bookingDao, trainDao, new Validator(), scriptedGenerator);
        BookingResult first = service.book("A. Rao", "12301", "Sleeper", tomorrow, "Howrah", "New Delhi", adminUserId);
        BookingResult second = service.book("B. Sen", "12301", "Sleeper", tomorrow, "Howrah", "New Delhi", adminUserId);

        assertTrue(first.isSuccess());
        assertTrue(second.isSuccess());
        assertEquals("1111111111", first.booking().pnr());
        assertEquals("2222222222", second.booking().pnr());
    }
}
