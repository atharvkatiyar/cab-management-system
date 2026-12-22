package cabmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public final class CabManagementFrame extends JFrame {

    private static final long serialVersionUID = 2L;
    private static final String[] COLUMN_NAMES = {"Cab ID", "Cab Number", "Cab Type", "Assigned Driver", "Status"};

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField idField;
    private final JTextField cabNumberField;
    private final JComboBox<String> cabTypeBox;
    private final JComboBox<String> driverBox;
    private final JComboBox<String> statusBox;
    private final JLabel statusFeedback;
    private final transient Runnable onChange;

    private int selectedCabId = -1;

    public CabManagementFrame() {
        this(null);
    }

    public CabManagementFrame(Runnable onChange) {
        this.onChange = onChange;

        setTitle("Cab Management");
        setSize(1080, 620);
        setMinimumSize(new Dimension(860, 500));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        UITheme.styleFrame(this);
        setLayout(new BorderLayout());

        add(UITheme.headerBar("CAB MANAGEMENT", "Add, update, remove cabs and assign drivers"), BorderLayout.NORTH);

        idField = new JTextField();
        UITheme.styleReadOnlyField(idField);
        idField.setText(String.valueOf(DataManager.generateNextCabId()));

        cabNumberField = new JTextField();
        UITheme.styleField(cabNumberField);

        cabTypeBox = new JComboBox<>(new String[]{"Mini", "Sedan", "SUV"});
        UITheme.styleComboBox(cabTypeBox);

        driverBox = new JComboBox<>();
        UITheme.styleComboBox(driverBox);

        statusBox = new JComboBox<>(new String[]{"Available", "Busy", "Offline"});
        UITheme.styleComboBox(statusBox);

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
                selectedCabId = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
                Cab cab = DataManager.findCabById(selectedCabId);
                if (cab != null) {
                    idField.setText(String.valueOf(cab.getCabId()));
                    cabNumberField.setText(cab.getCabNumber());
                    cabTypeBox.setSelectedItem(cab.getCabType());
                    statusBox.setSelectedItem(cab.getStatus());
                    selectDriverInDropdown(cab.getAssignedDriverId());
                }
            }
        });

        JPanel leftPanel = UITheme.createCardPanel();
        leftPanel.setBorder(UITheme.titledSectionBorder("Cab Details"));
        leftPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(leftPanel, gbc, 0, "Cab ID:", idField);
        addRow(leftPanel, gbc, 1, "Cab Number:", cabNumberField);
        addRow(leftPanel, gbc, 2, "Cab Type:", cabTypeBox);
        addRow(leftPanel, gbc, 3, "Assigned Driver:", driverBox);
        addRow(leftPanel, gbc, 4, "Status:", statusBox);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonPanel.setBackground(UITheme.SURFACE);

        JButton addButton = UITheme.accentButton("Add Cab");
        JButton updateButton = UITheme.primaryButton("Update Cab");
        JButton deleteButton = UITheme.dangerButton("Delete Cab");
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

        // Filler to push form elements to top
        gbc.gridy = 7;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JPanel spacer = new JPanel();
        spacer.setBackground(UITheme.SURFACE);
        leftPanel.add(spacer, gbc);

        JScrollPane tableScroll = UITheme.styleScrollPane(table, "Cab Fleet Records");

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, tableScroll);
        splitPane.setDividerLocation(400);
        splitPane.setResizeWeight(0.36);
        splitPane.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));
        splitPane.setBackground(UITheme.BACKGROUND);

        add(splitPane, BorderLayout.CENTER);

        addButton.addActionListener(e -> addCab());
        updateButton.addActionListener(e -> updateCab());
        deleteButton.addActionListener(e -> deleteCab());
        clearButton.addActionListener(e -> clearFields());
        backButton.addActionListener(e -> dispose());

        refreshDriverDropdown();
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

    private void refreshDriverDropdown() {
        driverBox.removeAllItems();
        driverBox.addItem("Unassigned");
        for (Driver d : DataManager.getDrivers()) {
            driverBox.addItem(d.getDriverId() + " - " + d.getName());
        }
    }

    private void selectDriverInDropdown(String driverId) {
        if (driverId == null) {
            driverBox.setSelectedIndex(0);
            return;
        }
        for (int i = 1; i < driverBox.getItemCount(); i++) {
            if (driverBox.getItemAt(i).startsWith(driverId + " - ")) {
                driverBox.setSelectedIndex(i);
                return;
            }
        }
        driverBox.setSelectedIndex(0);
    }

    private String getSelectedDriverId() {
        String selected = (String) driverBox.getSelectedItem();
        if (selected == null || "Unassigned".equals(selected)) {
            return null;
        }
        int dash = selected.indexOf(" - ");
        return dash > 0 ? selected.substring(0, dash).trim() : null;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Cab cab : DataManager.getCabs()) {
            tableModel.addRow(new String[]{
                    String.valueOf(cab.getCabId()),
                    cab.getCabNumber(),
                    cab.getCabType(),
                    DataManager.getDriverDisplayName(cab.getAssignedDriverId()),
                    cab.getStatus()
            });
        }
    }

    private boolean validateForm(int excludeCabId) {
        String cabNumber = cabNumberField.getText().trim().toUpperCase();
        if (cabNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a cab registration number.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            cabNumberField.requestFocusInWindow();
            return false;
        }
        if (!cabNumber.matches("^[A-Z0-9\\s-]{6,15}$")) {
            JOptionPane.showMessageDialog(this,
                    "Cab Number must be 6-15 alphanumeric characters (e.g. RJ14 TA 4821).",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            cabNumberField.requestFocusInWindow();
            return false;
        }
        if (DataManager.hasDuplicateCabNumber(cabNumber, excludeCabId)) {
            JOptionPane.showMessageDialog(this,
                    "A cab with this registration number already exists.",
                    "Duplicate Cab", JOptionPane.WARNING_MESSAGE);
            cabNumberField.requestFocusInWindow();
            return false;
        }
        return true;
    }

    private void addCab() {
        if (!validateForm(-1)) {
            return;
        }

        int cabId = DataManager.generateNextCabId();
        String cabNumber = cabNumberField.getText().trim().toUpperCase();
        String cabType = (String) cabTypeBox.getSelectedItem();
        String status = (String) statusBox.getSelectedItem();
        String driverId = getSelectedDriverId();

        Cab cab = new Cab(cabId, cabNumber, cabType, status, driverId);
        DataManager.addCab(cab);
        persistAndNotify("Saved cab #" + cabId + ".");
        refreshTable();
        clearFields();
    }

    private void updateCab() {
        if (selectedCabId < 0) {
            JOptionPane.showMessageDialog(this, "Please select a cab from the table to update.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm(selectedCabId)) {
            return;
        }

        int index = DataManager.findCabIndexById(selectedCabId);
        if (index < 0) {
            return;
        }

        String cabNumber = cabNumberField.getText().trim().toUpperCase();
        String cabType = (String) cabTypeBox.getSelectedItem();
        String status = (String) statusBox.getSelectedItem();
        String driverId = getSelectedDriverId();

        Cab updated = new Cab(selectedCabId, cabNumber, cabType, status, driverId);
        DataManager.updateCab(index, updated);
        persistAndNotify("Updated cab #" + selectedCabId + ".");
        refreshTable();
        clearFields();
    }

    private void deleteCab() {
        if (selectedCabId < 0) {
            JOptionPane.showMessageDialog(this, "Please select a cab from the table to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (DataManager.isCabInActiveBooking(selectedCabId)) {
            JOptionPane.showMessageDialog(this,
                    "This cab is assigned to an active booking and cannot be deleted.\nComplete or cancel the booking first.",
                    "Cab In Use", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete cab #" + selectedCabId + "?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            int index = DataManager.findCabIndexById(selectedCabId);
            if (index >= 0) {
                DataManager.deleteCab(index);
                persistAndNotify("Deleted cab #" + selectedCabId + ".");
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
        selectedCabId = -1;
        idField.setText(String.valueOf(DataManager.generateNextCabId()));
        cabNumberField.setText("");
        cabTypeBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
        refreshDriverDropdown();
        driverBox.setSelectedIndex(0);
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UITheme.applyLookAndFeel();
            DataManager.initialize();
            new CabManagementFrame();
        });
    }
}
