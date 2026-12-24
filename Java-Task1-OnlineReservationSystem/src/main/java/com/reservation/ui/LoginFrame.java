package com.reservation.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.reservation.service.AuthService;
import com.reservation.service.BookingService;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

/**
 * Centered login card that authenticates against AuthService using SwingWorker.
 */
public class LoginFrame extends JFrame {
    private final AuthService authService;
    private final BookingService bookingService;

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton loginButton = new JButton("Sign In");

    public LoginFrame(AuthService authService, BookingService bookingService) {
        this.authService = authService;
        this.bookingService = bookingService;

        setTitle("Online Reservation System — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 480));
        setSize(560, 520);
        setLocationRelativeTo(null);

        buildUi();
        getRootPane().setDefaultButton(loginButton);
    }

    private void buildUi() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.BACKGROUND);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(32, 36, 32, 36)
        ));
        card.setPreferredSize(new Dimension(380, 380));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 16");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("RailReserve", SwingConstants.CENTER);
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.NAVY);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(title, gbc);

        JLabel subtitle = new JLabel("Sign in to book or cancel tickets", SwingConstants.CENTER);
        subtitle.setFont(Theme.FONT_BASE);
        subtitle.setForeground(Theme.TEXT_MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 24, 0);
        card.add(subtitle, gbc);

        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(Theme.FONT_BOLD);
        userLabel.setForeground(Theme.TEXT_PRIMARY);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(userLabel, gbc);

        usernameField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter username");
        usernameField.setPreferredSize(new Dimension(0, 40));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(usernameField, gbc);

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(Theme.FONT_BOLD);
        passLabel.setForeground(Theme.TEXT_PRIMARY);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(passLabel, gbc);

        passwordField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter password");
        passwordField.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        passwordField.setPreferredSize(new Dimension(0, 40));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(passwordField, gbc);

        errorLabel.setFont(Theme.FONT_SMALL);
        errorLabel.setForeground(Theme.ERROR);
        errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(errorLabel, gbc);

        loginButton.setFont(Theme.FONT_BOLD);
        loginButton.setBackground(Theme.ACCENT);
        loginButton.setForeground(Theme.ACCENT_TEXT);
        loginButton.setFocusPainted(false);
        loginButton.setPreferredSize(new Dimension(0, 42));
        loginButton.addActionListener(e -> attemptLogin());
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(loginButton, gbc);

        root.add(card);
        setContentPane(root);
    }

    private void attemptLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        errorLabel.setText(" ");
        loginButton.setEnabled(false);
        loginButton.setText("Signing in...");

        new SwingWorker<Optional<Integer>, Void>() {
            @Override
            protected Optional<Integer> doInBackground() throws Exception {
                return authService.login(username, password);
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                loginButton.setText("Sign In");
                try {
                    Optional<Integer> userIdOpt = get();
                    if (userIdOpt.isPresent()) {
                        MainFrame mainFrame = new MainFrame(
                                authService,
                                bookingService,
                                userIdOpt.get(),
                                username.trim()
                        );
                        mainFrame.setVisible(true);
                        dispose();
                    } else {
                        errorLabel.setText("Access denied");
                        passwordField.setText("");
                        passwordField.requestFocusInWindow();
                    }
                } catch (InterruptedException | ExecutionException ex) {
                    JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Unable to verify your login right now. Please try again.",
                            "Login Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }
}
