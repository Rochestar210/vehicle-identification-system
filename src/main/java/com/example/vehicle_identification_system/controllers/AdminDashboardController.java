package com.example.vehicle_identification_system.controllers;

import com.example.vehicle_identification_system.database.ConnectionManager;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Controller for the Admin Dashboard.
 * Provides system administration functions.
 *
 * @author Your Name
 * @version 2.0
 * @since 2024
 */
public class AdminDashboardController {

    // KPI Labels
    @FXML private Label totalUsersLabel;
    @FXML private Label totalVehiclesLabel;
    @FXML private Label totalReportsLabel;
    @FXML private Label totalServicesLabel;
    @FXML private Label usersChangeLabel;
    @FXML private Label vehiclesChangeLabel;
    @FXML private Label reportsChangeLabel;
    @FXML private Label servicesChangeLabel;
    @FXML private Label lastUpdatedLabel;
    @FXML private Label adminNameLabel;
    @FXML private Label statusBarLabel;
    @FXML private Label dbStatusLabel;
    @FXML private Label versionLabel;
    @FXML private Label statusLabel;

    // Progress Components
    @FXML private ProgressBar usersProgress;
    @FXML private ProgressBar vehiclesProgress;
    @FXML private ProgressIndicator reportsIndicator;
    @FXML private ProgressBar servicesProgress;
    @FXML private Button refreshBtn;
    @FXML private TextField globalSearchField;

    // Statistics Tab
    @FXML private ListView<String> topUsersList;
    @FXML private ListView<String> recentActivityList;
    @FXML private ListView<String> activeSessionsList;
    @FXML private VBox eventsContainer;

    private final ObservableList<String> topUsersData = FXCollections.observableArrayList();
    private final ObservableList<String> recentActivityData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Setup lists
        if (topUsersList != null) topUsersList.setItems(topUsersData);
        if (recentActivityList != null) recentActivityList.setItems(recentActivityData);

        // Set admin name
        if (adminNameLabel != null) adminNameLabel.setText("Administrator");

        // Set version
        if (versionLabel != null) versionLabel.setText("v2.0.0 | Faculty of ICT");

        // Set last updated
        if (lastUpdatedLabel != null) {
            lastUpdatedLabel.setText("Last updated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }

        // Populate events container
        populateEventsContainer();

        loadAllData();
    }

    private void populateEventsContainer() {
        if (eventsContainer != null) {
            eventsContainer.getChildren().clear();
            String[] events = {
                    "✓ System started successfully",
                    "✓ Admin logged in",
                    "✓ Dashboard viewed",
                    "✓ Customer record added",
                    "✓ Vehicle registered",
                    "✓ Police report filed",
                    "✓ Service record updated",
                    "✓ Database backup completed"
            };
            for (String event : events) {
                Label eventLabel = new Label(event);
                eventLabel.setStyle("-fx-padding: 6; -fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0;");
                eventLabel.setMaxWidth(Double.MAX_VALUE);
                eventsContainer.getChildren().add(eventLabel);
            }
        }
    }

    private void loadAllData() {
        loadStatistics();
        loadTopUsers();
        loadRecentActivity();
        checkDatabaseStatus();
    }

    private void loadStatistics() {
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS count FROM SystemUser");
            if (rs.next()) {
                int count = rs.getInt("count");
                if (totalUsersLabel != null) totalUsersLabel.setText(String.valueOf(count));
                if (usersProgress != null) usersProgress.setProgress(Math.min(count / 50.0, 1.0));
            }

            rs = stmt.executeQuery("SELECT COUNT(*) AS count FROM Vehicle");
            if (rs.next()) {
                int count = rs.getInt("count");
                if (totalVehiclesLabel != null) totalVehiclesLabel.setText(String.valueOf(count));
                if (vehiclesProgress != null) vehiclesProgress.setProgress(Math.min(count / 100.0, 1.0));
            }

            rs = stmt.executeQuery("SELECT COUNT(*) AS count FROM PoliceReport");
            if (rs.next()) {
                int count = rs.getInt("count");
                if (totalReportsLabel != null) totalReportsLabel.setText(String.valueOf(count));
                if (reportsIndicator != null) reportsIndicator.setProgress(Math.min(count / 50.0, 1.0));
            }

            rs = stmt.executeQuery("SELECT COUNT(*) AS count FROM Service");
            if (rs.next()) {
                int count = rs.getInt("count");
                if (totalServicesLabel != null) totalServicesLabel.setText(String.valueOf(count));
                if (servicesProgress != null) servicesProgress.setProgress(Math.min(count / 100.0, 1.0));
            }

            if (usersChangeLabel != null) usersChangeLabel.setText("Active accounts");
            if (vehiclesChangeLabel != null) vehiclesChangeLabel.setText("Registered entries");
            if (reportsChangeLabel != null) reportsChangeLabel.setText("Filed incidents");
            if (servicesChangeLabel != null) servicesChangeLabel.setText("Service records");

            rs.close();
        } catch (SQLException e) {
            setStatus("Error loading statistics: " + e.getMessage());
        }
    }

    private void loadTopUsers() {
        topUsersData.clear();
        String sql = "SELECT username, role FROM SystemUser WHERE is_active = true ORDER BY user_id LIMIT 5";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                topUsersData.add(rs.getString("username") + " (" + rs.getString("role") + ")");
            }
        } catch (SQLException e) {
            setStatus("Error loading top users: " + e.getMessage());
        }
    }

    private void loadRecentActivity() {
        recentActivityData.clear();
        // Show recent logins from SystemUser (simplified)
        String sql = "SELECT username, created_date FROM SystemUser ORDER BY created_date DESC LIMIT 10";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                recentActivityData.add("User: " + rs.getString("username") +
                        " joined on " + rs.getTimestamp("created_date").toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            }
            if (recentActivityData.isEmpty()) {
                recentActivityData.add("No recent activity");
            }
        } catch (SQLException e) {
            setStatus("Error loading recent activity: " + e.getMessage());
        }
    }

    private void checkDatabaseStatus() {
        try (Connection conn = ConnectionManager.getConnection()) {
            if (dbStatusLabel != null) {
                dbStatusLabel.setText("Database: Connected");
                dbStatusLabel.setStyle("-fx-text-fill: #2ECC71;");
            }
        } catch (SQLException e) {
            if (dbStatusLabel != null) {
                dbStatusLabel.setText("Database: Disconnected");
                dbStatusLabel.setStyle("-fx-text-fill: #E74C3C;");
            }
        }
    }

    // ─── Button Handlers ───────────────────────────────────────────
    @FXML
    private void handleRefreshAll() {
        loadAllData();
        setStatus("All data refreshed.");
    }

    @FXML
    private void handleManualBackup() {
        try {
            String backupFile = "backup_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".sql";
            try (FileWriter writer = new FileWriter(new File(backupFile));
                 Connection conn = ConnectionManager.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM Customer")) {

                writer.write("-- Customer Table Backup\n");
                while (rs.next()) {
                    writer.write(String.format(
                            "INSERT INTO Customer (customer_id, name, address, phone, email) VALUES (%d, '%s', '%s', '%s', '%s');\n",
                            rs.getInt("customer_id"),
                            escapeSql(rs.getString("name")),
                            escapeSql(rs.getString("address")),
                            rs.getString("phone"),
                            rs.getString("email")));
                }
            }
            setStatus("Backup completed: " + backupFile);
            animateStatus();
        } catch (Exception e) {
            setStatus("Backup failed.");
        }
    }

    // ─── LOGOUT HANDLER ───────────────────────────────────────────
    @FXML
    private void handleLogout() {
        navigateToPage("/com/example/vehicle_identification_system/login-view.fxml", "Login", 600, 600);
    }

    @FXML
    private void handleExit() {
        javafx.application.Platform.exit();
    }

    // ===== HELPER NAVIGATION METHOD =====
    private void navigateToPage(String fxmlPath, String title, int width, int height) {
        try {
            java.net.URL resource = getClass().getResource(fxmlPath);
            if (resource != null) {
                Parent root = FXMLLoader.load(resource);
                Stage stage = (Stage) statusLabel.getScene().getWindow();
                Scene scene = new Scene(root, width, height);
                stage.setScene(scene);
                stage.setTitle("Vehicle Identification System - " + title);
                stage.show();
            } else {
                setStatus("Error: " + fxmlPath + " not found!");
                showAlert("File Not Found", "Could not find: " + fxmlPath, Alert.AlertType.ERROR);
            }
        } catch (IOException e) {
            setStatus("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ===== MANAGEMENT NAVIGATION METHODS =====
    @FXML
    private void openCustomerManagement() {
        navigateToPage("/com/example/vehicle_identification_system/customers-view.fxml", "Customer Management", 1200, 800);
    }

    @FXML
    private void openVehicleManagement() {
        navigateToPage("/com/example/vehicle_identification_system/vehicles-view.fxml", "Vehicle Management", 1200, 800);
    }

    @FXML
    private void openPoliceManagement() {
        navigateToPage("/com/example/vehicle_identification_system/police-view.fxml", "Police Management", 1200, 800);
    }

    @FXML
    private void openServiceManagement() {
        navigateToPage("/com/example/vehicle_identification_system/service-view.fxml", "Service Management", 1200, 800);
    }

    @FXML
    private void openInsuranceManagement() {
        navigateToPage("/com/example/vehicle_identification_system/insurance-view.fxml", "Insurance Management", 1200, 800);
    }

    @FXML
    private void handleManageUsers() {
        navigateToPage("/com/example/vehicle_identification_system/user-management-view.fxml", "User Management", 1200, 800);
    }

    @FXML
    private void handleCustomerQueries() {
        navigateToPage("/com/example/vehicle_identification_system/customer-query-view.fxml", "Customer Queries", 1100, 750);
    }

    // ===== HELP METHODS =====
    @FXML
    private void openUserManual() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("User Manual");
        alert.setHeaderText("Vehicle Identification System - User Manual");
        alert.setContentText(
                "USER MANUAL\n\n" +
                        "1. Dashboard - View system statistics\n" +
                        "2. Management - Manage customers, vehicles, police, services, insurance\n" +
                        "3. Admin Panel - User management, customer queries\n\n" +
                        "For detailed help, contact the system administrator."
        );
        alert.showAndWait();
    }

    @FXML
    private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Vehicle Identification System");
        alert.setContentText("Admin Console v2.0.0\n\nDeveloped for OOP2 Project\nFaculty of ICT\n© 2026");
        alert.showAndWait();
    }

    // ─── Helpers ──────────────────────────────────────────────────
    private void setStatus(String message) {
        if (statusLabel != null) statusLabel.setText(message);
        if (statusBarLabel != null) statusBarLabel.setText(message);
        System.out.println(message);
    }

    private void animateStatus() {
        if (statusLabel == null) return;
        FadeTransition fade = new FadeTransition(Duration.seconds(2), statusLabel);
        fade.setFromValue(1);
        fade.setToValue(0.3);
        fade.setCycleCount(2);
        fade.setAutoReverse(true);
        fade.play();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String escapeSql(String value) {
        if (value == null) return "";
        return value.replace("'", "''");
    }
}