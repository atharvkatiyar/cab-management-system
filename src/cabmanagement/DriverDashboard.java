package cabmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DriverDashboard {

    private final JLabel activeRequestsStat = new JLabel();
    private final JLabel totalCabsStat = new JLabel();
    private final JLabel completedRidesStat = new JLabel();
    private final JLabel earningsStat = new JLabel();

    public DriverDashboard() {
        JFrame frame = new JFrame("Driver & Fleet Portal - Cab Management System");
        frame.setSize(880, 580);
        frame.setMinimumSize(new Dimension(720, 500));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        UITheme.styleFrame(frame);
        frame.setLayout(new BorderLayout());

        frame.add(
                UITheme.headerBar("DRIVER & FLEET PORTAL", "Manage drivers, cabs, active ride requests, and earnings"),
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
        statsRow.add(UITheme.createStatCard("Active Requests", activeRequestsStat));
        statsRow.add(UITheme.createStatCard("Total Cabs", totalCabsStat));
        statsRow.add(UITheme.createStatCard("Completed Rides", completedRidesStat));
        statsRow.add(UITheme.createStatCard("Total Earnings", earningsStat));

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);
        content.add(statsRow, gbc);

        JPanel actionCard = UITheme.createCardPanel();
        actionCard.setLayout(new GridLayout(2, 3, 14, 14));

        JButton requestsButton = UITheme.accentButton("Ride Requests");
        JButton ridesButton = UITheme.primaryButton("All Rides");
        JButton earningsButton = UITheme.successButton("Earnings Summary");
        JButton manageDriversButton = UITheme.primaryButton("Manage Drivers");
        JButton manageCabsButton = UITheme.primaryButton("Manage Cabs");
        JButton homeButton = UITheme.ghostButton("Back to Home");

        Dimension btnSize = new Dimension(180, 56);
        requestsButton.setPreferredSize(btnSize);
        ridesButton.setPreferredSize(btnSize);
        earningsButton.setPreferredSize(btnSize);
        manageDriversButton.setPreferredSize(btnSize);
        manageCabsButton.setPreferredSize(btnSize);
        homeButton.setPreferredSize(btnSize);

        actionCard.add(requestsButton);
        actionCard.add(ridesButton);
        actionCard.add(earningsButton);
        actionCard.add(manageDriversButton);
        actionCard.add(manageCabsButton);
        actionCard.add(homeButton);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        content.add(actionCard, gbc);

        frame.add(content, BorderLayout.CENTER);

        requestsButton.addActionListener(e -> showRideRequests(frame));
        ridesButton.addActionListener(e -> showAllRides(frame));
        earningsButton.addActionListener(e -> showEarnings(frame));
        manageDriversButton.addActionListener(e -> new DriverProfileForm(this::refreshStats));
        manageCabsButton.addActionListener(e -> new CabManagementFrame(this::refreshStats));
        homeButton.addActionListener(e -> {
            frame.dispose();
            Main.showHome();
        });

        refreshStats();
        frame.setVisible(true);
    }

    private void refreshStats() {
        activeRequestsStat.setText(String.valueOf(DataManager.getActiveBookingCount()));
        totalCabsStat.setText(String.valueOf(DataManager.getCabCount()));
        completedRidesStat.setText(String.valueOf(DataManager.getCompletedBookingCount()));
        earningsStat.setText("\u20B9" + String.format("%.0f", DataManager.getTotalCompletedEarnings()));
    }

    private void showRideRequests(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Active Ride Requests", true);
        dialog.setSize(980, 500);
        dialog.setLocationRelativeTo(parent);
        dialog.getContentPane().setBackground(UITheme.BACKGROUND);
        dialog.setLayout(new BorderLayout(0, 10));

        String[] columns = {"Booking ID", "Customer", "Cab", "Driver", "Pickup", "Drop", "Dist (km)", "Fare", "Status"};
        DefaultTableModel model = createReadOnlyModel(columns);

        Runnable loadRows = () -> {
            model.setRowCount(0);
            for (Booking b : DataManager.getBookings()) {
                if (b.isActive()) {
                    model.addRow(new String[]{
                            b.getBookingId(),
                            b.getCustomer().getName(),
                            b.getCab().getCabNumber() + " (" + b.getCab().getCabType() + ")",
                            b.getAssignedDriverName(),
                            b.getPickupLocation(),
                            b.getDropLocation(),
                            String.format("%.1f", b.getDistanceKm()),
                            "\u20B9" + String.format("%.2f", b.getFare()),
                            b.getStatus().toString()
                    });
                }
            }
        };

        loadRows.run();

        JTable table = new JTable(model);
        UITheme.styleTable(table);
        JScrollPane scroll = UITheme.styleScrollPane(table, "Active Bookings (BOOKED / IN_PROGRESS)");

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.BACKGROUND);
        center.setBorder(BorderFactory.createEmptyBorder(14, 14, 0, 14));
        center.add(scroll, BorderLayout.CENTER);

        JButton startButton = UITheme.primaryButton("Start Ride");
        JButton completeButton = UITheme.successButton("Complete Ride");
        JButton cancelButton = UITheme.dangerButton("Cancel Ride");
        JButton closeButton = UITheme.ghostButton("Close");

        startButton.setEnabled(false);
        completeButton.setEnabled(false);
        cancelButton.setEnabled(false);

        Runnable syncButtons = () -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                startButton.setEnabled(false);
                completeButton.setEnabled(false);
                cancelButton.setEnabled(false);
                return;
            }
            String status = (String) model.getValueAt(row, 8);
            boolean isBooked = Booking.BookingStatus.BOOKED.name().equals(status);
            boolean isInProgress = Booking.BookingStatus.IN_PROGRESS.name().equals(status);
            startButton.setEnabled(isBooked);
            completeButton.setEnabled(isBooked || isInProgress);
            cancelButton.setEnabled(isBooked || isInProgress);
        };

        table.getSelectionModel().addListSelectionListener(e -> syncButtons.run());

        startButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                return;
            }
            String bookingId = (String) model.getValueAt(row, 0);
            DataManager.updateBookingStatus(bookingId, Booking.BookingStatus.IN_PROGRESS);
            DataManager.trySaveSilently();
            loadRows.run();
            syncButtons.run();
            refreshStats();
        });

        completeButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                return;
            }
            String bookingId = (String) model.getValueAt(row, 0);
            DataManager.updateBookingStatus(bookingId, Booking.BookingStatus.COMPLETED);
            DataManager.trySaveSilently();
            loadRows.run();
            syncButtons.run();
            refreshStats();
            JOptionPane.showMessageDialog(dialog,
                    "Booking " + bookingId + " marked as COMPLETED.\nFare added to earnings and cab is now Available.",
                    "Ride Completed", JOptionPane.INFORMATION_MESSAGE);
        });

        cancelButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                return;
            }
            String bookingId = (String) model.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(
                    dialog,
                    "Cancel booking " + bookingId + "? The cab will be set back to Available.",
                    "Confirm Cancellation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION) {
                DataManager.updateBookingStatus(bookingId, Booking.BookingStatus.CANCELLED);
                DataManager.trySaveSilently();
                loadRows.run();
                syncButtons.run();
                refreshStats();
            }
        });

        closeButton.addActionListener(e -> dialog.dispose());

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(UITheme.SURFACE);
        bottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JLabel hint = new JLabel("Select a booking to start, complete, or cancel it.");
        hint.setFont(UITheme.SMALL_FONT);
        hint.setForeground(UITheme.MUTED);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(UITheme.SURFACE);
        actions.add(startButton);
        actions.add(completeButton);
        actions.add(cancelButton);
        actions.add(closeButton);

        bottom.add(hint, BorderLayout.WEST);
        bottom.add(actions, BorderLayout.EAST);

        dialog.add(center, BorderLayout.CENTER);
        dialog.add(bottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showAllRides(JFrame parent) {
        JDialog dialog = new JDialog(parent, "All Rides History", true);
        dialog.setSize(980, 500);
        dialog.setLocationRelativeTo(parent);
        dialog.getContentPane().setBackground(UITheme.BACKGROUND);
        dialog.setLayout(new BorderLayout(0, 10));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        topBar.setBackground(UITheme.SURFACE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER));

        JComboBox<String> driverFilter = createDriverFilterCombo();
        JComboBox<String> statusFilter = new JComboBox<>(new String[]{
                "ALL", "BOOKED", "IN_PROGRESS", "COMPLETED", "CANCELLED"
        });
        UITheme.styleComboBox(statusFilter);

        topBar.add(UITheme.fieldLabel("Driver:"));
        topBar.add(driverFilter);
        topBar.add(UITheme.fieldLabel("Status:"));
        topBar.add(statusFilter);

        String[] columns = {"Booking ID", "Customer", "Cab", "Driver", "Pickup", "Drop", "Dist (km)", "Fare", "Status", "Booked At"};
        DefaultTableModel model = createReadOnlyModel(columns);

        Runnable loadRows = () -> {
            model.setRowCount(0);
            String driverId = extractFilterId((String) driverFilter.getSelectedItem());
            String statusChoice = (String) statusFilter.getSelectedItem();

            for (Booking b : DataManager.getBookings()) {
                if (driverId != null && !driverId.equals(b.getAssignedDriverId())) {
                    continue;
                }
                if (!"ALL".equals(statusChoice) && !b.getStatus().name().equals(statusChoice)) {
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
        driverFilter.addActionListener(e -> loadRows.run());
        statusFilter.addActionListener(e -> loadRows.run());

        JTable table = new JTable(model);
        UITheme.styleTable(table);
        JScrollPane scroll = UITheme.styleScrollPane(table, "Ride Records");

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.BACKGROUND);
        center.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        center.add(scroll, BorderLayout.CENTER);

        JButton closeButton = UITheme.ghostButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 10));
        bottom.setBackground(UITheme.SURFACE);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        bottom.add(closeButton);

        dialog.add(topBar, BorderLayout.NORTH);
        dialog.add(center, BorderLayout.CENTER);
        dialog.add(bottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showEarnings(JFrame parent) {
        JDialog dialog = new JDialog(parent, "Earnings Summary", true);
        dialog.setSize(560, 400);
        dialog.setLocationRelativeTo(parent);
        dialog.getContentPane().setBackground(UITheme.BACKGROUND);
        dialog.setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        topBar.setBackground(UITheme.SURFACE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER));

        JComboBox<String> driverFilter = createDriverFilterCombo();
        topBar.add(UITheme.fieldLabel("Filter by Driver:"));
        topBar.add(driverFilter);

        JLabel totalAmount = new JLabel("\u20B90.00", SwingConstants.CENTER);
        totalAmount.setFont(new Font(UITheme.TITLE_FONT.getFamily(), Font.BOLD, 36));
        totalAmount.setForeground(UITheme.SUCCESS);

        JLabel completedLabel = new JLabel();
        JLabel activeLabel = new JLabel();
        JLabel cancelledLabel = new JLabel();
        JLabel avgFareLabel = new JLabel();

        Runnable updateMetrics = () -> {
            String driverId = extractFilterId((String) driverFilter.getSelectedItem());
            double total = 0.0;
            int completed = 0;
            int active = 0;
            int cancelled = 0;

            for (Booking b : DataManager.getBookings()) {
                if (driverId != null && !driverId.equals(b.getAssignedDriverId())) {
                    continue;
                }
                if (b.getStatus() == Booking.BookingStatus.COMPLETED) {
                    total += b.getFare();
                    completed++;
                } else if (b.getStatus() == Booking.BookingStatus.CANCELLED) {
                    cancelled++;
                } else {
                    active++;
                }
            }

            double avg = completed > 0 ? total / completed : 0.0;
            totalAmount.setText("\u20B9" + String.format("%.2f", total));
            completedLabel.setText(String.valueOf(completed));
            activeLabel.setText(String.valueOf(active));
            cancelledLabel.setText(String.valueOf(cancelled));
            avgFareLabel.setText("\u20B9" + String.format("%.0f", avg));
        };

        updateMetrics.run();
        driverFilter.addActionListener(e -> updateMetrics.run());

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(UITheme.BACKGROUND);
        center.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        JPanel heroCard = UITheme.createCardPanel();
        heroCard.setLayout(new GridLayout(2, 1, 0, 4));
        JLabel heroTitle = new JLabel("Total Completed Earnings", SwingConstants.CENTER);
        heroTitle.setFont(UITheme.SUBTITLE_FONT);
        heroTitle.setForeground(UITheme.MUTED);
        heroCard.add(heroTitle);
        heroCard.add(totalAmount);

        JPanel grid = new JPanel(new GridLayout(2, 2, 12, 12));
        grid.setBackground(UITheme.BACKGROUND);
        grid.add(UITheme.createStatCard("Completed Rides", completedLabel));
        grid.add(UITheme.createStatCard("Active Rides", activeLabel));
        grid.add(UITheme.createStatCard("Cancelled Rides", cancelledLabel));
        grid.add(UITheme.createStatCard("Average Fare", avgFareLabel));

        center.add(heroCard, BorderLayout.NORTH);
        center.add(grid, BorderLayout.CENTER);

        JButton closeButton = UITheme.ghostButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 10));
        bottom.setBackground(UITheme.SURFACE);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        bottom.add(closeButton);

        dialog.add(topBar, BorderLayout.NORTH);
        dialog.add(center, BorderLayout.CENTER);
        dialog.add(bottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private JComboBox<String> createDriverFilterCombo() {
        JComboBox<String> combo = new JComboBox<>();
        UITheme.styleComboBox(combo);
        combo.addItem("All Drivers");
        for (Driver d : DataManager.getDrivers()) {
            combo.addItem(d.getDriverId() + " - " + d.getName());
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
