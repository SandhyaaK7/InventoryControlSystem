
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class StockManagement extends JFrame {

    private final Color BLUE = new Color(45, 110, 220);
    private final Color TEXT = new Color(45, 55, 72);
    private final Color BG = new Color(245, 247, 251);

    private JComboBox<ProductItem> productBox;
    private JComboBox<String> typeBox;
    private JTextField quantityField;
    private JTextField remarksField;

    private JLabel availableStockLabel;
    private DefaultTableModel tableModel;
    private JTable transactionTable;

    public StockManagement() {
        setTitle("Stock In / Out Management");
        setSize(1050, 680);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);

        loadProducts();
        loadTransactions();
        setVisible(true);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(22, 30, 22, 30));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Stock In / Out");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Manage incoming and outgoing inventory");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JButton refreshButton = new JButton("Refresh");
        styleButton(refreshButton, BLUE);
        refreshButton.addActionListener(e -> refreshData());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);

        return header;
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(18, 18));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(20, 25, 25, 25));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(22, 22, 22, 22));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(9, 10, 9, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        productBox = new JComboBox<>();
        productBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        productBox.addActionListener(e -> updateAvailableStock());

        typeBox = new JComboBox<>(new String[]{"IN", "OUT"});
        typeBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        quantityField = new JTextField(18);
        remarksField = new JTextField(18);

        availableStockLabel = new JLabel("Available stock: 0");
        availableStockLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        availableStockLabel.setForeground(BLUE);

        addField(form, gbc, "Select Product", productBox, 0, 0);
        addField(form, gbc, "Transaction Type", typeBox, 1, 0);
        addField(form, gbc, "Quantity", quantityField, 0, 1);
        addField(form, gbc, "Remarks", remarksField, 1, 1);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        form.add(availableStockLabel, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttons.setOpaque(false);

        JButton submitButton = new JButton("Record Transaction");
        JButton clearButton = new JButton("Clear");

        styleButton(submitButton, BLUE);
        styleButton(clearButton, new Color(110, 120, 135));

        submitButton.addActionListener(e -> recordTransaction());
        clearButton.addActionListener(e -> clearForm());

        buttons.add(submitButton);
        buttons.add(clearButton);

        gbc.gridy = 3;
        form.add(buttons, gbc);

        JPanel tablePanel = new JPanel(new BorderLayout(10, 15));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel tableTitle = new JLabel("Recent Stock Transactions");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(TEXT);

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Product", "Type", "Quantity", "Date", "Remarks"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionTable = new JTable(tableModel);
        transactionTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        transactionTable.setRowHeight(30);
        transactionTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        transactionTable.getTableHeader().setBackground(new Color(235, 240, 248));

        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        tablePanel.add(tableTitle, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        content.add(form, BorderLayout.NORTH);
        content.add(tablePanel, BorderLayout.CENTER);

        return content;
    }

    private void addField(JPanel panel, GridBagConstraints gbc,
                          String label, JComponent field, int x, int y) {
        JPanel fieldPanel = new JPanel(new BorderLayout(5, 6));
        fieldPanel.setOpaque(false);

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fieldLabel.setForeground(TEXT);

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

    private void loadProducts() {
        productBox.removeAllItems();

        String sql = """
                SELECT PRODUCT_ID, PRODUCT_NAME, QUANTITY
                FROM PRODUCTS
                ORDER BY PRODUCT_NAME
                """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                productBox.addItem(new ProductItem(
                        rs.getInt("PRODUCT_ID"),
                        rs.getString("PRODUCT_NAME"),
                        rs.getInt("QUANTITY")
                ));
            }

            updateAvailableStock();

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void updateAvailableStock() {
        ProductItem item = (ProductItem) productBox.getSelectedItem();

        if (item == null) {
            availableStockLabel.setText("Available stock: 0");
            return;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT QUANTITY FROM PRODUCTS WHERE PRODUCT_ID = ?")) {

            ps.setInt(1, item.id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    availableStockLabel.setText(
                            "Available stock: " + rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            availableStockLabel.setText("Unable to retrieve stock");
        }
    }

    private void recordTransaction() {
        ProductItem product = (ProductItem) productBox.getSelectedItem();

        if (product == null) {
            showError("Please select a product.");
            return;
        }

        int quantity;

        try {
            quantity = Integer.parseInt(quantityField.getText().trim());

            if (quantity <= 0) {
                showError("Quantity must be greater than zero.");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Enter a valid whole number for quantity.");
            return;
        }

        String type = (String) typeBox.getSelectedItem();
        String remarks = remarksField.getText().trim();

        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            int available;

            String lockSql = """
                    SELECT QUANTITY
                    FROM PRODUCTS
                    WHERE PRODUCT_ID = ?
                    FOR UPDATE
                    """;

            try (PreparedStatement ps = con.prepareStatement(lockSql)) {
                ps.setInt(1, product.id);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Selected product no longer exists.");
                    }

                    available = rs.getInt(1);
                }
            }

            if ("OUT".equals(type) && quantity > available) {
                con.rollback();
                showError("Insufficient stock! Available quantity: " + available);
                return;
            }

            String updateSql = """
                    UPDATE PRODUCTS
                    SET QUANTITY = QUANTITY + ?
                    WHERE PRODUCT_ID = ?
                    """;

            int change = "IN".equals(type) ? quantity : -quantity;

            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setInt(1, change);
                ps.setInt(2, product.id);
                ps.executeUpdate();
            }

            String insertSql = """
                    INSERT INTO STOCK_TRANSACTIONS
                    (TRANSACTION_ID, PRODUCT_ID, TRANSACTION_TYPE,
                     QUANTITY, TRANSACTION_DATE, REMARKS)
                    VALUES (TRANSACTION_SEQ.NEXTVAL, ?, ?, ?, SYSDATE, ?)
                    """;

            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setInt(1, product.id);
                ps.setString(2, type);
                ps.setInt(3, quantity);
                ps.setString(4, remarks.isEmpty() ? null : remarks);
                ps.executeUpdate();
            }

            con.commit();

            JOptionPane.showMessageDialog(
                    this, "Stock transaction recorded successfully!");

            clearForm();
            loadProducts();
            loadTransactions();

        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ignored) {
                }
            }

            showDatabaseError(e);

        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    private void loadTransactions() {
        tableModel.setRowCount(0);

        String sql = """
                SELECT * FROM (
                    SELECT t.TRANSACTION_ID,
                           p.PRODUCT_NAME,
                           t.TRANSACTION_TYPE,
                           t.QUANTITY,
                           TO_CHAR(t.TRANSACTION_DATE, 'DD-MM-YYYY'),
                           t.REMARKS
                    FROM STOCK_TRANSACTIONS t
                    JOIN PRODUCTS p ON t.PRODUCT_ID = p.PRODUCT_ID
                    ORDER BY t.TRANSACTION_DATE DESC, t.TRANSACTION_ID DESC
                )
                WHERE ROWNUM <= 15
                """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getInt(4),
                        rs.getString(5),
                        rs.getString(6)
                });
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void refreshData() {
        loadProducts();
        loadTransactions();
    }

    private void clearForm() {
        quantityField.setText("");
        remarksField.setText("");
        typeBox.setSelectedIndex(0);
        updateAvailableStock();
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
                JOptionPane.ERROR_MESSAGE);
    }

    private static class ProductItem {
        private final int id;
        private final String name;
        private final int quantity;

        ProductItem(int id, String name, int quantity) {
            this.id = id;
            this.name = name;
            this.quantity = quantity;
        }

        @Override
        public String toString() {
            return name + " (ID: " + id + ")";
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StockManagement::new);
    }
}