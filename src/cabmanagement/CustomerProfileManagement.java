package cabmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public final class CustomerProfileManagement extends JFrame {

    private static final long serialVersionUID = 2L;
    private static final String[] COLUMN_NAMES = {"Customer ID", "Name", "Phone", "Email"};

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField idField;
    private final JTextField nameField;
    private final JTextField phoneField;
    private final JTextField emailField;
    private final JLabel statusFeedback;
    private final transient Runnable onChange;

    private String selectedCustomerId = null;

    public CustomerProfileManagement() {
        this(null);
    }

    public CustomerProfileManagement(Runnable onChange) {
        this.onChange = onChange;

        setTitle("Customer Profile Management");
        setSize(1060, 600);
        setMinimumSize(new Dimension(840, 480));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        UITheme.styleFrame(this);
        setLayout(new BorderLayout());

        add(UITheme.headerBar("CUSTOMER MANAGEMENT", "Add, update, and remove customer profiles"), BorderLayout.NORTH);

        idField = new JTextField();
        UITheme.styleReadOnlyField(idField);
        idField.setText(DataManager.generateNextCustomerId());

        nameField = new JTextField();
        UITheme.styleField(nameField);

        phoneField = new JTextField();
        UITheme.styleField(phoneField);

        emailField = new JTextField();
        UITheme.styleField(emailField);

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
                selectedCustomerId = (String) tableModel.getValueAt(row, 0);
                idField.setText(selectedCustomerId);
                nameField.setText((String) tableModel.getValueAt(row, 1));
                phoneField.setText((String) tableModel.getValueAt(row, 2));
                emailField.setText((String) tableModel.getValueAt(row, 3));
            }
        });

        JPanel leftPanel = UITheme.createCardPanel();
        leftPanel.setBorder(UITheme.titledSectionBorder("Customer Details"));
        leftPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(leftPanel, gbc, 0, "Customer ID:", idField);
        addRow(leftPanel, gbc, 1, "Full Name:", nameField);
        addRow(leftPanel, gbc, 2, "Phone (10 digits):", phoneField);
        addRow(leftPanel, gbc, 3, "Email Address:", emailField);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonPanel.setBackground(UITheme.SURFACE);

        JButton addButton = UITheme.accentButton("Add Customer");
        JButton updateButton = UITheme.primaryButton("Update");
        JButton deleteButton = UITheme.dangerButton("Delete");
        JButton clearButton = UITheme.ghostButton("Clear Form");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(16, 6, 8, 6);
        leftPanel.add(buttonPanel, gbc);

        JPanel footerRow = new JPanel(new BorderLayout());
        footerRow.setBackground(UITheme.SURFACE);
        JButton backButton = UITheme.ghostButton("Back");
        footerRow.add(statusFeedback, BorderLayout.WEST);
        footerRow.add(backButton, BorderLayout.EAST);

        gbc.gridy = 5;
        gbc.insets = new Insets(8, 6, 0, 6);
        leftPanel.add(footerRow, gbc);

        gbc.gridy = 6;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JPanel spacer = new JPanel();
        spacer.setBackground(UITheme.SURFACE);
        leftPanel.add(spacer, gbc);

        JScrollPane tableScroll = UITheme.styleScrollPane(table, "Customer Records");

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, tableScroll);
        splitPane.setDividerLocation(400);
        splitPane.setResizeWeight(0.36);
        splitPane.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));
        splitPane.setBackground(UITheme.BACKGROUND);

        add(splitPane, BorderLayout.CENTER);

        addButton.addActionListener(e -> addCustomer());
        updateButton.addActionListener(e -> updateCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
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
        for (Customer c : DataManager.getCustomers()) {
            tableModel.addRow(new String[]{
                    c.getCustomerId(), c.getName(), c.getPhone(), c.getEmail()
            });
        }
    }

    private boolean validateForm(String excludeId) {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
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
        if (DataManager.hasDuplicateCustomerEmailOrPhone(email, phone, excludeId)) {
            JOptionPane.showMessageDialog(this, "A customer with this phone or email already exists.",
                    "Duplicate Record", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void addCustomer() {
        if (!validateForm(null)) {
            return;
        }

        String id = DataManager.generateNextCustomerId();
        Customer customer = new Customer(
                id,
                nameField.getText().trim(),
                phoneField.getText().trim(),
                emailField.getText().trim().toLowerCase()
        );
        DataManager.addCustomer(customer);
        persistAndNotify("Added customer " + id + ".");
        refreshTable();
        clearFields();
    }

    private void updateCustomer() {
        if (selectedCustomerId == null) {
            JOptionPane.showMessageDialog(this, "Please select a customer to update.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateForm(selectedCustomerId)) {
            return;
        }

        int index = DataManager.findCustomerIndexById(selectedCustomerId);
        if (index < 0) {
            return;
        }

        Customer updated = new Customer(
                selectedCustomerId,
                nameField.getText().trim(),
                phoneField.getText().trim(),
                emailField.getText().trim().toLowerCase()
        );
        DataManager.updateCustomer(index, updated);
        persistAndNotify("Updated customer " + selectedCustomerId + ".");
        refreshTable();
        clearFields();
    }

    private void deleteCustomer() {
        if (selectedCustomerId == null) {
            JOptionPane.showMessageDialog(this, "Please select a customer to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (DataManager.isCustomerInActiveBooking(selectedCustomerId)) {
            JOptionPane.showMessageDialog(this,
                    "This customer has an active booking and cannot be deleted.\nComplete or cancel the booking first.",
                    "Customer In Use", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete customer " + selectedCustomerId + "?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            int index = DataManager.findCustomerIndexById(selectedCustomerId);
            if (index >= 0) {
                DataManager.deleteCustomer(index);
                persistAndNotify("Deleted customer " + selectedCustomerId + ".");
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
        selectedCustomerId = null;
        idField.setText(DataManager.generateNextCustomerId());
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UITheme.applyLookAndFeel();
            DataManager.initialize();
            new CustomerProfileManagement();
        });
    }
}
