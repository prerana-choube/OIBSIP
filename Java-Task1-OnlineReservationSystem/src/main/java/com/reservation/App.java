package com.reservation;

import com.reservation.config.Database;
import com.reservation.config.DatabaseInitializer;
import com.reservation.dao.BookingDao;
import com.reservation.dao.TrainDao;
import com.reservation.dao.UserDao;
import com.reservation.service.AuthService;
import com.reservation.service.BookingService;
import com.reservation.service.PnrGenerator;
import com.reservation.service.Validator;
import com.reservation.ui.LoginFrame;
import com.reservation.ui.Theme;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Application entry point. Wires up the three layers and opens the login screen.
 */
public class App {
    public static void main(String[] args) {
        Theme.apply();

        Database database = new Database();
        try {
            new DatabaseInitializer(database).initialize();
        } catch (SQLException e) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null,
                    "Could not initialize the local database. Please restart the application.",
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
            ));
            return;
        }

        UserDao userDao = new UserDao(database);
        TrainDao trainDao = new TrainDao(database);
        BookingDao bookingDao = new BookingDao(database);

        AuthService authService = new AuthService(userDao);
        BookingService bookingService = new BookingService(
                bookingDao,
                trainDao,
                new Validator(),
                new PnrGenerator()
        );

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(authService, bookingService);
            loginFrame.setVisible(true);
        });
    }
}
