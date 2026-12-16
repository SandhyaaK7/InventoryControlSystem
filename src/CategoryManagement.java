
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CategoryManagement extends JFrame {

    private final Color NAVY = new Color(24, 35, 58);
    private final Color BLUE = new Color(55, 115, 230);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color GREEN = new Color(20, 160, 130);
    private final Color RED = new Color(220, 75, 75);

    private JTextField nameField;
    private JTextField descriptionField;
    private JTable table;
    private DefaultTableModel model;
    private int selectedId = -1;

    public CategoryManagement() {

        setTitle("Inventory Control System - Category Management");
        setSize(950, 650);
        setMinimumSize(new Dimension(800, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);

        loadCategories();
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(
            BorderFactory.createEmptyBorder(22, 30, 22, 30)
        );

        JLabel title = new JLabel("Category Management");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
            "Organize and manage your product categories"
        );
        subtitle.setForeground(new Color(205, 215, 230));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(title);
        text.add(Box.createVerticalStrut(6));
        text.add(subtitle);

        header.add(text, BorderLayout.WEST);
        return header;
    }

    private JPanel createContent() {

        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(BACKGROUND);
        main.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        JPanel form = new JPanel(new BorderLayout(15, 15));
        form.setBackground(Color.WHITE);
        form.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(230, 234, 240)
                ),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)
            )
        );

        JLabel heading = new JLabel("Category Details");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setForeground(NAVY);

        nameField = createField();
        descriptionField = createField();

        JPanel fields = new JPanel(new GridLayout(1, 2, 18, 0));
        fields.setOpaque(false);
        fields.add(createLabeledField("Category Name", nameField));
        fields.add(createLabeledField("Description", descriptionField));

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 0)
        );
        buttons.setOpaque(false);

        JButton add = createButton("Add Category", GREEN);
        JButton update = createButton("Update", BLUE);
        JButton delete = createButton("Delete", RED);
        JButton clear = createButton(
            "Clear", new Color(105, 115, 130)
        );

        add.addActionListener(e -> addCategory());
        update.addActionListener(e -> updateCategory());
        delete.addActionListener(e -> deleteCategory());
        clear.addActionListener(e -> clearForm());

        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        JPanel lower = new JPanel(new BorderLayout(0, 18));
        lower.setOpaque(false);
        lower.add(fields, BorderLayout.CENTER);
        lower.add(buttons, BorderLayout.SOUTH);

        form.add(heading, BorderLayout.NORTH);
        form.add(lower, BorderLayout.CENTER);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 15));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(230, 234, 240)
                ),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            )
        );

        JLabel tableHeading = new JLabel("All Categories");
        tableHeading.setFont(
            new Font("SansSerif", Font.BOLD, 18)
        );
        tableHeading.setForeground(NAVY);

        String[] columns = {
            "Category ID", "Category Name", "Description"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(225, 237, 255));

        table.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );
        table.getTableHeader().setBackground(
            new Color(241, 244, 249)
        );
        table.getTableHeader().setForeground(NAVY);

        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && table.getSelectedRow() != -1) {

                int row = table.getSelectedRow();

                selectedId = Integer.parseInt(
                    model.getValueAt(row, 0).toString()
                );

                nameField.setText(
                    model.getValueAt(row, 1).toString()
                );

                descriptionField.setText(
                    model.getValueAt(row, 2).toString()
                );
            }
        });

        JScrollPane scroll = new JScrollPane(table);

        tablePanel.add(tableHeading, BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);

        main.add(form, BorderLayout.NORTH);
        main.add(tablePanel, BorderLayout.CENTER);

        return main;
    }

    private JTextField createField() {

        JTextField field = new JTextField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(200, 35));
        return field;
    }

    private JPanel createLabeledField(
        String label,
        JTextField field
    ) {

        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setOpaque(false);

        JLabel title = new JLabel(label);
        title.setFont(new Font("SansSerif", Font.BOLD, 12));
        title.setForeground(NAVY);

        panel.add(title, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(
            BorderFactory.createEmptyBorder(10, 17, 10, 17)
        );
        return button;
    }

    private boolean validateForm() {

        if (nameField.getText().trim().isEmpty()) {
            showMessage("Enter a category name.");
            return false;
        }

        return true;
    }

    private void loadCategories() {

        model.setRowCount(0);

        String sql =
            "SELECT CATEGORY_ID, CATEGORY_NAME, DESCRIPTION " +
            "FROM CATEGORIES ORDER BY CATEGORY_ID";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[] {
                    rs.getInt(1),
                    rs.getString(2),
                    rs.getString(3)
                });
            }

        } catch (SQLException e) {
            showError("Unable to load categories.", e);
        }
    }

    private void addCategory() {

        if (!validateForm()) return;

        String sql =
            "INSERT INTO CATEGORIES " +
            "(CATEGORY_ID, CATEGORY_NAME, DESCRIPTION) " +
            "VALUES (CATEGORY_SEQ.NEXTVAL, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, descriptionField.getText().trim());

            ps.executeUpdate();

            showMessage("Category added successfully!");
            clearForm();
            loadCategories();

        } catch (SQLException e) {
            showError("Unable to add category. Check whether the name already exists.", e);
        }
    }

    private void updateCategory() {

        if (selectedId == -1) {
            showMessage("Select a category first.");
            return;
        }

        if (!validateForm()) return;

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Update this category?",
            "Confirm Update",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql =
            "UPDATE CATEGORIES SET CATEGORY_NAME = ?, " +
            "DESCRIPTION = ? WHERE CATEGORY_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, descriptionField.getText().trim());
            ps.setInt(3, selectedId);

            ps.executeUpdate();

            showMessage("Category updated successfully!");
            clearForm();
            loadCategories();

        } catch (SQLException e) {
            showError("Unable to update category.", e);
        }
    }

    private void deleteCategory() {

        if (selectedId == -1) {
            showMessage("Select a category first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this category?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql =
            "DELETE FROM CATEGORIES WHERE CATEGORY_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selectedId);
            ps.executeUpdate();

            showMessage("Category deleted successfully!");
            clearForm();
            loadCategories();

        } catch (SQLException e) {

            if (e.getErrorCode() == 2292) {
                showMessage(
                    "This category is assigned to existing products and cannot be deleted."
                );
            } else {
                showError("Unable to delete category.", e);
            }
        }
    }

    private void clearForm() {

        selectedId = -1;
        nameField.setText("");
        descriptionField.setText("");
        table.clearSelection();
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

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new CategoryManagement().setVisible(true);
        });
    }
}