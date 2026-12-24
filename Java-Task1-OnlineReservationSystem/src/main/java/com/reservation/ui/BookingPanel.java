package com.reservation.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.reservation.model.Booking;
import com.reservation.model.Train;
import com.reservation.service.BookingService;
import com.reservation.service.BookingService.BookingResult;
import com.reservation.service.Validator;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Two-column reservation form with a train number selector, automatic train name
 * fill, inline validation, and a booking confirmation dialog with Copy PNR.
 */
public class BookingPanel extends JPanel {
    private final BookingService bookingService;
    private final int currentUserId;
    private final Map<String, String> trainNamesByNumber = new LinkedHashMap<>();

    private final JTextField passengerNameField = new JTextField();
    private final JComboBox<String> trainNumberCombo = new JComboBox<>();
    private final JTextField trainNameField = new JTextField();
    private final JComboBox<String> classCombo = createComboBox(Validator.CLASSES);
    private final JTextField journeyDateField = new JTextField();
    private final JComboBox<String> sourceCombo = createComboBox(Validator.STATIONS);
    private final JComboBox<String> destinationCombo = createComboBox(Validator.STATIONS);

    private final JLabel passengerNameError = createErrorLabel();
    private final JLabel trainNumberError = createErrorLabel();
    private final JLabel classError = createErrorLabel();
    private final JLabel journeyDateError = createErrorLabel();
    private final JLabel sourceError = createErrorLabel();
    private final JLabel destinationError = createErrorLabel();

    private final JButton bookButton = new JButton("Book Ticket");
    private final JButton clearButton = new JButton("Clear");
    private final DefaultTableModel trainsTableModel = new DefaultTableModel(
            new Object[]{"Train Number", "Train Name"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public BookingPanel(BookingService bookingService, int currentUserId) {
        this.bookingService = bookingService;
        this.currentUserId = currentUserId;

        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.BACKGROUND);

        buildHeader();
        buildFormCard();
        trainNumberCombo.addActionListener(e -> updateSelectedTrainName());
        loadAvailableTrains();
    }

    private void buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);

        JLabel title = new JLabel("Book Ticket");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.TEXT_PRIMARY);
        header.add(title, BorderLayout.NORTH);

        JLabel subtitle = new JLabel("Enter passenger and journey details to generate a 10-digit PNR.");
        subtitle.setFont(Theme.FONT_BASE);
        subtitle.setForeground(Theme.TEXT_MUTED);
        header.add(subtitle, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
    }

    private void buildFormCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 16");

        passengerNameField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "e.g. Priya Nair");
        trainNumberCombo.addItem("");
        journeyDateField.putClientProperty(
                FlatClientProperties.PLACEHOLDER_TEXT,
                "yyyy-MM-dd (e.g. " + LocalDate.now().plusDays(1) + ")");

        trainNameField.setEditable(false);
        trainNameField.setFocusable(false);
        trainNameField.setBackground(Theme.FIELD_READONLY_BG);
        trainNameField.setForeground(Theme.TEXT_PRIMARY);
        trainNameField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Auto-filled from selected train");

        setFieldHeight(passengerNameField);
        setFieldHeight(trainNumberCombo);
        setFieldHeight(trainNameField);
        setFieldHeight(classCombo);
        setFieldHeight(journeyDateField);
        setFieldHeight(sourceCombo);
        setFieldHeight(destinationCombo);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        // Row 0: Passenger Name (full width)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(fieldBlock("Passenger Name", passengerNameField, passengerNameError), gbc);

        // Row 1: Train Number | Train Name (read-only)
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 12, 16);
        card.add(fieldBlock("Train Number", trainNumberCombo, trainNumberError), gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 16, 12, 0);
        card.add(fieldBlock("Train Name (Read-only)", trainNameField, createErrorLabel()), gbc);

        // Row 2: Class | Journey Date
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 12, 16);
        card.add(fieldBlock("Class", classCombo, classError), gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 16, 12, 0);
        card.add(fieldBlock("Journey Date", journeyDateField, journeyDateError), gbc);

        // Row 3: Source | Destination
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 16, 16);
        card.add(fieldBlock("Source Station", sourceCombo, sourceError), gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 16, 16, 0);
        card.add(fieldBlock("Destination Station", destinationCombo, destinationError), gbc);

        // Row 4: Action Buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);

        clearButton.setFont(Theme.FONT_BOLD);
        clearButton.setPreferredSize(new Dimension(110, 40));
        clearButton.addActionListener(e -> clearForm());

        bookButton.setFont(Theme.FONT_BOLD);
        bookButton.setBackground(Theme.ACCENT);
        bookButton.setForeground(Theme.ACCENT_TEXT);
        bookButton.setFocusPainted(false);
        bookButton.setPreferredSize(new Dimension(140, 40));
        bookButton.addActionListener(e -> submitBooking());

        actions.add(clearButton);
        actions.add(bookButton);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 0, 0, 0);
        card.add(actions, gbc);

        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.NORTH);
        wrapper.add(buildAvailableTrainsCard(), BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);
    }

    private JPanel buildAvailableTrainsCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(16, 24, 16, 24)
        ));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 16");

        JLabel title = new JLabel("Available Trains (click a row to select)");
        title.setFont(Theme.FONT_SUBHEADING);
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        JTable table = new JTable(trainsTableModel);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(140);
        table.getColumnModel().getColumn(1).setPreferredWidth(360);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                String trainNo = trainsTableModel.getValueAt(row, 0).toString();
                trainNumberCombo.setSelectedItem(trainNo);
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(0, 150));
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private void loadAvailableTrains() {
        new SwingWorker<List<Train>, Void>() {
            @Override
            protected List<Train> doInBackground() throws Exception {
                return bookingService.findAllTrains();
            }

            @Override
            protected void done() {
                try {
                    trainNamesByNumber.clear();
                    trainNumberCombo.removeAllItems();
                    trainNumberCombo.addItem("");
                    trainsTableModel.setRowCount(0);
                    for (Train train : get()) {
                        trainNamesByNumber.put(train.trainNumber(), train.trainName());
                        trainNumberCombo.addItem(train.trainNumber());
                        trainsTableModel.addRow(new Object[]{train.trainNumber(), train.trainName()});
                    }
                    updateSelectedTrainName();
                } catch (InterruptedException | ExecutionException ignored) {
                    // Leave list empty if lookup fails.
                }
            }
        }.execute();
    }

    private JPanel fieldBlock(String labelText, JComponent input, JLabel errorLabel) {
        JPanel block = new JPanel(new BorderLayout(0, 5));
        block.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_BOLD);
        label.setForeground(Theme.TEXT_PRIMARY);

        block.add(label, BorderLayout.NORTH);
        block.add(input, BorderLayout.CENTER);
        block.add(errorLabel, BorderLayout.SOUTH);
        return block;
    }

    private void updateSelectedTrainName() {
        String selected = selectedValue(trainNumberCombo);
        if (selected.isEmpty()) {
            trainNameField.setText("");
            return;
        }
        String name = trainNamesByNumber.getOrDefault(selected, "");
        trainNameField.setText(name);
        trainNameField.setForeground(Theme.TEXT_PRIMARY);
        trainNumberError.setText(" ");
    }

    private void submitBooking() {
        clearErrors();

        String passengerName = passengerNameField.getText();
        String trainNumber = selectedValue(trainNumberCombo);
        String classType = selectedValue(classCombo);
        String journeyDate = journeyDateField.getText();
        String source = selectedValue(sourceCombo);
        String destination = selectedValue(destinationCombo);

        bookButton.setEnabled(false);
        bookButton.setText("Booking...");

        new SwingWorker<BookingResult, Void>() {
            @Override
            protected BookingResult doInBackground() throws Exception {
                return bookingService.book(
                        passengerName,
                        trainNumber,
                        classType,
                        journeyDate,
                        source,
                        destination,
                        currentUserId);
            }

            @Override
            protected void done() {
                bookButton.setEnabled(true);
                bookButton.setText("Book Ticket");
                try {
                    BookingResult result = get();
                    if (result.isSuccess()) {
                        showConfirmationDialog(result.booking());
                        clearForm();
                    } else {
                        showFieldErrors(result.errors());
                    }
                } catch (InterruptedException | ExecutionException ex) {
                    JOptionPane.showMessageDialog(
                            BookingPanel.this,
                            "Unable to save your booking right now. Please try again.",
                            "Booking Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void showFieldErrors(Map<String, String> errors) {
        passengerNameError.setText(errors.getOrDefault("passengerName", " "));
        trainNumberError.setText(errors.getOrDefault("trainNumber", " "));
        classError.setText(errors.getOrDefault("classType", " "));
        journeyDateError.setText(errors.getOrDefault("journeyDate", " "));
        sourceError.setText(errors.getOrDefault("source", " "));
        destinationError.setText(errors.getOrDefault("destination", " "));
    }

    private void showConfirmationDialog(Booking booking) {
        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Booking Confirmed",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(Theme.CARD);
        content.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel header = new JLabel("Ticket Booked Successfully");
        header.setFont(Theme.FONT_SUBHEADING);
        header.setForeground(Theme.SUCCESS);
        content.add(header, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridBagLayout());
        details.setOpaque(false);
        addDetailRow(details, 0, "PNR", booking.pnr(), true);
        addDetailRow(details, 1, "Passenger", booking.passengerName(), false);
        addDetailRow(details, 2, "Train", booking.trainNumber() + " — " + booking.trainName(), false);
        addDetailRow(details, 3, "Class", booking.classType(), false);
        addDetailRow(details, 4, "Journey Date", booking.journeyDate(), false);
        addDetailRow(details, 5, "Route", booking.source() + " → " + booking.destination(), false);
        content.add(details, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);

        JButton copyButton = new JButton("Copy PNR");
        copyButton.setFont(Theme.FONT_BOLD);
        copyButton.addActionListener(e -> {
            Toolkit.getDefaultToolkit()
                    .getSystemClipboard()
                    .setContents(new StringSelection(booking.pnr()), null);
            copyButton.setText("Copied!");
        });

        JButton closeButton = new JButton("Done");
        closeButton.setFont(Theme.FONT_BOLD);
        closeButton.setBackground(Theme.ACCENT);
        closeButton.setForeground(Theme.ACCENT_TEXT);
        closeButton.setFocusPainted(false);
        closeButton.addActionListener(e -> dialog.dispose());

        buttons.add(copyButton);
        buttons.add(closeButton);
        content.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(420, 0));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addDetailRow(JPanel panel, int row, String labelText, String valueText, boolean highlight) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = row;
        gbc.insets = new Insets(4, 0, 4, 16);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel key = new JLabel(labelText + ":");
        key.setFont(Theme.FONT_BOLD);
        key.setForeground(Theme.TEXT_MUTED);
        gbc.gridx = 0;
        panel.add(key, gbc);

        JLabel value = new JLabel(valueText);
        value.setFont(highlight ? Theme.FONT_SUBHEADING : Theme.FONT_BASE);
        value.setForeground(highlight ? Theme.ACCENT : Theme.TEXT_PRIMARY);
        gbc.gridx = 1;
        gbc.insets = new Insets(4, 0, 4, 0);
        panel.add(value, gbc);
    }

    private void clearForm() {
        passengerNameField.setText("");
        trainNumberCombo.setSelectedIndex(0);
        trainNameField.setText("");
        trainNameField.setForeground(Theme.TEXT_PRIMARY);
        classCombo.setSelectedIndex(0);
        journeyDateField.setText("");
        sourceCombo.setSelectedIndex(0);
        destinationCombo.setSelectedIndex(0);
        clearErrors();
    }

    private void clearErrors() {
        passengerNameError.setText(" ");
        trainNumberError.setText(" ");
        classError.setText(" ");
        journeyDateError.setText(" ");
        sourceError.setText(" ");
        destinationError.setText(" ");
    }

    private static JComboBox<String> createComboBox(java.util.List<String> options) {
        JComboBox<String> combo = new JComboBox<>();
        combo.addItem("");
        for (String option : options) {
            combo.addItem(option);
        }
        return combo;
    }

    private static String selectedValue(JComboBox<String> combo) {
        Object item = combo.getSelectedItem();
        return item == null ? "" : item.toString();
    }

    private static JLabel createErrorLabel() {
        JLabel label = new JLabel(" ");
        label.setFont(Theme.FONT_SMALL);
        label.setForeground(Theme.ERROR);
        return label;
    }

    private static void setFieldHeight(JComponent field) {
        field.setPreferredSize(new Dimension(0, 38));
    }
}
