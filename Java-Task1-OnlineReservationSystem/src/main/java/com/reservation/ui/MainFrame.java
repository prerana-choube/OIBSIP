package com.reservation.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.reservation.service.AuthService;
import com.reservation.service.BookingService;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Main application window with a navy left sidebar and CardLayout content area.
 */
public class MainFrame extends JFrame {
    private static final String CARD_BOOK = "BOOK";
    private static final String CARD_CANCEL = "CANCEL";

    private final AuthService authService;
    private final BookingService bookingService;
    private final int currentUserId;
    private final String currentUsername;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);

    private JButton bookNavButton;
    private JButton cancelNavButton;

    public MainFrame(
            AuthService authService,
            BookingService bookingService,
            int currentUserId,
            String currentUsername
    ) {
        this.authService = authService;
        this.bookingService = bookingService;
        this.currentUserId = currentUserId;
        this.currentUsername = currentUsername;

        setTitle("RailReserve — Online Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(920, 620));
        setSize(1020, 680);
        setLocationRelativeTo(null);

        buildUi();
        showCard(CARD_BOOK);
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);

        root.add(buildSidebar(), BorderLayout.WEST);

        contentArea.setBackground(Theme.BACKGROUND);
        contentArea.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        contentArea.add(new BookingPanel(bookingService, currentUserId), CARD_BOOK);
        contentArea.add(new CancelPanel(bookingService), CARD_CANCEL);

        root.add(contentArea, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.NAVY);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 20, 16));

        JLabel brand = new JLabel("RailReserve");
        brand.setFont(Theme.FONT_BRAND);
        brand.setForeground(Theme.SIDEBAR_TEXT);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);

        JLabel userLabel = new JLabel("Signed in as " + currentUsername);
        userLabel.setFont(Theme.FONT_SMALL);
        userLabel.setForeground(Theme.SIDEBAR_MUTED);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        userLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 28, 0));
        sidebar.add(userLabel);

        bookNavButton = createNavButton("Book Ticket");
        bookNavButton.addActionListener(e -> showCard(CARD_BOOK));
        sidebar.add(bookNavButton);
        sidebar.add(Box.createVerticalStrut(8));

        cancelNavButton = createNavButton("Cancel Ticket");
        cancelNavButton.addActionListener(e -> showCard(CARD_CANCEL));
        sidebar.add(cancelNavButton);

        sidebar.add(Box.createVerticalGlue());

        JButton logoutButton = createNavButton("Logout");
        logoutButton.addActionListener(e -> logout());
        sidebar.add(logoutButton);

        return sidebar;
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setFont(Theme.FONT_BOLD);
        button.setForeground(Theme.SIDEBAR_TEXT);
        button.setBackground(Theme.NAVY);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        return button;
    }

    private void showCard(String cardName) {
        cardLayout.show(contentArea, cardName);
        boolean bookActive = CARD_BOOK.equals(cardName);
        bookNavButton.setBackground(bookActive ? Theme.NAVY_ACTIVE : Theme.NAVY);
        cancelNavButton.setBackground(!bookActive ? Theme.NAVY_ACTIVE : Theme.NAVY);
    }

    private void logout() {
        LoginFrame loginFrame = new LoginFrame(authService, bookingService);
        loginFrame.setVisible(true);
        dispose();
    }
}
