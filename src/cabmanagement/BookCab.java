package cabmanagement;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BookCab {

    private final JComboBox<String> customerBox;
    private final JComboBox<String> cabTypeBox;
    private final JComboBox<String> cabBox;
    private final JTextField pickupField;
    private final JTextField dropField;
    private final JSpinner distanceSpinner;
    private final JTextField fareField;
    private final JLabel fareBreakdownLabel;
    private final List<Integer> availableCabIds = new ArrayList<>();

    public BookCab() {
        this(null);
    }

    public BookCab(Runnable onChange) {
        JFrame frame = new JFrame("Book a Cab");
        frame.setSize(680, 580);
        frame.setMinimumSize(new Dimension(580, 520));
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        UITheme.styleFrame(frame);
        frame.setLayout(new BorderLayout());

        frame.add(
                UITheme.headerBar("BOOK A CAB", "Select a customer, route, distance, and available cab"),
                BorderLayout.NORTH
        );

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        pickupField = new JTextField();
        UITheme.styleField(pickupField);

        dropField = new JTextField();
        UITheme.styleField(dropField);

        customerBox = new JComboBox<>();
        UITheme.styleComboBox(customerBox);

        cabTypeBox = new JComboBox<>(new String[]{"Mini", "Sedan", "SUV"});
        UITheme.styleComboBox(cabTypeBox);

        cabBox = new JComboBox<>();
        UITheme.styleComboBox(cabBox);

        distanceSpinner = new JSpinner(new SpinnerNumberModel(10.0, 1.0, 500.0, 1.0));
        distanceSpinner.setFont(UITheme.LABEL_FONT);

        fareField = new JTextField();
        UITheme.styleReadOnlyField(fareField);
        fareField.setFont(UITheme.LABEL_BOLD_FONT);
        fareField.setForeground(UITheme.PRIMARY);

        fareBreakdownLabel = new JLabel(" ");
        fareBreakdownLabel.setFont(UITheme.SMALL_FONT);
        fareBreakdownLabel.setForeground(UITheme.MUTED);

        addFormRow(card, gbc, 0, "Customer:", customerBox);
        addFormRow(card, gbc, 1, "Pickup Location:", pickupField);
        addFormRow(card, gbc, 2, "Drop Location:", dropField);
        addFormRow(card, gbc, 3, "Cab Type:", cabTypeBox);
        addFormRow(card, gbc, 4, "Available Cab:", cabBox);
        addFormRow(card, gbc, 5, "Distance (km):", distanceSpinner);
        addFormRow(card, gbc, 6, "Estimated Fare:", fareField);

        gbc.gridx = 1;
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 8, 10, 8);
        card.add(fareBreakdownLabel, gbc);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        buttonRow.setBackground(UITheme.SURFACE);

        JButton fareButton = UITheme.primaryButton("Recalculate Fare");
        JButton bookButton = UITheme.accentButton("Confirm Booking");
        JButton backButton = UITheme.ghostButton("Back");

        buttonRow.add(fareButton);
        buttonRow.add(bookButton);
        buttonRow.add(backButton);

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 8, 4, 8);
        card.add(buttonRow, gbc);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BACKGROUND);
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
        wrapper.add(card, BorderLayout.CENTER);
        frame.add(wrapper, BorderLayout.CENTER);

        refreshCustomerDropdown();
        refreshCabDropdown();
        updateFareDisplay();

        cabTypeBox.addActionListener(e -> {
            refreshCabDropdown();
            updateFareDisplay();
        });
        distanceSpinner.addChangeListener(e -> updateFareDisplay());
        fareButton.addActionListener(e -> updateFareDisplay());

        bookButton.addActionListener(e -> {
            String pickup = pickupField.getText().trim();
            String drop = dropField.getText().trim();

            if (pickup.isEmpty() || drop.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter both pickup and drop locations.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (pickup.equalsIgnoreCase(drop)) {
                JOptionPane.showMessageDialog(frame, "Pickup and drop locations cannot be the same.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (DataManager.getCustomerCount() == 0 || customerBox.getSelectedIndex() < 0) {
                JOptionPane.showMessageDialog(frame, "No customers available. Please add a customer first.",
                        "Missing Customer", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int cabChoiceIdx = cabBox.getSelectedIndex();
            if (availableCabIds.isEmpty() || cabChoiceIdx < 0 || cabChoiceIdx >= availableCabIds.size()) {
                JOptionPane.showMessageDialog(frame, "No available cabs for the selected cab type.",
                        "No Cab Available", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int selectedCabId = availableCabIds.get(cabChoiceIdx);
            int cabIndex = DataManager.findCabIndexById(selectedCabId);
            Cab selectedCab = DataManager.getCab(cabIndex);
            if (selectedCab == null || !selectedCab.isAvailable()) {
                JOptionPane.showMessageDialog(frame, "Selected cab is no longer available.",
                        "Cab Unavailable", JOptionPane.WARNING_MESSAGE);
                refreshCabDropdown();
                return;
            }

            String customerId = extractIdPrefix((String) customerBox.getSelectedItem());
            Customer customer = DataManager.findCustomerById(customerId);
            if (customer == null) {
                JOptionPane.showMessageDialog(frame, "Selected customer could not be found.",
                        "Invalid Customer", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double distanceKm = ((Number) distanceSpinner.getValue()).doubleValue();
            double fare = DataManager.calculateFare(selectedCab.getCabType(), distanceKm);
            String driverId = selectedCab.getAssignedDriverId();
            String driverName = DataManager.getDriverDisplayName(driverId);

            selectedCab.setStatus("Busy");
            DataManager.updateCab(cabIndex, selectedCab);

            String bookingId = DataManager.generateNextBookingId();
            Booking booking = new Booking(
                    bookingId, customer, selectedCab,
                    driverId, driverName,
                    pickup, drop, distanceKm, fare
            );
            DataManager.addBooking(booking);

            try {
                DataManager.saveDatabase();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame,
                        "Booking created in memory, but failed to save to disk:\n" + ex.getMessage(),
                        "Save Warning", JOptionPane.WARNING_MESSAGE);
            }

            if (onChange != null) {
                onChange.run();
            }

            JOptionPane.showMessageDialog(frame,
                    "Cab booked successfully!\n\n"
                            + "Booking ID: " + booking.getBookingId() + "\n"
                            + "Customer: " + customer.getName() + "\n"
                            + "Route: " + pickup + " -> " + drop + " (" + String.format("%.1f", distanceKm) + " km)\n"
                            + "Cab: " + selectedCab.getCabNumber() + " (" + selectedCab.getCabType() + ")\n"
                            + "Driver: " + driverName + "\n"
                            + "Fare: \u20B9" + String.format("%.2f", fare),
                    "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);

            frame.dispose();
        });

        backButton.addActionListener(e -> frame.dispose());
        frame.setVisible(true);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent input) {
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(7, 8, 7, 8);

        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panel.add(UITheme.fieldLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(input, gbc);
    }

    private void refreshCustomerDropdown() {
        customerBox.removeAllItems();
        for (Customer c : DataManager.getCustomers()) {
            customerBox.addItem(c.getCustomerId() + " - " + c.getName());
        }
        if (customerBox.getItemCount() == 0) {
            customerBox.addItem("No customers available");
            customerBox.setEnabled(false);
        } else {
            customerBox.setEnabled(true);
        }
    }

    private void refreshCabDropdown() {
        cabBox.removeAllItems();
        availableCabIds.clear();
        String selectedType = (String) cabTypeBox.getSelectedItem();

        for (Cab cab : DataManager.getCabs()) {
            if (cab.isAvailable() && cab.getCabType().equalsIgnoreCase(selectedType)) {
                String driverName = DataManager.getDriverDisplayName(cab.getAssignedDriverId());
                cabBox.addItem(cab.getCabNumber() + " (" + cab.getCabType() + ") — Driver: " + driverName);
                availableCabIds.add(cab.getCabId());
            }
        }

        if (availableCabIds.isEmpty()) {
            cabBox.addItem("No available " + selectedType + " cabs");
            cabBox.setEnabled(false);
        } else {
            cabBox.setEnabled(true);
        }
    }

    private void updateFareDisplay() {
        String cabType = (String) cabTypeBox.getSelectedItem();
        double distanceKm = ((Number) distanceSpinner.getValue()).doubleValue();
        double base = DataManager.getBaseFare(cabType);
        double rate = DataManager.getRatePerKm(cabType);
        double fare = DataManager.calculateFare(cabType, distanceKm);

        fareField.setText("\u20B9" + String.format("%.2f", fare));
        fareBreakdownLabel.setText(String.format(
                "Base \u20B9%.0f + %.1f km \u00D7 \u20B9%.0f/km",
                base, distanceKm, rate
        ));
    }

    private String extractIdPrefix(String item) {
        if (item == null) {
            return null;
        }
        int dash = item.indexOf(" - ");
        return dash > 0 ? item.substring(0, dash).trim() : null;
    }
}
