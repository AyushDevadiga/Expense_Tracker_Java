package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import database.DBConnection;
import model.Expense;

import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.io.FileWriter;
import java.io.IOException;

public class ExpenseTrackerUI extends JFrame {

    JTextField amount, description;
    JComboBox<String> category;
    JTable table;
    DefaultTableModel model;
    JLabel totalLabel;

    double total = 0;

    public ExpenseTrackerUI() {

        setTitle("Expense Tracker");
        setSize(850, 700);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel title = new JLabel("EXPENSE TRACKER");
        title.setBounds(325, 20, 200, 30);
        add(title);

        JLabel amountLabel = new JLabel("Amount:");
        amountLabel.setBounds(30, 70, 100, 25);
        add(amountLabel);

        amount = new JTextField();
        amount.setBounds(130, 70, 150, 25);
        add(amount);

        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setBounds(30, 110, 100, 25);
        add(categoryLabel);

        category = new JComboBox<>(
                new String[] { "Food", "Travel", "Shopping", "Education", "Other" });
        category.setBounds(130, 110, 150, 25);
        add(category);

        JLabel descriptionLabel = new JLabel("Description:");
        descriptionLabel.setBounds(30, 150, 100, 25);
        add(descriptionLabel);

        description = new JTextField();
        description.setBounds(130, 150, 150, 25);
        add(description);

        JButton addButton = new JButton("Add Expense");
        addButton.setBounds(130, 270, 180, 35);
        add(addButton);

        JButton updateButton = new JButton("Update Expense");
        updateButton.setBounds(340, 270, 180, 35);
        add(updateButton);

        JButton deleteButton = new JButton("Delete Expense");
        deleteButton.setBounds(550, 270, 180, 35);
        add(deleteButton);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setBounds(30, 320, 100, 30);
        add(searchLabel);

        JTextField searchField = new JTextField();
        searchField.setBounds(130, 320, 200, 30);
        add(searchField);

        JButton searchButton = new JButton("Search");
        searchButton.setBounds(350, 320, 100, 30);
        add(searchButton);

        JButton reportButton = new JButton("Monthly Report");
        reportButton.setBounds(550, 320, 180, 30);
        add(reportButton);

        JLabel monthLabel = new JLabel("Month:");
        monthLabel.setBounds(30, 370, 60, 25);
        add(monthLabel);

        JComboBox<String> monthBox = new JComboBox<>(
                new String[] { "01", "02", "03", "04", "05", "06",
                        "07", "08", "09", "10", "11", "12" });
        monthBox.setBounds(100, 370, 80, 25);
        add(monthBox);

        JLabel yearLabel = new JLabel("Year:");
        yearLabel.setBounds(230, 370, 50, 25);
        add(yearLabel);

        JButton exportButton = new JButton("Export Report");
        exportButton.setBounds(550, 370, 180, 30);
        add(exportButton);

        JComboBox<String> yearBox = new JComboBox<>(
                new String[] { "2025", "2026", "2027" });
        yearBox.setBounds(290, 370, 90, 25);
        add(yearBox);

        model = new DefaultTableModel(
                new String[] { "ID", "Amount", "Category", "Description" }, 0);

        table = new JTable(model);

        table.getSelectionModel().addListSelectionListener(e -> {

            int row = table.getSelectedRow();

            if (row != -1) {

                amount.setText(model.getValueAt(row, 1).toString());

                category.setSelectedItem(model.getValueAt(row, 2).toString());

                description.setText(model.getValueAt(row, 3).toString());
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(30, 420, 760, 150);
        add(scroll);

        totalLabel = new JLabel("Total Expenses: Rs. 0");
        totalLabel.setBounds(30, 590, 300, 30);
        add(totalLabel);

        // Add Expense button functionality

        addButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                try {

                    double value = Double.parseDouble(amount.getText());

                    if (value <= 0) {
                        JOptionPane.showMessageDialog(null,
                                "Amount must be greater than zero!");
                        return;
                    }

                    String selectedCategory = category.getSelectedItem().toString();

                    String details = description.getText();

                    String expenseDate = java.time.LocalDate.now().toString();

                    Expense expense = new Expense(
                            value,
                            expenseDate,
                            selectedCategory,
                            details);

                    Connection con = DBConnection.getConnection();

                    if (con == null) {
                        JOptionPane.showMessageDialog(null,
                                "Database connection failed!");
                        return;
                    }

                    String sql = "INSERT INTO expenses " +
                            "(amount, category, description, expense_date) " +
                            "VALUES (?, ?, ?, ?)";

                    PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);

                    ps.setDouble(1, expense.getAmount());
                    ps.setString(2, expense.getCategory());
                    ps.setString(3, expense.getDescription());
                    ps.setDate(4, java.sql.Date.valueOf(expense.getExpenseDate()));

                    ps.executeUpdate();

                    ResultSet keys = ps.getGeneratedKeys();

                    int id = 0;

                    if (keys.next()) {
                        id = keys.getInt(1);
                    }

                    keys.close();

                    model.addRow(new Object[] {
                            id, value, selectedCategory, details
                    });
                    total = total + value;

                    totalLabel.setText("Total Expenses: Rs. " + total);

                    amount.setText("");
                    description.setText("");

                    ps.close();
                    con.close();

                    JOptionPane.showMessageDialog(null,
                            "Expense Added Successfully!");

                } catch (NumberFormatException ex) {

                    JOptionPane.showMessageDialog(null,
                            "Please enter a valid amount!");

                } catch (SQLException ex) {

                    JOptionPane.showMessageDialog(null,
                            "Database Error: " + ex.getMessage());

                }
            }
        });

        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = table.getSelectedRow();

                if (row == -1) {
                    JOptionPane.showMessageDialog(null, "Please select an expense to update");
                    return;
                }
                try {

                    double value = Double.parseDouble(amount.getText());

                    if (value <= 0) {
                        JOptionPane.showMessageDialog(null,
                                "Amount must be greater than zero!");
                        return;
                    }

                    int id = Integer.parseInt(
                            model.getValueAt(row, 0).toString());

                    String selectedCategory = category.getSelectedItem().toString();

                    String details = description.getText();

                    double oldAmount = Double.parseDouble(
                            model.getValueAt(row, 1).toString());

                    Connection con = DBConnection.getConnection();

                    if (con == null) {
                        JOptionPane.showMessageDialog(null,
                                "Database connection failed!");
                        return;
                    }

                    String sql = "UPDATE expenses SET amount = ?, category = ?, description = ? WHERE id = ?";

                    PreparedStatement ps = con.prepareStatement(sql);

                    ps.setDouble(1, value);
                    ps.setString(2, selectedCategory);
                    ps.setString(3, details);
                    ps.setInt(4, id);

                    ps.executeUpdate();

                    // Update the JTable
                    model.setValueAt(value, row, 1);
                    model.setValueAt(selectedCategory, row, 2);
                    model.setValueAt(details, row, 3);

                    // Update the total
                    total = total - oldAmount + value;

                    totalLabel.setText("Total Expenses: Rs. " + total);

                    // Close database resources
                    ps.close();
                    con.close();

                    // Show success message
                    JOptionPane.showMessageDialog(null,
                            "Expense Updated Successfully!");

                } catch (NumberFormatException ex) {

                    JOptionPane.showMessageDialog(null,
                            "Please enter a valid amount!");

                } catch (SQLException ex) {

                    JOptionPane.showMessageDialog(null,
                            "Database Error: " + ex.getMessage());

                }

            }
        });

        deleteButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                int row = table.getSelectedRow();

                if (row == -1) {
                    JOptionPane.showMessageDialog(null,
                            "Please select an expense to delete!");
                    return;
                }
                int id = Integer.parseInt(
                        model.getValueAt(row, 0).toString());

                double deletedAmount = Double.parseDouble(
                        model.getValueAt(row, 1).toString());

                try {

                    Connection con = DBConnection.getConnection();

                    if (con == null) {
                        JOptionPane.showMessageDialog(null,
                                "Database connection failed!");
                        return;
                    }

                    String sql = "DELETE FROM expenses WHERE id = ?";

                    PreparedStatement ps = con.prepareStatement(sql);

                    ps.setInt(1, id);

                    int rowsDeleted = ps.executeUpdate();

                    if (rowsDeleted > 0) {

                        model.removeRow(row);

                        total = total - deletedAmount;

                        totalLabel.setText("Total Expenses: Rs. " + total);

                        JOptionPane.showMessageDialog(null,
                                "Expense Deleted Successfully!");

                    }
                    ps.close();
                    con.close();

                } catch (SQLException ex) {

                    JOptionPane.showMessageDialog(null,
                            "Database Error: " + ex.getMessage());
                }

            }
        });

        searchButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                String searchText = searchField.getText();

                try {

                    String sql = "SELECT id, amount, category, description " +
                            "FROM expenses WHERE category LIKE ? " +
                            "OR description LIKE ?";

                    PreparedStatement ps = DBConnection.getConnection()
                            .prepareStatement(sql);

                    ps.setString(1, "%" + searchText + "%");
                    ps.setString(2, "%" + searchText + "%");

                    ResultSet rs = ps.executeQuery();

                    model.setRowCount(0);

                    while (rs.next()) {

                        int id = rs.getInt("id");
                        double amountValue = rs.getDouble("amount");
                        String categoryValue = rs.getString("category");
                        String descriptionValue = rs.getString("description");

                        model.addRow(new Object[] {
                                id, amountValue, categoryValue, descriptionValue
                        });
                    }

                    rs.close();
                    ps.close();

                } catch (SQLException ex) {

                    JOptionPane.showMessageDialog(null,
                            "Search Error: " + ex.getMessage());

                }
            }
        });

        reportButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                int month = Integer.parseInt(
                        monthBox.getSelectedItem().toString());

                int year = Integer.parseInt(
                        yearBox.getSelectedItem().toString());

                SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {

                    @Override
                    protected String doInBackground() throws Exception {

                        try (Connection con = DBConnection.getConnection()) {

                            if (con == null) {
                                throw new SQLException("Database connection failed!");
                            }

                            String sql = "SELECT COUNT(*) AS expense_count, " +
                                    "COALESCE(SUM(amount), 0) AS total_amount " +
                                    "FROM expenses " +
                                    "WHERE MONTH(expense_date) = ? " +
                                    "AND YEAR(expense_date) = ?";

                            int count;
                            double monthlyTotal;

                            try (PreparedStatement ps = con.prepareStatement(sql)) {

                                ps.setInt(1, month);
                                ps.setInt(2, year);

                                try (ResultSet rs = ps.executeQuery()) {

                                    rs.next();

                                    count = rs.getInt("expense_count");
                                    monthlyTotal = rs.getDouble("total_amount");
                                }
                            }

                            String categorySql = "SELECT category, SUM(amount) AS category_total " +
                                    "FROM expenses " +
                                    "WHERE MONTH(expense_date) = ? " +
                                    "AND YEAR(expense_date) = ? " +
                                    "GROUP BY category";

                            StringBuilder categoryReport = new StringBuilder("\nCategory-wise Spending:\n");

                            try (PreparedStatement categoryPs = con.prepareStatement(categorySql)) {

                                categoryPs.setInt(1, month);
                                categoryPs.setInt(2, year);

                                try (ResultSet categoryRs = categoryPs.executeQuery()) {

                                    while (categoryRs.next()) {

                                        String categoryName = categoryRs.getString("category");

                                        double categoryTotal = categoryRs.getDouble("category_total");

                                        categoryReport.append(categoryName)
                                                .append(": Rs. ")
                                                .append(categoryTotal)
                                                .append("\n");
                                    }
                                }
                            }

                            return "Monthly Expense Report\n\n" +
                                    "Month: " + month + "\n" +
                                    "Year: " + year + "\n" +
                                    "Number of Expenses: " + count + "\n" +
                                    "Total Expenses: Rs. " + monthlyTotal +
                                    categoryReport;

                        }
                    }

                    @Override
                    protected void done() {

                        try {

                            String report = get();

                            JOptionPane.showMessageDialog(
                                    ExpenseTrackerUI.this, report);

                        } catch (Exception ex) {

                            JOptionPane.showMessageDialog(
                                    ExpenseTrackerUI.this,
                                    "Report Error: " + ex.getMessage());
                        }
                    }
                };

                worker.execute();
            }
        });

        exportButton.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                int month = Integer.parseInt(
                        monthBox.getSelectedItem().toString());

                int year = Integer.parseInt(
                        yearBox.getSelectedItem().toString());

                JFileChooser fileChooser = new JFileChooser();

                fileChooser.setSelectedFile(
                        new java.io.File("Monthly_Report.txt"));

                int choice = fileChooser.showSaveDialog(
                        ExpenseTrackerUI.this);

                if (choice != JFileChooser.APPROVE_OPTION) {
                    return;
                }

                java.io.File file = fileChooser.getSelectedFile();

                if (!file.getName().toLowerCase().endsWith(".txt")) {
                    file = new java.io.File(file.getAbsolutePath() + ".txt");
                }

                try (Connection con = DBConnection.getConnection()) {

                    if (con == null) {
                        JOptionPane.showMessageDialog(null,
                                "Database connection failed!");
                        return;
                    }

                    String sql = "SELECT COUNT(*) AS expense_count, " +
                            "COALESCE(SUM(amount), 0) AS total_amount " +
                            "FROM expenses " +
                            "WHERE MONTH(expense_date) = ? " +
                            "AND YEAR(expense_date) = ?";

                    int count;
                    double monthlyTotal;

                    try (PreparedStatement ps = con.prepareStatement(sql)) {

                        ps.setInt(1, month);
                        ps.setInt(2, year);

                        try (ResultSet rs = ps.executeQuery()) {

                            rs.next();

                            count = rs.getInt("expense_count");
                            monthlyTotal = rs.getDouble("total_amount");
                        }
                    }

                    StringBuilder report = new StringBuilder();

                    report.append("MONTHLY EXPENSE REPORT\n\n");
                    report.append("Month: ").append(month).append("\n");
                    report.append("Year: ").append(year).append("\n");
                    report.append("Number of Expenses: ").append(count).append("\n");
                    report.append("Total Expenses: Rs. ")
                            .append(monthlyTotal).append("\n\n");

                    report.append("Category-wise Spending:\n");

                    String categorySql = "SELECT category, SUM(amount) AS category_total " +
                            "FROM expenses " +
                            "WHERE MONTH(expense_date) = ? " +
                            "AND YEAR(expense_date) = ? " +
                            "GROUP BY category";

                    try (PreparedStatement ps = con.prepareStatement(categorySql)) {

                        ps.setInt(1, month);
                        ps.setInt(2, year);

                        try (ResultSet rs = ps.executeQuery()) {

                            while (rs.next()) {

                                report.append(rs.getString("category"))
                                        .append(": Rs. ")
                                        .append(rs.getDouble("category_total"))
                                        .append("\n");
                            }
                        }
                    }

                    try (FileWriter writer = new FileWriter(file)) {
                        writer.write(report.toString());
                    }

                    JOptionPane.showMessageDialog(null,
                            "Report exported successfully!");

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(null,
                            "Export Error: " + ex.getMessage());
                }
            }
        });

        // Load previously saved expenses

        loadExpenses();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    // Method to retrieve expenses from MySQL

    void loadExpenses() {

        try {

            Connection con = DBConnection.getConnection();

            if (con == null) {
                return;
            }

            String sql = "SELECT id, amount, category, description, expense_date FROM expenses";

            PreparedStatement ps = con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            total = 0;

            while (rs.next()) {

                int idValue = rs.getInt("id");

                double amountValue = rs.getDouble("amount");

                String categoryValue = rs.getString("category");

                String descriptionValue = rs.getString("description");

                String dateValue = rs.getDate("expense_date").toString();

                Expense expense = new Expense(
                        amountValue,
                        dateValue,
                        categoryValue,
                        descriptionValue);

                model.addRow(new Object[] {
                        idValue,
                        expense.getAmount(),
                        expense.getCategory(),
                        expense.getDescription()
                });

                total = total + expense.getAmount();
            }

            totalLabel.setText("Total Expenses: Rs. " + total);

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {

            System.out.println("Error loading expenses: " + e.getMessage());

        }
    }
}
