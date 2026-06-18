package com.budget.controller;

import com.budget.db.DBConnection;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;

import java.sql.*;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    public static int loggedInUserId;

    @FXML
    public void login() {
        System.out.println("Login button clicked");

        String sql = "SELECT * FROM users WHERE username=? AND password=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usernameField.getText());
            ps.setString(2, passwordField.getText());

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                loggedInUserId = rs.getInt("id");

                // 🔥 FIXED LOADING (IMPORTANT)
                java.net.URL resource = getClass().getResource("/view/dashboard.fxml");

                if (resource == null) {
                    System.out.println("FXML NOT FOUND!");
                    showAlert("Error: dashboard.fxml not found");
                    return;
                }

                FXMLLoader loader = new FXMLLoader(resource);

                Stage stage = (Stage) usernameField.getScene().getWindow();
                stage.setScene(new Scene(loader.load()));
                stage.show();

            } else {
                showAlert("Login Failed");
            }

        } catch (Exception e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setContentText("Error: " + e.getMessage());
            alert.show();
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(msg);
        alert.show();
    }
}