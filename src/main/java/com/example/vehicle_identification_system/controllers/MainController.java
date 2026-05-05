package com.example.vehicle_identification_system.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.IOException;

public class MainController {

    @FXML private AnchorPane contentArea;
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;

    // Menu items for role-based access
    @FXML private MenuItem dashboardMenuItem;
    @FXML private MenuItem customersMenuItem;
    @FXML private MenuItem vehiclesMenuItem;
    @FXML private MenuItem policeMenuItem;
    @FXML private MenuItem serviceMenuItem;
    @FXML private MenuItem insuranceMenuItem;
    @FXML private MenuItem systemInfoMenuItem;
    @FXML private MenuItem customerQueryMenuItem;

    // Admin menu
    @FXML private Menu adminMenu;

    // Admin menu items
    @FXML private MenuItem adminDashboardMenuItem;
    @FXML private MenuItem permissionsMenuItem;
    @FXML private MenuItem userManagementMenuItem;

    private String loggedInUser;
    private String loggedInRole;

    @FXML
    public void initialize() {
        System.out.println("MainController initialized");
        loadView("dashboard-view.fxml");
    }

    // Called from LoginController
    public void setLoggedInUser(String username, String role) {
        this.loggedInUser = username;
        this.loggedInRole = role;
        statusLabel.setText("Welcome " + username + " (" + role + ")");
        customizeMenuByRole();
        loadRoleDashboard();
        addAccessLog("LOGIN", "SYSTEM", "User " + username + " logged in as " + role);
    }

    // Load role-specific dashboard based on user role
    private void loadRoleDashboard() {
        switch (loggedInRole) {
            case "ADMIN":
                loadView("admin-dashboard-view.fxml");
                break;
            case "POLICE":
                loadView("police-dashboard-view.fxml");
                break;
            case "WORKSHOP":
                loadView("workshop-dashboard-view.fxml");
                break;
            case "INSURANCE":
                loadView("insurance-dashboard-view.fxml");
                break;
            case "CUSTOMER":
                Object controller = loadView("customer-dashboard-view.fxml");
                if (controller instanceof CustomerDashboardController) {
                    ((CustomerDashboardController) controller).setCustomerFromLogin(loggedInUser);
                }
                break;
            default:
                loadView("dashboard-view.fxml");
                break;
        }
    }

    // Add access log entry
    private void addAccessLog(String action, String module, String details) {
        try {
            String sql = "INSERT INTO AccessLog (username, action, module, details) VALUES (?, ?, ?, ?)";
            try (java.sql.Connection conn = com.example.vehicle_identification_system.database.ConnectionManager.getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, loggedInUser);
                ps.setString(2, action);
                ps.setString(3, module);
                ps.setString(4, details);
                ps.executeUpdate();
            }
        } catch (Exception e) {
            System.out.println("Could not log access: " + e.getMessage());
        }
    }

    // Show/hide menu items based on user role
    private void customizeMenuByRole() {
        // Hide all menus first
        if (dashboardMenuItem != null) dashboardMenuItem.setVisible(false);
        if (customersMenuItem != null) customersMenuItem.setVisible(false);
        if (vehiclesMenuItem != null) vehiclesMenuItem.setVisible(false);
        if (policeMenuItem != null) policeMenuItem.setVisible(false);
        if (serviceMenuItem != null) serviceMenuItem.setVisible(false);
        if (insuranceMenuItem != null) insuranceMenuItem.setVisible(false);
        if (systemInfoMenuItem != null) systemInfoMenuItem.setVisible(true);
        if (customerQueryMenuItem != null) customerQueryMenuItem.setVisible(false);
        if (adminMenu != null) adminMenu.setVisible(false);

        // Show menus based on role
        switch (loggedInRole) {
            case "ADMIN":
                if (dashboardMenuItem != null) dashboardMenuItem.setVisible(true);
                if (customersMenuItem != null) customersMenuItem.setVisible(true);
                if (vehiclesMenuItem != null) vehiclesMenuItem.setVisible(true);
                if (policeMenuItem != null) policeMenuItem.setVisible(true);
                if (serviceMenuItem != null) serviceMenuItem.setVisible(true);
                if (insuranceMenuItem != null) insuranceMenuItem.setVisible(true);
                if (customerQueryMenuItem != null) customerQueryMenuItem.setVisible(true);
                if (adminMenu != null) adminMenu.setVisible(true);
                statusLabel.setText("Admin: Full system access");
                break;

            case "POLICE":
                if (dashboardMenuItem != null) dashboardMenuItem.setVisible(true);
                if (policeMenuItem != null) policeMenuItem.setVisible(true);
                if (vehiclesMenuItem != null) vehiclesMenuItem.setVisible(true);
                statusLabel.setText("Police: Access to vehicle records and incident reports");
                break;

            case "WORKSHOP":
                if (dashboardMenuItem != null) dashboardMenuItem.setVisible(true);
                if (serviceMenuItem != null) serviceMenuItem.setVisible(true);
                if (vehiclesMenuItem != null) vehiclesMenuItem.setVisible(true);
                statusLabel.setText("Workshop: Access to service history");
                break;

            case "INSURANCE":
                if (dashboardMenuItem != null) dashboardMenuItem.setVisible(true);
                if (insuranceMenuItem != null) insuranceMenuItem.setVisible(true);
                if (vehiclesMenuItem != null) vehiclesMenuItem.setVisible(true);
                statusLabel.setText("Insurance: Access to insurance records");
                break;

            case "CUSTOMER":
                if (dashboardMenuItem != null) dashboardMenuItem.setVisible(true);
                if (vehiclesMenuItem != null) vehiclesMenuItem.setVisible(true);
                statusLabel.setText("Customer: View your vehicle information");
                break;

            default:
                statusLabel.setText("Welcome " + loggedInUser);
                break;
        }
    }

    @FXML
    private void showDashboard() {
        System.out.println("showDashboard called");
        loadView("dashboard-view.fxml");
        statusLabel.setText("Loaded Dashboard");
        addAccessLog("VIEW", "DASHBOARD", "Viewed dashboard");
    }

    @FXML
    private void showCustomers() {
        System.out.println("showCustomers called");
        loadView("customers-view.fxml");
        statusLabel.setText("Loaded Customer Management");
        addAccessLog("VIEW", "CUSTOMERS", "Viewed customer management");
    }

    @FXML
    private void showVehicles() {
        System.out.println("showVehicles called");
        loadView("vehicles-view.fxml");
        statusLabel.setText("Loaded Vehicle Management");
        addAccessLog("VIEW", "VEHICLES", "Viewed vehicle management");
    }

    @FXML
    private void showPolice() {
        System.out.println("showPolice called");
        loadView("police-view.fxml");
        statusLabel.setText("Loaded Police & Incident Tracking");
        addAccessLog("VIEW", "POLICE", "Viewed police module");
    }

    @FXML
    private void showService() {
        System.out.println("showService called");
        loadView("service-view.fxml");
        statusLabel.setText("Loaded Service History");
        addAccessLog("VIEW", "SERVICE", "Viewed service history");
    }

    @FXML
    private void showInsurance() {
        System.out.println("showInsurance called");
        loadView("insurance-view.fxml");
        statusLabel.setText("Loaded Insurance Management");
        addAccessLog("VIEW", "INSURANCE", "Viewed insurance module");
    }

    @FXML
    private void showAdminDashboard() {
        System.out.println("showAdminDashboard called");
        loadView("admin-dashboard-view.fxml");
        statusLabel.setText("Loaded Admin Dashboard");
        addAccessLog("VIEW", "ADMIN", "Viewed admin dashboard");
    }

    @FXML
    private void showPermissions() {
        System.out.println("showPermissions called");
        loadView("permission-view.fxml");
        statusLabel.setText("Loaded Permission Manager");
        addAccessLog("VIEW", "PERMISSIONS", "Viewed permission manager");
    }

    @FXML
    private void showUserManagement() {
        System.out.println("showUserManagement called");
        loadView("user-management-view.fxml");
        statusLabel.setText("Loaded User Management");
        addAccessLog("VIEW", "USER_MANAGEMENT", "Viewed user management");
    }

    @FXML
    private void showCustomerQuery() {
        System.out.println("showCustomerQuery called");
        loadView("customerquery-view.fxml");
        statusLabel.setText("Loaded Customer Queries");
        addAccessLog("VIEW", "CUSTOMER_QUERIES", "Viewed customer queries");
    }

    @FXML
    private void showDummy() {
        System.out.println("showDummy called");
        loadView("dummy-view.fxml");
        statusLabel.setText("Loaded System Information");
    }

    @FXML
    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About Vehicle Identification System");
        alert.setHeaderText("Vehicle Identification System");
        alert.setContentText("Version: 2.0\n\n" +
                "A JavaFX application for managing vehicles,\n" +
                "customers, and vehicle-related records.\n\n" +
                "Current User: " + loggedInUser + "\n" +
                "Role: " + loggedInRole + "\n\n" +
                "Features:\n" +
                "• Customer Management\n" +
                "• Vehicle Registration\n" +
                "• Police & Incident Tracking\n" +
                "• Service History\n" +
                "• Insurance Tracking\n" +
                "• Admin Dashboard\n" +
                "• User Management\n" +
                "• Access Control\n" +
                "• PostgreSQL Database\n\n" +
                "Developed for OOP2 Project\n" +
                "© 2025");
        alert.showAndWait();
        statusLabel.setText("About dialog shown");
        addAccessLog("VIEW", "ABOUT", "Viewed about dialog");
    }

    @FXML
    private void demoPolymorphism() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Polymorphism Demo");
        alert.setHeaderText("Inheritance & Polymorphism Example");
        alert.setContentText("Person (Abstract Class)\n" +
                "    ├── Customer\n" +
                "    ├── Owner\n" +
                "    └── PoliceOfficer\n\n" +
                "Each subclass implements:\n" +
                "• getRole() - Returns the person's role\n" +
                "• getContactInfo() - Returns formatted contact info\n\n" +
                "This demonstrates:\n" +
                "✓ Inheritance (extends Person)\n" +
                "✓ Polymorphism (same method, different behaviors)\n" +
                "✓ Abstract classes and methods");
        alert.showAndWait();
        statusLabel.setText("Polymorphism demo shown");
        addAccessLog("VIEW", "DEMO", "Viewed polymorphism demo");
    }

    @FXML
    private void handleLogout() {
        addAccessLog("LOGOUT", "SYSTEM", "User " + loggedInUser + " logged out");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicle_identification_system/login-view.fxml"));
            VBox loginView = loader.load();
            Stage stage = (Stage) contentArea.getScene().getWindow();
            Scene scene = new Scene(loginView, 600, 600);
            stage.setScene(scene);
            stage.setTitle("Vehicle Identification System - Login");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error logging out: " + e.getMessage());
        }
    }

    @FXML
    private void handleExit() {
        addAccessLog("EXIT", "SYSTEM", "User " + loggedInUser + " exited the application");
        Stage stage = (Stage) contentArea.getScene().getWindow();
        stage.close();
    }

    // FIXED: Changed VBox to Parent
    private Object loadView(String fxmlFile) {
        try {
            System.out.println("Loading: " + fxmlFile);
            progressBar.setProgress(0.5);

            String path = "/com/example/vehicle_identification_system/" + fxmlFile;
            System.out.println("Full path: " + path);

            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent view = loader.load();  // Changed from VBox to Parent
            Object controller = loader.getController();

            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);
            progressBar.setProgress(1.0);
            System.out.println("Successfully loaded: " + fxmlFile);

            return controller;

        } catch (IOException e) {
            System.out.println("Error loading: " + fxmlFile);
            e.printStackTrace();
            statusLabel.setText("Error loading: " + fxmlFile);
            progressBar.setProgress(0);
            return null;
        }
    }
}