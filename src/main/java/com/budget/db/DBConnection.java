package com.budget.db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static final String URL =
            "jdbc:mariadb://127.0.0.1:3306/home_budget_db?useSSL=false";

    private static final String USER = "root";        // change if different
    private static final String PASSWORD = "root";    // change to your DB password

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
