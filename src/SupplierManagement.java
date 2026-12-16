
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SupplierManagement extends JFrame {

    private final Color BLUE = new Color(45, 110, 220);
    private final Color TEXT = new Color(45, 55, 72);
    private final Color BG = new Color(245, 247, 251);

    private JTextField nameField;
    private JTextField contactField;
    private JTextField emailField;
    private JTextField addressField;
    private JTextField searchField;

    private JTable supplierTable;
    private DefaultTableModel tableModel;
    private int selectedSupplierId = -1;

    public SupplierManagement() {
        setTitle("Supplier Management");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);

        loadSuppliers();
        setVisible(true);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(22, 30, 22, 30));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Supplier Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Manage supplier information and contact details");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JButton refreshButton = new JButton("Refresh");
        styleButton(refreshButton, BLUE);
        refreshButton.addActionListener(e -> loadSuppliers());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);

        return header;
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(18, 18));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(20, 25, 25, 25));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField(18);
        contactField = new JTextField(18);
        emailField = new JTextField(18);
        addressField = new JTextField(18);

        addFormField(formPanel, gbc, "Supplier Name", nameField, 0, 0);
        addFormField(formPanel, gbc, "Contact Number", contactField, 1, 0);
        addFormField(formPanel, gbc, "Email Address", emailField, 0, 1);
        addFormField(formPanel, gbc, "Address", addressField, 1, 1);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttons.setOpaque(false);

        JButton addButton = new JButton("Add Supplier");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        styleButton(addButton, BLUE);
        styleButton(updateButton, new Color(20, 155, 125));
        styleButton(deleteButton, new Color(210, 65, 65));
        styleButton(clearButton, new Color(110, 120, 135));

        addButton.addActionListener(e -> addSupplier());
        updateButton.addActionListener(e -> updateSupplier());
        deleteButton.addActionListener(e -> deleteSupplier());
        clearButton.addActionListener(e -> clearForm());

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        formPanel.add(buttons, gbc);

        JPanel tablePanel = new JPanel(new BorderLayout(12, 15));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);

        JLabel tableTitle = new JLabel("Supplier Records");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(TEXT);

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setToolTipText("Search suppliers");
        searchField.addActionListener(e -> searchSuppliers());

        JButton searchButton = new JButton("Search");
        styleButton(searchButton, BLUE);
        searchButton.addActionListener(e -> searchSuppliers());

        JButton showAllButton = new JButton("Show All");
        styleButton(showAllButton, new Color(110, 120, 135));
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            loadSuppliers();
        });

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        tableHeader.add(tableTitle, BorderLayout.WEST);
        tableHeader.add(searchPanel, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new String[]{"Supplier ID", "Supplier Name", "Contact Number", "Email", "Address"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        supplierTable = new JTable(tableModel);
        supplierTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        supplierTable.setRowHeight(32);
        supplierTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        supplierTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        supplierTable.getTableHeader().setBackground(new Color(235, 240, 248));
        supplierTable.setSelectionBackground(new Color(220, 232, 250));

        supplierTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        JScrollPane scrollPane = new JScrollPane(supplierTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        tablePanel.add(tableHeader, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        content.add(formPanel, BorderLayout.NORTH);
        content.add(tablePanel, BorderLayout.CENTER);

        return content;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc,
                              String label, JTextField field, int x, int y) {
        JPanel fieldPanel = new JPanel(new BorderLayout(5, 6));
        fieldPanel.setOpaque(false);

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fieldLabel.setForeground(TEXT);

        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        fieldPanel.add(fieldLabel, BorderLayout.NORTH);
        fieldPanel.add(field, BorderLayout.CENTER);

        gbc.gridx = x;
        gbc.gridy = y;
        gbc.gridwidth = 1;
        panel.add(fieldPanel, gbc);
    }

    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 15, 9, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void addSupplier() {
        String name = nameField.getText().trim();
        String contact = contactField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressField.getText().trim();

        if (name.isEmpty()) {
            showError("Supplier name is required.");
            return;
        }

        if (!contact.isEmpty() && !contact.matches("[0-9+() -]{7,15}")) {
            showError("Enter a valid contact number.");
            return;
        }

        if (!email.isEmpty() &&
                !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            showError("Enter a valid email address.");
            return;
        }

        String sql = """
                INSERT INTO SUPPLIERS
                (SUPPLIER_ID, SUPPLIER_NAME, CONTACT_NUMBER, EMAIL, ADDRESS)
                VALUES (SUPPLIER_SEQ.NEXTVAL, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, contact.isEmpty() ? null : contact);
            ps.setString(3, email.isEmpty() ? null : email);
            ps.setString(4, address.isEmpty() ? null : address);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Supplier added successfully!");
            clearForm();
            loadSuppliers();

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void updateSupplier() {
        if (selectedSupplierId == -1) {
            showError("Select a supplier from the table first.");
            return;
        }

        String name = nameField.getText().trim();
        String contact = contactField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressField.getText().trim();

        if (name.isEmpty()) {
            showError("Supplier name is required.");
            return;
        }

        if (!contact.isEmpty() && !contact.matches("[0-9+() -]{7,15}")) {
            showError("Enter a valid contact number.");
            return;
        }

        if (!email.isEmpty() &&
                !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            showError("Enter a valid email address.");
            return;
        }

        String sql = """
                UPDATE SUPPLIERS
                SET SUPPLIER_NAME = ?, CONTACT_NUMBER = ?, EMAIL = ?, ADDRESS = ?
                WHERE SUPPLIER_ID = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, contact.isEmpty() ? null : contact);
            ps.setString(3, email.isEmpty() ? null : email);
            ps.setString(4, address.isEmpty() ? null : address);
            ps.setInt(5, selectedSupplierId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Supplier updated successfully!");
            clearForm();
            loadSuppliers();

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void deleteSupplier() {
        if (selectedSupplierId == -1) {
            showError("Select a supplier from the table first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this supplier?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM SUPPLIERS WHERE SUPPLIER_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedSupplierId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Supplier deleted successfully!");
            clearForm();
            loadSuppliers();

        } catch (SQLException e) {
            if (e.getErrorCode() == 2292) {
                showError("This supplier is linked to existing products and cannot be deleted.");
            } else {
                showDatabaseError(e);
            }
        }
    }

    private void loadSuppliers() {
        tableModel.setRowCount(0);

        String sql = """
                SELECT SUPPLIER_ID, SUPPLIER_NAME, CONTACT_NUMBER, EMAIL, ADDRESS
                FROM SUPPLIERS
                ORDER BY SUPPLIER_ID
                """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("SUPPLIER_ID"),
                        rs.getString("SUPPLIER_NAME"),
                        rs.getString("CONTACT_NUMBER"),
                        rs.getString("EMAIL"),
                        rs.getString("ADDRESS")
                });
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void searchSuppliers() {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadSuppliers();
            return;
        }

        tableModel.setRowCount(0);

        String sql = """
                SELECT SUPPLIER_ID, SUPPLIER_NAME, CONTACT_NUMBER, EMAIL, ADDRESS
                FROM SUPPLIERS
                WHERE LOWER(SUPPLIER_NAME) LIKE LOWER(?)
                   OR LOWER(CONTACT_NUMBER) LIKE LOWER(?)
                   OR LOWER(EMAIL) LIKE LOWER(?)
                   OR LOWER(ADDRESS) LIKE LOWER(?)
                ORDER BY SUPPLIER_ID
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            for (int i = 1; i <= 4; i++) {
                ps.setString(i, search);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                            rs.getInt("SUPPLIER_ID"),
                            rs.getString("SUPPLIER_NAME"),
                            rs.getString("CONTACT_NUMBER"),
                            rs.getString("EMAIL"),
                            rs.getString("ADDRESS")
                    });
                }
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void fillFormFromSelection() {
        int row = supplierTable.getSelectedRow();

        if (row == -1) {
            return;
        }

        selectedSupplierId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString());

        nameField.setText(valueAt(row, 1));
        contactField.setText(valueAt(row, 2));
        emailField.setText(valueAt(row, 3));
        addressField.setText(valueAt(row, 4));
    }

    private String valueAt(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void clearForm() {
        nameField.setText("");
        contactField.setText("");
        emailField.setText("");
        addressField.setText("");
        selectedSupplierId = -1;
        supplierTable.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Validation", JOptionPane.WARNING_MESSAGE);
    }

    private void showDatabaseError(SQLException e) {
        JOptionPane.showMessageDialog(
                this,
                "Database error:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SupplierManagement::new);
    }
}