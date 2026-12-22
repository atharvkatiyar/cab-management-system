package cabmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CustomerDashboard {

    private final JLabel customersStat = new JLabel();
    private final JLabel availableCabsStat = new JLabel();
    private final JLabel activeBookingsStat = new JLabel();
    private final JLabel completedBookingsStat = new JLabel();

    public CustomerDashboard() {
        JFrame frame = new JFrame("Customer Portal - Cab Management System");
        frame.setSize(860, 560);
        frame.setMinimumSize(new Dimension(700, 480));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        UITheme.styleFrame(frame);
        frame.setLayout(new BorderLayout());

        frame.add(
                UITheme.headerBar("CUSTOMER PORTAL", "Book rides, manage profiles, inspect bookings, and review payments"),
                BorderLayout.NORTH
        );

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(UITheme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 20, 32));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 12, 0));
        statsRow.setBackground(UITheme.BACKGROUND);
        statsRow.add(UITheme.createStatCard("Registered Customers", customersStat));
        statsRow.add(UITheme.createStatCard("Available Cabs", availableCabsStat));
        statsRow.add(UITheme.createStatCard("Active Rides", activeBookingsStat));
        statsRow.add(UITheme.createStatCard("Completed Rides", completedBookingsStat));

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);
        content.add(statsRow, gbc);

        JPanel actionCard = UITheme.createCardPanel();
        actionCard.setLayout(new GridLayout(2, 2, 16, 16));

        JButton bookButton = UITheme.accentButton("Book a Cab");
        JButton profileButton = UITheme.primaryButton("Manage Customers");
        JButton ridesButton = UITheme.primaryButton("My Rides");
        JButton paymentButton = UITheme.primaryButton("Payments Summary");

        Dimension btnSize = new Dimension(200, 58);
        bookButton.setPreferredSize(btnSize);
        profileButton.setPreferredSize(btnSize);
        ridesButton.setPreferredSize(btnSize);
        paymentButton.setPreferredSize(btnSize);

        actionCard.add(bookButton);
        actionCard.add(profileButton);
        actionCard.add(ridesButton);
        actionCard.add(paymentButton);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        content.add(actionCard, gbc);

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomRow.setBackground(UITheme.BACKGROUND);
        JButton homeButton = UITheme.ghostButton("Back to Home");
        bottomRow.add(homeButton);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        content.add(bottomRow, gbc);

        frame.add(content, BorderLayout.CENTER);

        bookButton.addActionListener(e -> new BookCab(this::refreshStats));
        profileButton.addActionListener(e -> new CustomerProfileManagement(this::refreshStats));
        ridesButton.addActionListener(e -> showMyRides(frame));
        paymentButton.addActionListener(e -> showPayments(frame));
        homeButton.addActionListener(e -> {
            frame.dispose();
            Main.showHome();
        });

        refreshStats();
        frame.setVisible(true);
    }

    private void refreshStats() {
        customersStat.setText(String.valueOf(DataManager.getCustomerCount()));
        availableCabsStat.setText(String.valueOf(DataManager.getAvailableCabCount()));
        activeBookingsStat.setText(String.valueOf(DataManager.getActiveBookingCount()));
        completedBookingsStat.setText(String.valueOf(DataManager.getCompletedBookingCount()));
    }

    private void showMyRides(JFrame parent) {
        JDialog dialog = new JDialog(parent, "My Rides", true);
        dialog.setSize(980, 500);
        dialog.setLocationRelativeTo(parent);
        dialog.getContentPane().setBackground(UITheme.BACKGROUND);
        dialog.setLayout(new BorderLayout(0, 10));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        topBar.setBackground(UITheme.SURFACE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER));

        JComboBox<String> customerFilter = createCustomerFilterCombo();
        topBar.add(UITheme.fieldLabel("Filter by Customer:"));
        topBar.add(customerFilter);

        String[] columns = {"Booking ID", "Customer", "Cab", "Driver", "Pickup", "Drop", "Dist (km)", "Fare", "Status", "Booked At"};
        DefaultTableModel model = createReadOnlyModel(columns);

        Runnable loadRows = () -> {
            model.setRowCount(0);
            String filterId = extractFilterId((String) customerFilter.getSelectedItem());
            for (Booking b : DataManager.getBookings()) {
                if (filterId != null && !filterId.equals(b.getCustomer().getCustomerId())) {
                    continue;
                }
                model.addRow(new String[]{
                        b.getBookingId(),
                        b.getCustomer().getName(),
                        b.getCab().getCabNumber() + " (" + b.getCab().getCabType() + ")",
                        b.getAssignedDriverName(),
                        b.getPickupLocation(),
                        b.getDropLocation(),
                        String.format("%.1f", b.getDistanceKm()),
                        "\u20B9" + String.format("%.2f", b.getFare()),
                        b.getStatus().toString(),
                        b.getCreatedAt()
                });
            }
        };

        loadRows.run();
        customerFilter.addActionListener(e -> loadRows.run());

        JTable table = new JTable(model);
        UITheme.styleTable(table);
        JScrollPane scroll = UITheme.styleScrollPane(table, "Bookings");

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.BACKGROUND);
        center.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        center.add(scroll, BorderLayout.CENTER);

        JButton cancelRideButton = UITheme.dangerButton("Cancel Selected Ride");
        cancelRideButton.setEnabled(false);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                cancelRideButton.setEnabled(false);
                return;
            }
            String status = (String) model.getValueAt(row, 8);
            cancelRideButton.setEnabled(Booking.BookingStatus.BOOKED.name().equals(status));
        });

        cancelRideButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                return;
            }
            String bookingId = (String) model.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(
                    dialog,
                    "Cancel booking " + bookingId + "? The assigned cab will become available again.",
                    "Confirm Cancellation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION) {
                DataManager.updateBookingStatus(bookingId, Booking.BookingStatus.CANCELLED);
                DataManager.trySaveSilently();
                loadRows.run();
                refreshStats();
                cancelRideButton.setEnabled(false);
            }
        });

        JButton closeButton = UITheme.ghostButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(UITheme.SURFACE);
        bottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        JLabel hint = new JLabel("Only BOOKED rides can be cancelled from the customer portal.");
        hint.setFont(UITheme.SMALL_FONT);
        hint.setForeground(UITheme.MUTED);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setBackground(UITheme.SURFACE);
        buttons.add(cancelRideButton);
        buttons.add(closeButton);

        bottom.add(hint, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);

        dialog.add(topBar, BorderLayout.NORTH);
        dialog.add(center, BorderLayout.CENTER);
        dialog.add(bottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showPayments(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Payments Summary", true);
        dialog.setSize(900, 480);
        dialog.setLocationRelativeTo(parent);
        dialog.getContentPane().setBackground(UITheme.BACKGROUND);
        dialog.setLayout(new BorderLayout(0, 10));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        topBar.setBackground(UITheme.SURFACE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER));

        JComboBox<String> customerFilter = createCustomerFilterCombo();
        topBar.add(UITheme.fieldLabel("Filter by Customer:"));
        topBar.add(customerFilter);

        String[] columns = {"Booking ID", "Customer", "Cab Type", "Pickup", "Drop", "Fare", "Status", "Payment"};
        DefaultTableModel model = createReadOnlyModel(columns);

        JLabel paidLabel = new JLabel();
        paidLabel.setFont(UITheme.LABEL_BOLD_FONT);
        paidLabel.setForeground(UITheme.SUCCESS);

        JLabel pendingLabel = new JLabel();
        pendingLabel.setFont(UITheme.LABEL_BOLD_FONT);
        pendingLabel.setForeground(UITheme.PRIMARY);

        Runnable loadRows = () -> {
            model.setRowCount(0);
            String filterId = extractFilterId((String) customerFilter.getSelectedItem());
            double paidTotal = 0.0;
            double pendingTotal = 0.0;

            for (Booking b : DataManager.getBookings()) {
                if (filterId != null && !filterId.equals(b.getCustomer().getCustomerId())) {
                    continue;
                }
                String paymentState;
                if (b.getStatus() == Booking.BookingStatus.COMPLETED) {
                    paymentState = "Paid";
                    paidTotal += b.getFare();
                } else if (b.getStatus() == Booking.BookingStatus.CANCELLED) {
                    paymentState = "Voided";
                } else {
                    paymentState = "Pending";
                    pendingTotal += b.getFare();
                }
                model.addRow(new String[]{
                        b.getBookingId(),
                        b.getCustomer().getName(),
                        b.getCab().getCabType(),
                        b.getPickupLocation(),
                        b.getDropLocation(),
                        "\u20B9" + String.format("%.2f", b.getFare()),
                        b.getStatus().toString(),
                        paymentState
                });
            }

            paidLabel.setText("Paid (Completed): \u20B9" + String.format("%.2f", paidTotal));
            pendingLabel.setText("Pending (Active): \u20B9" + String.format("%.2f", pendingTotal));
        };

        loadRows.run();
        customerFilter.addActionListener(e -> loadRows.run());

        JTable table = new JTable(model);
        UITheme.styleTable(table);
        JScrollPane scroll = UITheme.styleScrollPane(table, "Payment Records");

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.BACKGROUND);
        center.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        center.add(scroll, BorderLayout.CENTER);

        JButton closeButton = UITheme.ghostButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());

        JPanel totalsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        totalsPanel.setBackground(UITheme.SURFACE);
        totalsPanel.add(paidLabel);
        totalsPanel.add(pendingLabel);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(UITheme.SURFACE);
        bottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        bottom.add(totalsPanel, BorderLayout.WEST);
        bottom.add(closeButton, BorderLayout.EAST);

        dialog.add(topBar, BorderLayout.NORTH);
        dialog.add(center, BorderLayout.CENTER);
        dialog.add(bottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private JComboBox<String> createCustomerFilterCombo() {
        JComboBox<String> combo = new JComboBox<>();
        UITheme.styleComboBox(combo);
        combo.addItem("All Customers");
        for (Customer c : DataManager.getCustomers()) {
            combo.addItem(c.getCustomerId() + " - " + c.getName());
        }
        return combo;
    }

    private String extractFilterId(String selected) {
        if (selected == null || selected.startsWith("All ")) {
            return null;
        }
        int dash = selected.indexOf(" - ");
        return dash > 0 ? selected.substring(0, dash).trim() : null;
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
