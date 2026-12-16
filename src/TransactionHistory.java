
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TransactionHistory extends JFrame {

    private final Color BLUE = new Color(45, 110, 220);
    private final Color TEXT = new Color(45, 55, 72);
    private final Color BG = new Color(245, 247, 251);

    private JTextField searchField;
    private JComboBox<String> typeFilter;
    private JTable transactionTable;
    private DefaultTableModel tableModel;

    public TransactionHistory() {
        setTitle("Transaction History");
        setSize(1100, 680);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);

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

        JLabel title = new JLabel("Transaction History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("View and track all inventory stock movements");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JButton refreshButton = new JButton("Refresh");
        styleButton(refreshButton, BLUE);
        refreshButton.addActionListener(e -> applyFilters());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);

        return header;
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(20, 25, 25, 25));

        JPanel tablePanel = new JPanel(new BorderLayout(12, 15));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel tableTitle = new JLabel("Inventory Transactions");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(TEXT);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);

        searchField = new JTextField(16);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setToolTipText("Search by product or remarks");
        searchField.addActionListener(e -> applyFilters());

        typeFilter = new JComboBox<>(new String[]{"All Types", "IN", "OUT"});
        typeFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton searchButton = new JButton("Search");
        styleButton(searchButton, BLUE);
        searchButton.addActionListener(e -> applyFilters());

        JButton clearButton = new JButton("Clear");
        styleButton(clearButton, new Color(110, 120, 135));
        clearButton.addActionListener(e -> {
            searchField.setText("");
            typeFilter.setSelectedIndex(0);
            loadTransactions();
        });

        filterPanel.add(searchField);
        filterPanel.add(typeFilter);
        filterPanel.add(searchButton);
        filterPanel.add(clearButton);

        topPanel.add(tableTitle, BorderLayout.WEST);
        topPanel.add(filterPanel, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new String[]{"Transaction ID", "Product ID", "Product Name",
                        "Type", "Quantity", "Date", "Remarks"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionTable = new JTable(tableModel);
        transactionTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        transactionTable.setRowHeight(32);
        transactionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        transactionTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        transactionTable.getTableHeader().setBackground(new Color(235, 240, 248));

        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        tablePanel.add(topPanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        content.add(tablePanel, BorderLayout.CENTER);

        return content;
    }

    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 15, 9, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void loadTransactions() {
        tableModel.setRowCount(0);

        String sql = """
                SELECT t.TRANSACTION_ID,
                       t.PRODUCT_ID,
                       p.PRODUCT_NAME,
                       t.TRANSACTION_TYPE,
                       t.QUANTITY,
                       TO_CHAR(t.TRANSACTION_DATE, 'DD-MM-YYYY HH:MI AM'),
                       t.REMARKS
                FROM STOCK_TRANSACTIONS t
                JOIN PRODUCTS p ON t.PRODUCT_ID = p.PRODUCT_ID
                ORDER BY t.TRANSACTION_DATE DESC, t.TRANSACTION_ID DESC
                """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                addTransactionRow(rs);
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void applyFilters() {
        tableModel.setRowCount(0);

        String keyword = searchField.getText().trim();
        String selectedType = (String) typeFilter.getSelectedItem();

        StringBuilder sql = new StringBuilder("""
                SELECT t.TRANSACTION_ID,
                       t.PRODUCT_ID,
                       p.PRODUCT_NAME,
                       t.TRANSACTION_TYPE,
                       t.QUANTITY,
                       TO_CHAR(t.TRANSACTION_DATE, 'DD-MM-YYYY HH:MI AM'),
                       t.REMARKS
                FROM STOCK_TRANSACTIONS t
                JOIN PRODUCTS p ON t.PRODUCT_ID = p.PRODUCT_ID
                WHERE 1 = 1
                """);

        if (selectedType != null && !selectedType.equals("All Types")) {
            sql.append(" AND t.TRANSACTION_TYPE = ?");
        }

        if (!keyword.isEmpty()) {
            sql.append("""
                     AND (LOWER(p.PRODUCT_NAME) LIKE LOWER(?)
                     OR LOWER(t.REMARKS) LIKE LOWER(?))
                    """);
        }

        sql.append(" ORDER BY t.TRANSACTION_DATE DESC, t.TRANSACTION_ID DESC");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int index = 1;

            if (selectedType != null && !selectedType.equals("All Types")) {
                ps.setString(index++, selectedType);
            }

            if (!keyword.isEmpty()) {
                String search = "%" + keyword + "%";
                ps.setString(index++, search);
                ps.setString(index, search);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    addTransactionRow(rs);
                }
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void addTransactionRow(ResultSet rs) throws SQLException {
        tableModel.addRow(new Object[]{
                rs.getInt(1),
                rs.getInt(2),
                rs.getString(3),
                rs.getString(4),
                rs.getInt(5),
                rs.getString(6),
                rs.getString(7)
        });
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
        SwingUtilities.invokeLater(TransactionHistory::new);
    }
}