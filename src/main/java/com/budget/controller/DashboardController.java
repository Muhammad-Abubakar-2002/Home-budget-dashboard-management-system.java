package com.budget.controller;

import com.budget.db.DBConnection;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

public class DashboardController {

    @FXML private Label totalLabel;

    // ================= ADD INCOME =================
    @FXML
    public void addIncome() {
        Dialog<Pair<String, Double>> dialog = new Dialog<>();
        dialog.setTitle("Add Income");
        dialog.setHeaderText("Enter Income Details");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField sourceField = new TextField();
        sourceField.setPromptText("Source");

        TextField amountField = new TextField();
        amountField.setPromptText("Amount");

        grid.add(new Label("Source:"), 0, 0);
        grid.add(sourceField, 1, 0);
        grid.add(new Label("Amount:"), 0, 1);
        grid.add(amountField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    double amount = Double.parseDouble(amountField.getText());
                    return new Pair<>(sourceField.getText(), amount);
                } catch (NumberFormatException e) {
                    showAlert("Invalid amount", "Please enter a valid number.");
                }
            }
            return null;
        });

        Optional<Pair<String, Double>> result = dialog.showAndWait();
        result.ifPresent(pair -> saveIncome(pair.getKey(), pair.getValue()));
    }

    // ================= ADD EXPENSE =================
    @FXML
    public void addExpense() {
        Dialog<Pair<String, Double>> dialog = new Dialog<>();
        dialog.setTitle("Add Expense");
        dialog.setHeaderText("Enter Expense Details");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField categoryField = new TextField();
        categoryField.setPromptText("Category (e.g., Grocery)");

        TextField amountField = new TextField();
        amountField.setPromptText("Amount");

        grid.add(new Label("Category:"), 0, 0);
        grid.add(categoryField, 1, 0);
        grid.add(new Label("Amount:"), 0, 1);
        grid.add(amountField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    double amount = Double.parseDouble(amountField.getText());
                    return new Pair<>(categoryField.getText(), amount);
                } catch (NumberFormatException e) {
                    showAlert("Invalid amount", "Please enter a valid number.");
                }
            }
            return null;
        });

        Optional<Pair<String, Double>> result = dialog.showAndWait();
        result.ifPresent(pair -> saveExpense(pair.getKey(), pair.getValue()));
    }

    // ================= BUTTON ACTIONS =================
    @FXML
    public void showMonthly() {
        totalLabel.setText("Monthly Balance: " + getMonthlyBalance());
    }

    @FXML
    public void showWeekly() {
        totalLabel.setText("Weekly Balance: " + getWeeklyBalance());
    }

    @FXML
    public void showMonthlyHistory() {
        showHistoryDialog(getTransactionHistory("MONTH"));
    }

    @FXML
    public void showWeeklyHistory() {
        showHistoryDialog(getTransactionHistory("WEEK"));
    }

    @FXML
    public void expenseGrocery() {
        Double amount = askAmount("Grocery Expense");
        if (amount != null) saveExpense("Grocery", amount);
    }

    @FXML
    public void expenseBills() {
        Double amount = askAmount("Bills Expense");
        if (amount != null) saveExpense("Bills", amount);
    }

    @FXML
    public void expenseFees() {
        Double amount = askAmount("Fees Expense");
        if (amount != null) saveExpense("Fees", amount);
    }

    @FXML
    public void expenseFruits() {
        Double amount = askAmount("Fruits Expense");
        if (amount != null) saveExpense("Fruits", amount);
    }

    @FXML
    public void expenseMedical() {
        Double amount = askAmount("Medical Expense");
        if (amount != null) saveExpense("Medical", amount);
    }

    @FXML
    public void incomeSalary() {
        Double amount = askAmount("Salary Income");
        if (amount != null) saveIncome("Salary", amount);
    }

    @FXML
    public void incomeBusiness() {
        Double amount = askAmount("Business Income");
        if (amount != null) saveIncome("Business", amount);
    }

    @FXML
    public void incomeLoans() {
        Double amount = askAmount("Loan Income");
        if (amount != null) saveIncome("Loan", amount);
    }

    @FXML
    public void showAnnualReport() {
        String report = getAnnualReport();
        showHistoryDialog(report);
    }

    private String getAnnualReport() {

        StringBuilder report = new StringBuilder();

        report.append("===== MONTHLY SUMMARY =====\n\n");

        String monthlySql =
                "SELECT MONTH(income_date) as month, " +
                        "SUM(amount) as total_income " +
                        "FROM income WHERE user_id=? AND YEAR(income_date)=YEAR(CURDATE()) " +
                        "GROUP BY MONTH(income_date)";

        String expenseSql =
                "SELECT MONTH(expense_date) as month, " +
                        "SUM(amount) as total_expense " +
                        "FROM expense WHERE user_id=? AND YEAR(expense_date)=YEAR(CURDATE()) " +
                        "GROUP BY MONTH(expense_date)";

        try (Connection con = DBConnection.getConnection()) {

            // INCOME MAP
            PreparedStatement ps1 = con.prepareStatement(monthlySql);
            ps1.setInt(1, LoginController.loggedInUserId);
            ResultSet rs1 = ps1.executeQuery();

            double[] income = new double[13];
            while (rs1.next()) {
                income[rs1.getInt("month")] = rs1.getDouble("total_income");
            }

            // EXPENSE MAP
            PreparedStatement ps2 = con.prepareStatement(expenseSql);
            ps2.setInt(1, LoginController.loggedInUserId);
            ResultSet rs2 = ps2.executeQuery();

            double[] expense = new double[13];
            while (rs2.next()) {
                expense[rs2.getInt("month")] = rs2.getDouble("total_expense");
            }

            // PRINT MONTHLY DATA
            for (int i = 1; i <= 12; i++) {
                report.append("Month ").append(i)
                        .append(" | Income: Rs.").append(income[i])
                        .append(" | Expense: Rs.").append(expense[i])
                        .append(" | Balance: Rs.").append(income[i] - expense[i])
                        .append("\n");
            }

            // CATEGORY WISE
            report.append("\n===== CATEGORY WISE EXPENSE =====\n\n");

            String catSql =
                    "SELECT category, SUM(amount) as total " +
                            "FROM expense WHERE user_id=? AND YEAR(expense_date)=YEAR(CURDATE()) " +
                            "GROUP BY category ORDER BY total DESC";

            PreparedStatement ps3 = con.prepareStatement(catSql);
            ps3.setInt(1, LoginController.loggedInUserId);
            ResultSet rs3 = ps3.executeQuery();

            while (rs3.next()) {
                report.append(rs3.getString("category"))
                        .append(" → Rs.")
                        .append(rs3.getDouble("total"))
                        .append("\n");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return report.toString();
    }

    private void showHistoryDialog(String data) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Transaction History");
        alert.setHeaderText(null);

        TextArea area = new TextArea(data);
        area.setEditable(false);
        area.setWrapText(true);

        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }

    // ================= SAVE TO DATABASE =================
    private void saveExpense(String category, double amount) {

        String sql = "INSERT INTO expense(category, amount, expense_date, user_id) VALUES (?, ?, CURDATE(), ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, category);
            ps.setDouble(2, amount);
            ps.setInt(3, LoginController.loggedInUserId);

            ps.executeUpdate();

            totalLabel.setText("Monthly Balance: " + getMonthlyBalance());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveIncome(String source, double amount) {

        String sql = "INSERT INTO income(source, amount, income_date, user_id) VALUES (?, ?, CURDATE(), ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, source);
            ps.setDouble(2, amount);
            ps.setInt(3, LoginController.loggedInUserId);

            ps.executeUpdate();

            totalLabel.setText("Monthly Balance: " + getMonthlyBalance());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= BALANCES =================
    private double getMonthlyBalance() {

        String sql =
                "SELECT (" +
                        " (SELECT IFNULL(SUM(amount),0) FROM income " +
                        "  WHERE user_id=? AND MONTH(income_date)=MONTH(CURDATE()) AND YEAR(income_date)=YEAR(CURDATE()))" +
                        " - " +
                        " (SELECT IFNULL(SUM(amount),0) FROM expense " +
                        "  WHERE user_id=? AND MONTH(expense_date)=MONTH(CURDATE()) AND YEAR(expense_date)=YEAR(CURDATE()))" +
                        ") AS balance";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, LoginController.loggedInUserId);
            ps.setInt(2, LoginController.loggedInUserId);

            ResultSet rs = ps.executeQuery();

            if (rs.next())
                return rs.getDouble("balance");

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    private double getWeeklyBalance() {

        String sql =
                "SELECT (" +
                        " (SELECT IFNULL(SUM(amount),0) FROM income " +
                        "  WHERE user_id=? AND WEEK(income_date,1)=WEEK(CURDATE(),1) AND YEAR(income_date)=YEAR(CURDATE()))" +
                        " - " +
                        " (SELECT IFNULL(SUM(amount),0) FROM expense " +
                        "  WHERE user_id=? AND WEEK(expense_date,1)=WEEK(CURDATE(),1) AND YEAR(expense_date)=YEAR(CURDATE()))" +
                        ") AS balance";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, LoginController.loggedInUserId);
            ps.setInt(2, LoginController.loggedInUserId);

            ResultSet rs = ps.executeQuery();

            if (rs.next())
                return rs.getDouble("balance");

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    private String getTransactionHistory(String filterType) {

        String incomeFilter = "";
        String expenseFilter = "";

        if (filterType.equals("MONTH")) {
            incomeFilter = "MONTH(income_date)=MONTH(CURDATE()) AND YEAR(income_date)=YEAR(CURDATE())";
            expenseFilter = "MONTH(expense_date)=MONTH(CURDATE()) AND YEAR(expense_date)=YEAR(CURDATE())";
        } else if (filterType.equals("WEEK")) {
            incomeFilter = "WEEK(income_date,1)=WEEK(CURDATE(),1) AND YEAR(income_date)=YEAR(CURDATE())";
            expenseFilter = "WEEK(expense_date,1)=WEEK(CURDATE(),1) AND YEAR(expense_date)=YEAR(CURDATE())";
        }

        String sql =
                "SELECT 'INCOME' as type, source as name, amount, income_date as date FROM income " +
                        "WHERE user_id=? AND " + incomeFilter +
                        " UNION ALL " +
                        "SELECT 'EXPENSE' as type, category as name, amount, expense_date as date FROM expense " +
                        "WHERE user_id=? AND " + expenseFilter +
                        " ORDER BY date DESC";

        StringBuilder history = new StringBuilder();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, LoginController.loggedInUserId);
            ps.setInt(2, LoginController.loggedInUserId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                history.append(rs.getString("type"))
                        .append(" | ")
                        .append(rs.getString("name"))
                        .append(" | Rs.")
                        .append(rs.getDouble("amount"))
                        .append(" | ")
                        .append(rs.getDate("date"))
                        .append("\n");
            }

            // 👇 ADD THIS (VERY IMPORTANT)
            if (history.length() == 0) {
                history.append("No transactions found.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return history.toString();
    }

    private Double askAmount(String title) {

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText("Enter Amount");
        dialog.setContentText("Amount:");

        Optional<String> result = dialog.showAndWait();

        if (result.isPresent()) {
            try {
                return Double.parseDouble(result.get());
            } catch (Exception e) {
                showAlert("Error", "Invalid number");
            }
        }

        return null;
    }

    // ================= ALERT DIALOG =================
    private void showAlert(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}