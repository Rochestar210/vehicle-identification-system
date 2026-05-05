package com.example.vehicle_identification_system.controllers;

import com.example.vehicle_identification_system.database.ConnectionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Controller for the Login Screen.
 * Handles user authentication and role-based navigation.
 *
 * <p>This controller manages the login process for all users of the system.
 * It validates credentials against the SystemUser table and redirects users
 * to their role-specific dashboards upon successful authentication.</p>
 *
 * <p>Supported roles include:</p>
 * <ul>
 *   <li>ADMIN - Full system access</li>
 *   <li>POLICE - Police investigation module</li>
 *   <li>WORKSHOP - Service management module</li>
 *   <li>INSURANCE - Insurance policy module</li>
 *   <li>CUSTOMER - Customer vehicle view</li>
 * </ul>
 *
 * @author Your Name
 * @version 1.0
 * @since 2024
 * @see com.example.vehicle_identification_system.database.ConnectionManager
 */
public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Label statusLabel;

    /**
     * Initializes the login controller.
     * Populates the role selection dropdown and selects the default role.
     *
     * <p>This method is automatically called after the FXML file is loaded.</p>
     */
    @FXML
    public void initialize() {
        // Add roles to the dropdown
        roleComboBox.getItems().addAll("ADMIN", "POLICE", "WORKSHOP", "INSURANCE", "CUSTOMER");
        roleComboBox.setValue("ADMIN");
        statusLabel.setText("");
    }

    /**
     * Handles the login button click event.
     * Validates user credentials and role selection, then opens the appropriate dashboard.
     */
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String selectedRole = roleComboBox.getValue();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password!");
            return;
        }

        if (selectedRole == null) {
            statusLabel.setText("Please select a role!");
            return;
        }

        if (validateLogin(username, password, selectedRole)) {
            statusLabel.setText("Login successful! Loading dashboard...");
            statusLabel.setStyle("-fx-text-fill: green;");
            openDashboard(username, selectedRole);
        } else {
            statusLabel.setText("Invalid username, password, or role!");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    /**
     * Validates user credentials against the SystemUser table in the database.
     *
     * @param username The username entered by the user
     * @param password The password entered by the user
     * @param role     The role selected by the user
     * @return true if credentials are valid, false otherwise
     */
    private boolean validateLogin(String username, String password, String role) {
        String sql = "SELECT * FROM SystemUser WHERE username = ? AND password = ? AND role = ? AND is_active = TRUE";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Opens the appropriate dashboard based on the user's role.
     *
     * @param username The username of the logged-in user
     * @param role     The role of the logged-in user
     */
    private void openDashboard(String username, String role) {
        try {
            String fxmlFile;
            switch (role) {
                case "ADMIN":
                    fxmlFile = "admin-dashboard-view.fxml";
                    break;
                case "POLICE":
                    fxmlFile = "police-dashboard-view.fxml";
                    break;
                case "WORKSHOP":
                    fxmlFile = "workshop-dashboard-view.fxml";
                    break;
                case "INSURANCE":
                    fxmlFile = "insurance-dashboard-view.fxml";
                    break;
                case "CUSTOMER":
                    fxmlFile = "customer-dashboard-view.fxml";
                    break;
                default:
                    fxmlFile = "dashboard-view.fxml";
                    break;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicle_identification_system/" + fxmlFile));
            Parent root = loader.load();

            // Pass user info to customer dashboard if applicable
            if (role.equals("CUSTOMER")) {
                CustomerDashboardController controller = loader.getController();
                controller.setCustomerFromLogin(username);
            }

            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(root, 1200, 800);
            stage.setScene(scene);
            stage.setTitle("Vehicle Identification System - " + role + " Dashboard");
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error loading dashboard: " + e.getMessage());
        }
    }
}