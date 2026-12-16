
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class LowStockReports extends JFrame {

    private final Color BLUE = new Color(45, 110, 220);
    private final Color TEXT = new Color(45, 55, 72);
    private final Color BG = new Color(245, 247, 251);

    private JLabel lowStockCount;
    private JLabel shortageCount;
    private JLabel estimatedCost;

    private JTable reportTable;
    private DefaultTableModel tableModel;

    public LowStockReports() {
        setTitle("Low Stock Reports");
        setSize(1100, 680);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);

        loadReport();
        setVisible(true);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(22, 30, 22, 30));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Low Stock Reports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Monitor products that require restocking");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JButton refreshButton = new JButton("Refresh");
        styleButton(refreshButton, BLUE);
        refreshButton.addActionListener(e -> loadReport());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);

        return header;
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(18, 18));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(20, 25, 25, 25));

        JPanel cards = new JPanel(new GridLayout(1, 3, 15, 15));
        cards.setOpaque(false);

        lowStockCount = new JLabel("0");
        shortageCount = new JLabel("0");
        estimatedCost = new JLabel("₹0.00");

        cards.add(createCard("Low Stock Products", lowStockCount,
                new Color(220, 145, 45)));
        cards.add(createCard("Total Units to Reorder", shortageCount,
                new Color(210, 65, 65)));
        cards.add(createCard("Estimated Restocking Cost", estimatedCost,
                new Color(45, 110, 220)));

        JPanel tablePanel = new JPanel(new BorderLayout(10, 15));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel tableTitle = new JLabel("Products Requiring Restock");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(TEXT);

        tableModel = new DefaultTableModel(
                new String[]{"Product ID", "Product Name", "Category",
                        "Supplier", "Available Stock", "Reorder Level",
                        "Shortage", "Unit Price", "Restocking Cost"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reportTable = new JTable(tableModel);
        reportTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        reportTable.setRowHeight(32);
        reportTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        reportTable.getTableHeader().setBackground(new Color(235, 240, 248));

        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        tablePanel.add(tableTitle, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        content.add(cards, BorderLayout.NORTH);
        content.add(tablePanel, BorderLayout.CENTER);

        return content;
    }

    private JPanel createCard(String heading, JLabel value, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(20, 18, 20, 18));

        JLabel title = new JLabel(heading);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        title.setForeground(Color.GRAY);

        value.setFont(new Font("Segoe UI", Font.BOLD, 24));
        value.setForeground(accent);

        card.add(title);
        card.add(Box.createVerticalStrut(15));
        card.add(value);

        return card;
    }

    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 15, 9, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void loadReport() {
        tableModel.setRowCount(0);

        int productCount = 0;
        int totalShortage = 0;
        double totalCost = 0;

        String sql = """
                SELECT p.PRODUCT_ID,
                       p.PRODUCT_NAME,
                       c.CATEGORY_NAME,
                       s.SUPPLIER_NAME,
                       p.QUANTITY,
                       p.REORDER_LEVEL,
                       (p.REORDER_LEVEL - p.QUANTITY) AS SHORTAGE,
                       p.UNIT_PRICE,
                       (p.REORDER_LEVEL - p.QUANTITY) * p.UNIT_PRICE
                           AS RESTOCKING_COST
                FROM PRODUCTS p
                LEFT JOIN CATEGORIES c
                    ON p.CATEGORY_ID = c.CATEGORY_ID
                LEFT JOIN SUPPLIERS s
                    ON p.SUPPLIER_ID = s.SUPPLIER_ID
                WHERE p.QUANTITY <= p.REORDER_LEVEL
                ORDER BY SHORTAGE DESC, p.PRODUCT_NAME
                """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int shortage = rs.getInt("SHORTAGE");
                double cost = rs.getDouble("RESTOCKING_COST");

                productCount++;
                totalShortage += shortage;
                totalCost += cost;

                tableModel.addRow(new Object[]{
                        rs.getInt("PRODUCT_ID"),
                        rs.getString("PRODUCT_NAME"),
                        rs.getString("CATEGORY_NAME"),
                        rs.getString("SUPPLIER_NAME"),
                        rs.getInt("QUANTITY"),
                        rs.getInt("REORDER_LEVEL"),
                        shortage,
                        String.format("₹%,.2f", rs.getDouble("UNIT_PRICE")),
                        String.format("₹%,.2f", cost)
                });
            }

            lowStockCount.setText(String.valueOf(productCount));
            shortageCount.setText(String.valueOf(totalShortage));
            estimatedCost.setText(String.format("₹%,.2f", totalCost));

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load low stock report:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LowStockReports::new);
    }
}