package cabmanagement;

import javax.swing.*;
import java.awt.*;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UITheme.applyLookAndFeel();
            DataManager.initialize();
            showHome();
        });
    }

    public static void showHome() {
        JFrame frame = new JFrame("Cab Management System");
        frame.setSize(680, 520);
        frame.setMinimumSize(new Dimension(560, 440));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        UITheme.styleFrame(frame);
        frame.setLayout(new BorderLayout());

        frame.add(
                UITheme.headerBar("CAB MANAGEMENT SYSTEM", "Java Swing OOP Desktop Application"),
                BorderLayout.NORTH
        );

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(UITheme.BACKGROUND);
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));

        GridBagConstraints outer = new GridBagConstraints();
        outer.gridx = 0;
        outer.gridy = 0;
        outer.fill = GridBagConstraints.HORIZONTAL;
        outer.weightx = 1.0;
        outer.insets = new Insets(0, 0, 18, 0);

        // Live stats bar
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 12, 0));
        statsRow.setBackground(UITheme.BACKGROUND);
        statsRow.add(UITheme.createStatCard("Customers", new JLabel(String.valueOf(DataManager.getCustomerCount()))));
        statsRow.add(UITheme.createStatCard("Drivers", new JLabel(String.valueOf(DataManager.getDriverCount()))));
        statsRow.add(UITheme.createStatCard("Available Cabs", new JLabel(String.valueOf(DataManager.getAvailableCabCount()))));
        statsRow.add(UITheme.createStatCard("Bookings", new JLabel(String.valueOf(DataManager.getBookingCount()))));
        centerWrapper.add(statsRow, outer);

        // Role selection card
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel prompt = new JLabel("Choose a portal to continue", SwingConstants.CENTER);
        prompt.setFont(UITheme.SECTION_FONT);
        prompt.setForeground(UITheme.PRIMARY);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(prompt, gbc);

        JLabel hint = new JLabel("Book rides, manage profiles, assign drivers, and track earnings.", SwingConstants.CENTER);
        hint.setFont(UITheme.SMALL_FONT);
        hint.setForeground(UITheme.MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(hint, gbc);

        JPanel buttonRow = new JPanel(new GridLayout(1, 2, 14, 0));
        buttonRow.setBackground(UITheme.SURFACE);

        JButton customerButton = UITheme.primaryButton("Customer Portal");
        customerButton.setPreferredSize(new Dimension(200, 46));
        JButton driverButton = UITheme.accentButton("Driver & Fleet Portal");
        driverButton.setPreferredSize(new Dimension(200, 46));

        buttonRow.add(customerButton);
        buttonRow.add(driverButton);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(buttonRow, gbc);

        outer.gridy = 1;
        outer.insets = new Insets(0, 0, 0, 0);
        centerWrapper.add(card, outer);

        frame.add(centerWrapper, BorderLayout.CENTER);

        // Footer bar
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UITheme.BACKGROUND);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 32, 16, 32));

        JLabel dbNote = new JLabel("Data stored locally at: " + DataManager.DEFAULT_DB_PATH);
        dbNote.setFont(UITheme.SMALL_FONT);
        dbNote.setForeground(UITheme.MUTED);

        JButton resetButton = UITheme.ghostButton("Reset Demo Data");
        resetButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    frame,
                    "Replace all current data with default sample records?",
                    "Reset Demo Data",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION) {
                DataManager.seedDemoData();
                DataManager.trySaveSilently();
                frame.dispose();
                showHome();
            }
        });

        footer.add(dbNote, BorderLayout.WEST);
        footer.add(resetButton, BorderLayout.EAST);
        frame.add(footer, BorderLayout.SOUTH);

        customerButton.addActionListener(e -> {
            frame.dispose();
            new CustomerDashboard();
        });

        driverButton.addActionListener(e -> {
            frame.dispose();
            new DriverDashboard();
        });

        frame.setVisible(true);
    }
}
