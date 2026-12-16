import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.*;

public class ProductManagement extends JFrame {

    private final Color NAVY = new Color(24, 35, 58);
    private final Color BLUE = new Color(55, 115, 230);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color GREEN = new Color(20, 160, 130);
    private final Color RED = new Color(220, 75, 75);

    private JTable productTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField nameField;
    private JTextField priceField;
    private JTextField quantityField;
    private JTextField reorderField;
    private JTextField searchField;

    private JComboBox<LookupItem> categoryCombo;
    private JComboBox<LookupItem> supplierCombo;

    private int selectedProductId = -1;

    public ProductManagement() {

        setTitle("Inventory Control System - Product Management");
        setSize(1250, 780);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        loadDropdowns();
        loadProducts();
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(
            BorderFactory.createEmptyBorder(22, 30, 22, 30)
        );

        JLabel title = new JLabel("Product Management");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
            "Manage your inventory products and stock details"
        );
        subtitle.setForeground(new Color(205, 215, 230));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(
            new BoxLayout(textPanel, BoxLayout.Y_AXIS)
        );

        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(6));
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);

        return header;
    }

    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(BACKGROUND);
        main.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        JPanel formPanel = createFormPanel();
        JPanel tablePanel = createTablePanel();

        main.add(formPanel, BorderLayout.NORTH);
        main.add(tablePanel, BorderLayout.CENTER);

        return main;
    }

    private JPanel createFormPanel() {

        JPanel panel = new JPanel(new BorderLayout(15, 18));
        panel.setBackground(Color.WHITE);
        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(230, 234, 240)
                ),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)
            )
        );

        JLabel heading = new JLabel("Product Details");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setForeground(NAVY);

        JPanel fields = new JPanel(new GridLayout(2, 4, 15, 15));
        fields.setOpaque(false);

        nameField = createTextField();
        priceField = createTextField();
        quantityField = createTextField();
        reorderField = createTextField();

        categoryCombo = new JComboBox<>();
        supplierCombo = new JComboBox<>();

        styleCombo(categoryCombo);
        styleCombo(supplierCombo);

        fields.add(createField("Product Name", nameField));
        fields.add(createField("Category", categoryCombo));
        fields.add(createField("Supplier", supplierCombo));
        fields.add(createField("Unit Price (₹)", priceField));

        fields.add(createField("Quantity", quantityField));
        fields.add(createField("Reorder Level", reorderField));

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 0)
        );
        buttonPanel.setOpaque(false);

        JButton addButton = createButton("Add Product", GREEN);
        JButton updateButton = createButton("Update", BLUE);
        JButton deleteButton = createButton("Delete", RED);
        JButton clearButton = createButton(
            "Clear", new Color(105, 115, 130)
        );

        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        clearButton.addActionListener(e -> clearForm());

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        JPanel lower = new JPanel(new BorderLayout(0, 15));
        lower.setOpaque(false);
        lower.add(fields, BorderLayout.CENTER);
        lower.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(lower, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(230, 234, 240)
                ),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            )
        );

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel heading = new JLabel("All Products");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setForeground(NAVY);

        searchField = new JTextField(22);
        searchField.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );
        searchField.setPreferredSize(new Dimension(230, 35));
        searchField.setToolTipText("Search products by name");

        searchField.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {

                private void filter() {
                    String text = searchField.getText().trim();

                    if (sorter != null) {
                        sorter.setRowFilter(
                            text.isEmpty()
                                ? null
                                : RowFilter.regexFilter(
                                    "(?i)" + java.util.regex.Pattern.quote(text),
                                    1
                                )
                        );
                    }
                }

                public void insertUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filter();
                }

                public void removeUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filter();
                }

                public void changedUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filter();
                }
            }
        );

        top.add(heading, BorderLayout.WEST);
        top.add(searchField, BorderLayout.EAST);

        String[] columns = {
            "Product ID",
            "Product Name",
            "Category",
            "Supplier",
            "Unit Price (₹)",
            "Quantity",
            "Reorder Level"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        productTable.setRowHeight(35);
        productTable.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );
        productTable.setForeground(NAVY);
        productTable.setSelectionBackground(
            new Color(225, 237, 255)
        );
        productTable.setSelectionForeground(NAVY);
        productTable.setGridColor(
            new Color(235, 238, 243)
        );
        productTable.setAutoCreateRowSorter(true);

        sorter = new TableRowSorter<>(tableModel);
        productTable.setRowSorter(sorter);

        productTable.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );
        productTable.getTableHeader().setBackground(
            new Color(241, 244, 249)
        );
        productTable.getTableHeader().setForeground(NAVY);
        productTable.getTableHeader().setPreferredSize(
            new Dimension(0, 38)
        );

        productTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && productTable.getSelectedRow() != -1) {

                int row = productTable.convertRowIndexToModel(
                    productTable.getSelectedRow()
                );

                selectedProductId =
                    Integer.parseInt(
                        tableModel.getValueAt(row, 0).toString()
                    );

                nameField.setText(
                    tableModel.getValueAt(row, 1).toString()
                );

                selectComboItem(
                    categoryCombo,
                    tableModel.getValueAt(row, 2).toString()
                );

                selectComboItem(
                    supplierCombo,
                    tableModel.getValueAt(row, 3).toString()
                );

                priceField.setText(
                    tableModel.getValueAt(row, 4).toString()
                );

                quantityField.setText(
                    tableModel.getValueAt(row, 5).toString()
                );

                reorderField.setText(
                    tableModel.getValueAt(row, 6).toString()
                );
            }
        });

        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(
            BorderFactory.createLineBorder(
                new Color(235, 238, 243)
            )
        );

        panel.add(top, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JTextField createTextField() {

        JTextField field = new JTextField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(150, 34));

        return field;
    }

    private JPanel createField(String label, JComponent component) {

        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setOpaque(false);

        JLabel title = new JLabel(label);
        title.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );
        title.setForeground(NAVY);

        panel.add(title, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);

        return panel;
    }

    private void styleCombo(JComboBox<LookupItem> combo) {

        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setPreferredSize(new Dimension(150, 34));
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );
        button.setFocusPainted(false);
        button.setBorder(
            BorderFactory.createEmptyBorder(10, 17, 10, 17)
        );
        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private void loadDropdowns() {

        categoryCombo.removeAllItems();
        supplierCombo.removeAllItems();

        try (Connection con = DBConnection.getConnection()) {

            String categorySQL =
                "SELECT CATEGORY_ID, CATEGORY_NAME " +
                "FROM CATEGORIES ORDER BY CATEGORY_NAME";

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(categorySQL)) {

                while (rs.next()) {
                    categoryCombo.addItem(
                        new LookupItem(
                            rs.getInt(1),
                            rs.getString(2)
                        )
                    );
                }
            }

            String supplierSQL =
                "SELECT SUPPLIER_ID, SUPPLIER_NAME " +
                "FROM SUPPLIERS ORDER BY SUPPLIER_NAME";

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(supplierSQL)) {

                while (rs.next()) {
                    supplierCombo.addItem(
                        new LookupItem(
                            rs.getInt(1),
                            rs.getString(2)
                        )
                    );
                }
            }

        } catch (SQLException e) {
            showError("Unable to load categories and suppliers.", e);
        }
    }

    private void loadProducts() {

        tableModel.setRowCount(0);

        String sql =
            "SELECT P.PRODUCT_ID, P.PRODUCT_NAME, " +
            "C.CATEGORY_NAME, S.SUPPLIER_NAME, " +
            "P.UNIT_PRICE, P.QUANTITY, P.REORDER_LEVEL " +
            "FROM PRODUCTS P " +
            "LEFT JOIN CATEGORIES C " +
            "ON P.CATEGORY_ID = C.CATEGORY_ID " +
            "LEFT JOIN SUPPLIERS S " +
            "ON P.SUPPLIER_ID = S.SUPPLIER_ID " +
            "ORDER BY P.PRODUCT_ID";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                tableModel.addRow(new Object[] {
                    rs.getInt("PRODUCT_ID"),
                    rs.getString("PRODUCT_NAME"),
                    rs.getString("CATEGORY_NAME"),
                    rs.getString("SUPPLIER_NAME"),
                    rs.getDouble("UNIT_PRICE"),
                    rs.getInt("QUANTITY"),
                    rs.getInt("REORDER_LEVEL")
                });
            }

        } catch (SQLException e) {
            showError("Unable to load products.", e);
        }
    }

    private boolean validateForm() {

        if (nameField.getText().trim().isEmpty()) {
            showMessage("Enter the product name.");
            nameField.requestFocus();
            return false;
        }

        if (categoryCombo.getSelectedItem() == null
                || supplierCombo.getSelectedItem() == null) {
            showMessage("Select a category and supplier.");
            return false;
        }

        try {

            double price = Double.parseDouble(
                priceField.getText().trim()
            );

            int quantity = Integer.parseInt(
                quantityField.getText().trim()
            );

            int reorder = Integer.parseInt(
                reorderField.getText().trim()
            );

            if (!Double.isFinite(price) || price < 0
                    || quantity < 0 || reorder < 0) {
                showMessage(
                    "Price, quantity and reorder level cannot be negative."
                );
                return false;
            }

        } catch (NumberFormatException e) {

            showMessage(
                "Enter valid numeric values for price, quantity and reorder level."
            );
            return false;
        }

        return true;
    }

    private void addProduct() {

        if (!validateForm()) {
            return;
        }

        String sql =
            "INSERT INTO PRODUCTS " +
            "(PRODUCT_ID, PRODUCT_NAME, CATEGORY_ID, SUPPLIER_ID, " +
            "UNIT_PRICE, QUANTITY, REORDER_LEVEL) " +
            "VALUES (PRODUCT_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            LookupItem category =
                (LookupItem) categoryCombo.getSelectedItem();

            LookupItem supplier =
                (LookupItem) supplierCombo.getSelectedItem();

            ps.setString(1, nameField.getText().trim());
            ps.setInt(2, category.id);
            ps.setInt(3, supplier.id);
            ps.setDouble(4, Double.parseDouble(priceField.getText().trim()));
            ps.setInt(5, Integer.parseInt(quantityField.getText().trim()));
            ps.setInt(6, Integer.parseInt(reorderField.getText().trim()));

            ps.executeUpdate();

            showMessage("Product added successfully!");

            clearForm();
            loadProducts();

        } catch (SQLException e) {
            showError("Unable to add product.", e);
        }
    }

    private void updateProduct() {

        if (selectedProductId == -1) {
            showMessage("Select a product from the table first.");
            return;
        }

        if (!validateForm()) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to update this product?",
            "Confirm Update",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
            "UPDATE PRODUCTS SET PRODUCT_NAME = ?, CATEGORY_ID = ?, " +
            "SUPPLIER_ID = ?, UNIT_PRICE = ?, QUANTITY = ?, " +
            "REORDER_LEVEL = ? WHERE PRODUCT_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            LookupItem category =
                (LookupItem) categoryCombo.getSelectedItem();

            LookupItem supplier =
                (LookupItem) supplierCombo.getSelectedItem();

            ps.setString(1, nameField.getText().trim());
            ps.setInt(2, category.id);
            ps.setInt(3, supplier.id);
            ps.setDouble(4, Double.parseDouble(priceField.getText().trim()));
            ps.setInt(5, Integer.parseInt(quantityField.getText().trim()));
            ps.setInt(6, Integer.parseInt(reorderField.getText().trim()));
            ps.setInt(7, selectedProductId);

            ps.executeUpdate();

            showMessage("Product updated successfully!");

            clearForm();
            loadProducts();

        } catch (SQLException e) {
            showError("Unable to update product.", e);
        }
    }

    private void deleteProduct() {

        if (selectedProductId == -1) {
            showMessage("Select a product from the table first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this product?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
            "DELETE FROM PRODUCTS WHERE PRODUCT_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedProductId);
            ps.executeUpdate();

            showMessage("Product deleted successfully!");

            clearForm();
            loadProducts();

        } catch (SQLException e) {

            if (e.getErrorCode() == 2292) {
                showMessage(
                    "This product has stock transaction history and cannot be deleted."
                );
            } else {
                showError("Unable to delete product.", e);
            }
        }
    }

    private void selectComboItem(
        JComboBox<LookupItem> combo,
        String name
    ) {

        for (int i = 0; i < combo.getItemCount(); i++) {

            LookupItem item = combo.getItemAt(i);

            if (item.name.equals(name)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {

        selectedProductId = -1;

        nameField.setText("");
        priceField.setText("");
        quantityField.setText("");
        reorderField.setText("");

        if (categoryCombo.getItemCount() > 0) {
            categoryCombo.setSelectedIndex(0);
        }

        if (supplierCombo.getItemCount() > 0) {
            supplierCombo.setSelectedIndex(0);
        }

        productTable.clearSelection();
    }

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Inventory Control System",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showError(String message, SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            message + "\n" + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    private static class LookupItem {

        int id;
        String name;

        LookupItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ProductManagement().setVisible(true);
        });
    }
}