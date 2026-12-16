
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class InventoryControlSystem extends JFrame {

    private final Color NAVY = new Color(20, 32, 55);
    private final Color BLUE = new Color(45, 110, 220);
    private final Color BG = new Color(245, 247, 251);
    private final Color TEXT = new Color(45, 55, 72);

    private JLabel totalProducts;
    private JLabel totalStock;
    private JLabel lowStock;
    private JLabel inventoryValue;
    private DefaultTableModel transactionModel;

    public InventoryControlSystem() {
        setTitle("Inventory Control System");
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createDashboard(), BorderLayout.CENTER);

        loadDashboardData();
        setVisible(true);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel title = new JLabel("INVENTORY");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));

        JLabel subtitle = new JLabel("MANAGEMENT SYSTEM");
        subtitle.setForeground(new Color(165, 180, 205));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(40));

        addMenuButton(sidebar, "Dashboard", this::refreshDashboard);
        addMenuButton(sidebar, "Products", this::openProducts);
        addMenuButton(sidebar, "Categories", this::openCategories);
        addMenuButton(sidebar, "Suppliers", this::openSuppliers);
        addMenuButton(sidebar, "Stock In / Out", this::openStockManagement);
        addMenuButton(sidebar, "Transactions", this::openTransactions);
        addMenuButton(sidebar, "Low Stock Reports", this::openLowStockReports);

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("Inventory Control System");
        footer.setForeground(new Color(165, 180, 205));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sidebar.add(footer);

        return sidebar;
    }

    private void addMenuButton(JPanel sidebar, String name, Runnable action) {
        JButton button = new JButton(name);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(NAVY);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setBorder(new EmptyBorder(10, 15, 10, 10));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(false);

        button.addActionListener(e -> action.run());

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(new Color(43, 60, 90));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(NAVY);
            }
        });

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(7));
    }

    private JPanel createDashboard() {
        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(TEXT);

        JLabel description = new JLabel("Overview of your inventory");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(Color.GRAY);

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(description);

        JButton refresh = new JButton("Refresh");
        refresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        refresh.setForeground(Color.WHITE);
        refresh.setBackground(BLUE);
        refresh.setFocusPainted(false);
        refresh.setBorder(new EmptyBorder(10, 20, 10, 20));
        refresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refresh.addActionListener(e -> refreshDashboard());

        header.add(heading, BorderLayout.WEST);
        header.add(refresh, BorderLayout.EAST);

        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 15));
        cards.setOpaque(false);

        totalProducts = new JLabel("0");
        totalStock = new JLabel("0");
        lowStock = new JLabel("0");
        inventoryValue = new JLabel("₹0.00");

        cards.add(createCard("Total Products", totalProducts,
                new Color(45, 110, 220)));
        cards.add(createCard("Total Stock", totalStock,
                new Color(20, 155, 125)));
        cards.add(createCard("Low Stock Items", lowStock,
                new Color(220, 145, 45)));
        cards.add(createCard("Inventory Value", inventoryValue,
                new Color(130, 90, 190)));

        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setOpaque(false);

        JLabel recentTitle = new JLabel("Recent Stock Transactions");
        recentTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        recentTitle.setForeground(TEXT);

        transactionModel = new DefaultTableModel(
                new String[]{"Transaction ID", "Product", "Type",
                        "Quantity", "Date", "Remarks"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(transactionModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(32);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(235, 240, 248));
        table.setSelectionBackground(new Color(220, 232, 250));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel tablePanel = new JPanel(new BorderLayout(10, 15));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        tablePanel.add(recentTitle, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        center.add(cards, BorderLayout.NORTH);
        center.add(tablePanel, BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);

        return main;
    }

    private JPanel createCard(String heading, JLabel value, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(20, 18, 20, 18));

        JLabel title = new JLabel(heading);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        title.setForeground(Color.GRAY);

        value.setFont(new Font("Segoe UI", Font.BOLD, 25));
        value.setForeground(accent);

        card.add(title);
        card.add(Box.createVerticalStrut(15));
        card.add(value);

        return card;
    }

    private void loadDashboardData() {
        String sql = """
                SELECT COUNT(*),
                       NVL(SUM(QUANTITY), 0),
                       NVL(SUM(CASE WHEN QUANTITY <= REORDER_LEVEL
                           THEN 1 ELSE 0 END), 0),
                       NVL(SUM(UNIT_PRICE * QUANTITY), 0)
                FROM PRODUCTS
                """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                totalProducts.setText(String.valueOf(rs.getInt(1)));
                totalStock.setText(String.valueOf(rs.getInt(2)));
                lowStock.setText(String.valueOf(rs.getInt(3)));
                inventoryValue.setText(String.format("₹%,.2f", rs.getDouble(4)));
            }

            loadRecentTransactions(con);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load dashboard data:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadRecentTransactions(Connection con) throws SQLException {
        transactionModel.setRowCount(0);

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
                WHERE ROWNUM <= 5
                """;

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                transactionModel.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getInt(4),
                        rs.getString(5),
                        rs.getString(6)
                });
            }
        }
    }

    private void refreshDashboard() {
        loadDashboardData();
    }

    private void openProducts() {
        new ProductManagement().setVisible(true);
    }

    private void openCategories() {
        new CategoryManagement().setVisible(true);
    }

    private void openSuppliers() {
        new SupplierManagement().setVisible(true);
    }

    private void openStockManagement() {
        new StockManagement().setVisible(true);
    }

    private void openTransactions() {
        new TransactionHistory().setVisible(true);
    }

    private void openLowStockReports() {
        new LowStockReports().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(InventoryControlSystem::new);
    }
}