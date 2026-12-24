package com.reservation.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.reservation.model.Booking;
import com.reservation.service.BookingService;
import com.reservation.service.Validator;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/**
 * Ticket cancellation screen: fetch booking by 10-digit PNR, inspect read-only
 * details,
 * and cancel after confirmation.
 */
public class CancelPanel extends JPanel {
    private final BookingService bookingService;
    private Booking loadedBooking;

    private final JTextField pnrField = new JTextField();
    private final JButton fetchButton = new JButton("Fetch Booking");
    private final JLabel statusLabel = new JLabel(" ");

    private final JLabel pnrValue = createValueLabel();
    private final JLabel passengerValue = createValueLabel();
    private final JLabel trainValue = createValueLabel();
    private final JLabel classValue = createValueLabel();
    private final JLabel dateValue = createValueLabel();
    private final JLabel routeValue = createValueLabel();

    private final JButton cancelButton = new JButton("Cancel Booking");

    public CancelPanel(BookingService bookingService) {
        this.bookingService = bookingService;

        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.BACKGROUND);

        buildHeader();
        buildBody();
    }

    private void buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);

        JLabel title = new JLabel("Cancel Ticket");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.TEXT_PRIMARY);
        header.add(title, BorderLayout.NORTH);

        JLabel subtitle = new JLabel("Enter a 10-digit PNR to look up and cancel an existing booking.");
        subtitle.setFont(Theme.FONT_BASE);
        subtitle.setForeground(Theme.TEXT_MUTED);
        header.add(subtitle, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
    }

    private void buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);

        body.add(buildSearchCard(), BorderLayout.NORTH);

        JPanel detailsWrapper = new JPanel(new BorderLayout());
        detailsWrapper.setOpaque(false);
        detailsWrapper.add(buildDetailsCard(), BorderLayout.NORTH);
        body.add(detailsWrapper, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);
    }

    private JPanel buildSearchCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(20, 28, 16, 28)));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 16");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;

        JLabel label = new JLabel("PNR Number");
        label.setFont(Theme.FONT_BOLD);
        label.setForeground(Theme.TEXT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(label, gbc);

        pnrField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter 10-digit PNR");
        pnrField.setPreferredSize(new Dimension(280, 40));
        pnrField.addActionListener(e -> fetchBooking());
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 6, 12);
        card.add(pnrField, gbc);

        fetchButton.setFont(Theme.FONT_BOLD);
        fetchButton.setBackground(Theme.ACCENT);
        fetchButton.setForeground(Theme.ACCENT_TEXT);
        fetchButton.setFocusPainted(false);
        fetchButton.setPreferredSize(new Dimension(150, 40));
        fetchButton.addActionListener(e -> fetchBooking());
        gbc.gridx = 1;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(fetchButton, gbc);

        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.ERROR);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(statusLabel, gbc);

        return card;
    }

    private JPanel buildDetailsCard() {
        JPanel card = new JPanel(new BorderLayout(0, 18));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 16");

        JLabel title = new JLabel("Booking Details");
        title.setFont(Theme.FONT_SUBHEADING);
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        addDetailRow(grid, 0, "PNR", pnrValue);
        addDetailRow(grid, 1, "Passenger Name", passengerValue);
        addDetailRow(grid, 2, "Train", trainValue);
        addDetailRow(grid, 3, "Class", classValue);
        addDetailRow(grid, 4, "Journey Date", dateValue);
        addDetailRow(grid, 5, "Route", routeValue);
        card.add(grid, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);

        cancelButton.setFont(Theme.FONT_BOLD);
        cancelButton.setBackground(Theme.DANGER);
        cancelButton.setForeground(Theme.ACCENT_TEXT);
        cancelButton.setFocusPainted(false);
        cancelButton.setPreferredSize(new Dimension(160, 40));
        cancelButton.setEnabled(false);
        cancelButton.addActionListener(e -> confirmAndCancel());

        actions.add(cancelButton);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private void addDetailRow(JPanel panel, int row, String labelText, JLabel valueLabel) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel key = new JLabel(labelText);
        key.setFont(Theme.FONT_BOLD);
        key.setForeground(Theme.TEXT_MUTED);
        key.setPreferredSize(new Dimension(150, 26));
        gbc.gridx = 0;
        gbc.insets = new Insets(6, 0, 6, 16);
        panel.add(key, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        panel.add(valueLabel, gbc);
    }

    private void fetchBooking() {
        String pnr = Validator.trim(pnrField.getText());
        clearDetails();

        Optional<String> validationError = bookingService.validatePnr(pnr);
        if (validationError.isPresent()) {
            setStatus(validationError.get(), false);
            return;
        }

        setStatus("Searching...", true);
        fetchButton.setEnabled(false);

        new SwingWorker<Optional<Booking>, Void>() {
            @Override
            protected Optional<Booking> doInBackground() throws Exception {
                return bookingService.findByPnr(pnr);
            }

            @Override
            protected void done() {
                fetchButton.setEnabled(true);
                try {
                    Optional<Booking> bookingOpt = get();
                    if (bookingOpt.isPresent()) {
                        showBooking(bookingOpt.get());
                        setStatus("Booking loaded. Review details before cancelling.", true);
                    } else {
                        setStatus("No booking found", false);
                    }
                } catch (InterruptedException | ExecutionException ex) {
                    setStatus(" ", false);
                    JOptionPane.showMessageDialog(
                            CancelPanel.this,
                            "Unable to fetch the booking right now. Please try again.",
                            "Lookup Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void confirmAndCancel() {
        if (loadedBooking == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel booking PNR " + loadedBooking.pnr() + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String pnrToCancel = loadedBooking.pnr();
        setStatus("Cancelling...", true);
        cancelButton.setEnabled(false);
        fetchButton.setEnabled(false);

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return bookingService.cancelBooking(pnrToCancel);
            }

            @Override
            protected void done() {
                fetchButton.setEnabled(true);
                try {
                    boolean deleted = get();
                    if (deleted) {
                        clearDetails();
                        pnrField.setText("");
                        setStatus("Booking cancelled successfully.", true);
                        JOptionPane.showMessageDialog(
                                CancelPanel.this,
                                "Booking PNR " + pnrToCancel + " has been cancelled.",
                                "Cancellation Complete",
                                JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        clearDetails();
                        setStatus("No booking found", false);
                    }
                } catch (InterruptedException | ExecutionException ex) {
                    cancelButton.setEnabled(true);
                    JOptionPane.showMessageDialog(
                            CancelPanel.this,
                            "Unable to cancel the booking right now. Please try again.",
                            "Cancellation Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void showBooking(Booking booking) {
        loadedBooking = booking;
        pnrValue.setText(booking.pnr());
        passengerValue.setText(booking.passengerName());
        trainValue.setText(booking.trainNumber() + " — " + booking.trainName());
        classValue.setText(booking.classType());
        dateValue.setText(booking.journeyDate());
        routeValue.setText(booking.source() + " → " + booking.destination());
        cancelButton.setEnabled(true);
    }

    private void clearDetails() {
        loadedBooking = null;
        pnrValue.setText("—");
        passengerValue.setText("—");
        trainValue.setText("—");
        classValue.setText("—");
        dateValue.setText("—");
        routeValue.setText("—");
        cancelButton.setEnabled(false);
    }

    private void setStatus(String message, boolean positive) {
        statusLabel.setText(message);
        statusLabel.setForeground(positive ? Theme.SUCCESS : Theme.ERROR);
    }

    private static JLabel createValueLabel() {
        JLabel label = new JLabel("—");
        label.setFont(Theme.FONT_BASE);
        label.setForeground(Theme.TEXT_PRIMARY);
        return label;
    }
}
