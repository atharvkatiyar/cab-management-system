package cabmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public final class DriverProfileForm extends JFrame {

    private static final long serialVersionUID = 2L;
    private static final String[] COLUMN_NAMES = {"Driver ID", "Name", "Phone", "Email", "License Number"};

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField idField;
    private final JTextField nameField;
    private final JTextField phoneField;
    private final JTextField emailField;
    private final JTextField licenseField;
    private final JLabel statusFeedback;
    private final transient Runnable onChange;

    private String selectedDriverId = null;

    public DriverProfileForm() {
        this(null);
    }

    public DriverProfileForm(Runnable onChange) {
        this.onChange = onChange;

        setTitle("Driver Profile Management");
        setSize(1120, 620);
        setMinimumSize(new Dimension(880, 500));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        UITheme.styleFrame(this);
        setLayout(new BorderLayout());

        add(UITheme.headerBar("DRIVER MANAGEMENT", "Add, update, and remove driver profiles"), BorderLayout.NORTH);

        idField = new JTextField();
        UITheme.styleReadOnlyField(idField);
        idField.setText(DataManager.generateNextDriverId());

        nameField = new JTextField();
        UITheme.styleField(nameField);

        phoneField = new JTextField();
        UITheme.styleField(phoneField);

        emailField = new JTextField();
        UITheme.styleField(emailField);

        licenseField = new JTextField();
        UITheme.styleField(licenseField);

        statusFeedback = UITheme.statusLabel("Changes are auto-saved.");

        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedDriverId = (String) tableModel.getValueAt(row, 0);
                idField.setText(selectedDriverId);
                nameField.setText((String) tableModel.getValueAt(row, 1));
                phoneField.setText((String) tableModel.getValueAt(row, 2));
                emailField.setText((String) tableModel.getValueAt(row, 3));
                licenseField.setText((String) tableModel.getValueAt(row, 4));
            }
        });

        JPanel leftPanel = UITheme.createCardPanel();
        leftPanel.setBorder(UITheme.titledSectionBorder("Driver Details"));
        leftPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(leftPanel, gbc, 0, "Driver ID:", idField);
        addRow(leftPanel, gbc, 1, "Full Name:", nameField);
        addRow(leftPanel, gbc, 2, "Phone (10 digits):", phoneField);
        addRow(leftPanel, gbc, 3, "Email Address:", emailField);
        addRow(leftPanel, gbc, 4, "License Number:", licenseField);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonPanel.setBackground(UITheme.SURFACE);

        JButton addButton = UITheme.accentButton("Add Driver");
        JButton updateButton = UITheme.primaryButton("Update");
        JButton deleteButton = UITheme.dangerButton("Delete");
        JButton clearButton = UITheme.ghostButton("Clear Form");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(16, 6, 8, 6);
        leftPanel.add(buttonPanel, gbc);

        JPanel footerRow = new JPanel(new BorderLayout());
        footerRow.setBackground(UITheme.SURFACE);
        JButton backButton = UITheme.ghostButton("Back");
        footerRow.add(statusFeedback, BorderLayout.WEST);
        footerRow.add(backButton, BorderLayout.EAST);

        gbc.gridy = 6;
        gbc.insets = new Insets(8, 6, 0, 6);
        leftPanel.add(footerRow, gbc);

        gbc.gridy = 7;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JPanel spacer = new JPanel();
        spacer.setBackground(UITheme.SURFACE);
        leftPanel.add(spacer, gbc);

        JScrollPane tableScroll = UITheme.styleScrollPane(table, "Driver Records");

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, tableScroll);
        splitPane.setDividerLocation(420);
        splitPane.setResizeWeight(0.36);
        splitPane.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));
        splitPane.setBackground(UITheme.BACKGROUND);

        add(splitPane, BorderLayout.CENTER);

        addButton.addActionListener(e -> addDriver());
        updateButton.addActionListener(e -> updateDriver());
        deleteButton.addActionListener(e -> deleteDriver());
        clearButton.addActionListener(e -> clearFields());
        backButton.addActionListener(e -> dispose());

        refreshTable();
        setVisible(true);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weighty = 0.0;

        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panel.add(UITheme.fieldLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Driver d : DataManager.getDrivers()) {
            tableModel.addRow(new String[]{
                    d.getDriverId(), d.getName(), d.getPhone(), d.getEmail(), d.getLicenseNumber()
            });
        }
    }

    private boolean validateForm(String excludeId) {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String license = licenseField.getText().trim().toUpperCase();
        String compactLicense = DataManager.normalizeKey(license);

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || license.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!name.matches("^[a-zA-Z\\s]{2,60}$")) {
            JOptionPane.showMessageDialog(this, "Name must be 2-60 letters and spaces only.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            nameField.requestFocusInWindow();
            return false;
        }
        if (!phone.matches("^\\d{10}$")) {
            JOptionPane.showMessageDialog(this, "Phone number must be exactly 10 digits.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            phoneField.requestFocusInWindow();
            return false;
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            emailField.requestFocusInWindow();
            return false;
        }
        if (!compactLicense.matches("^[A-Z0-9]{8,18}$")) {
            JOptionPane.showMessageDialog(this,
                    "License Number must contain 8-18 alphanumeric characters (spaces/hyphens allowed).",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            licenseField.requestFocusInWindow();
            return false;
        }
        if (DataManager.hasDuplicateDriverContactOrLicense(email, phone, license, excludeId)) {
            JOptionPane.showMessageDialog(this,
                    "A driver with this phone, email, or license number already exists.",
                    "Duplicate Record", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void addDriver() {
        if (!validateForm(null)) {
            return;
        }

        String id = DataManager.generateNextDriverId();
        Driver driver = new Driver(
                id,
                nameField.getText().trim(),
                phoneField.getText().trim(),
                emailField.getText().trim().toLowerCase(),
                licenseField.getText().trim().toUpperCase()
        );
        DataManager.addDriver(driver);
        persistAndNotify("Added driver " + id + ".");
        refreshTable();
        clearFields();
    }

    private void updateDriver() {
        if (selectedDriverId == null) {
            JOptionPane.showMessageDialog(this, "Please select a driver to update.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm(selectedDriverId)) {
            return;
        }

        int index = DataManager.findDriverIndexById(selectedDriverId);
        if (index < 0) {
            return;
        }

        Driver updated = new Driver(
                selectedDriverId,
                nameField.getText().trim(),
                phoneField.getText().trim(),
                emailField.getText().trim().toLowerCase(),
                licenseField.getText().trim().toUpperCase()
        );
        DataManager.updateDriver(index, updated);
        persistAndNotify("Updated driver " + selectedDriverId + ".");
        refreshTable();
        clearFields();
    }

    private void deleteDriver() {
        if (selectedDriverId == null) {
            JOptionPane.showMessageDialog(this, "Please select a driver to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (DataManager.isDriverInActiveBooking(selectedDriverId)) {
            JOptionPane.showMessageDialog(this,
                    "This driver is assigned to an active booking and cannot be deleted.\nComplete or cancel the booking first.",
                    "Driver In Use", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete driver " + selectedDriverId + "? Any assigned cabs will become Unassigned.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            int index = DataManager.findDriverIndexById(selectedDriverId);
            if (index >= 0) {
                DataManager.deleteDriver(index);
                persistAndNotify("Deleted driver " + selectedDriverId + ".");
                refreshTable();
                clearFields();
            }
        }
    }

    private void persistAndNotify(String message) {
        DataManager.trySaveSilently();
        statusFeedback.setText(message);
        if (onChange != null) {
            onChange.run();
        }
    }

    private void clearFields() {
        selectedDriverId = null;
        idField.setText(DataManager.generateNextDriverId());
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        licenseField.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UITheme.applyLookAndFeel();
            DataManager.initialize();
            new DriverProfileForm();
        });
    }
}
