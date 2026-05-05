package com.example.vehicle_identification_system.controllers;

import com.example.vehicle_identification_system.database.ConnectionManager;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;

public class PoliceController {

    // Police Report fields
    @FXML private TextField reportVehicleField, officerField;
    @FXML private DatePicker reportDatePicker;
    @FXML private ComboBox<String> reportTypeCombo;
    @FXML private TextArea reportDescField;
    @FXML private TableView<PoliceReport> reportTable;
    @FXML private TableColumn<PoliceReport, Integer> colReportId;
    @FXML private TableColumn<PoliceReport, Integer> colReportVehicle;
    @FXML private TableColumn<PoliceReport, String> colReportDate;
    @FXML private TableColumn<PoliceReport, String> colReportType;
    @FXML private TableColumn<PoliceReport, String> colReportDesc;
    @FXML private TableColumn<PoliceReport, String> colOfficer;

    // Violation fields
    @FXML private TextField violationVehicleField, violationTypeField, fineAmountField;
    @FXML private DatePicker violationDatePicker;
    @FXML private ComboBox<String> violationStatusCombo;
    @FXML private TableView<Violation> violationTable;
    @FXML private TableColumn<Violation, Integer> colViolationId;
    @FXML private TableColumn<Violation, Integer> colViolationVehicle;
    @FXML private TableColumn<Violation, String> colViolationDate;
    @FXML private TableColumn<Violation, String> colViolationType;
    @FXML private TableColumn<Violation, Double> colFineAmount;
    @FXML private TableColumn<Violation, String> colViolationStatus;
    @FXML private Label statusLabel;

    private ObservableList<PoliceReport> reportData = FXCollections.observableArrayList();
    private ObservableList<Violation> violationData = FXCollections.observableArrayList();

    public static class PoliceReport {
        private final SimpleIntegerProperty reportId;
        private final SimpleIntegerProperty vehicleId;
        private final SimpleStringProperty reportDate;
        private final SimpleStringProperty reportType;
        private final SimpleStringProperty description;
        private final SimpleStringProperty officerName;

        public PoliceReport(int id, int vehicleId, String date, String type, String desc, String officer) {
            this.reportId = new SimpleIntegerProperty(id);
            this.vehicleId = new SimpleIntegerProperty(vehicleId);
            this.reportDate = new SimpleStringProperty(date);
            this.reportType = new SimpleStringProperty(type);
            this.description = new SimpleStringProperty(desc);
            this.officerName = new SimpleStringProperty(officer);
        }

        public SimpleIntegerProperty reportIdProperty() { return reportId; }
        public SimpleIntegerProperty vehicleIdProperty() { return vehicleId; }
        public SimpleStringProperty reportDateProperty() { return reportDate; }
        public SimpleStringProperty reportTypeProperty() { return reportType; }
        public SimpleStringProperty descriptionProperty() { return description; }
        public SimpleStringProperty officerNameProperty() { return officerName; }
    }

    public static class Violation {
        private final SimpleIntegerProperty violationId;
        private final SimpleIntegerProperty vehicleId;
        private final SimpleStringProperty violationDate;
        private final SimpleStringProperty violationType;
        private final SimpleDoubleProperty fineAmount;
        private final SimpleStringProperty status;

        public Violation(int id, int vehicleId, String date, String type, double fine, String status) {
            this.violationId = new SimpleIntegerProperty(id);
            this.vehicleId = new SimpleIntegerProperty(vehicleId);
            this.violationDate = new SimpleStringProperty(date);
            this.violationType = new SimpleStringProperty(type);
            this.fineAmount = new SimpleDoubleProperty(fine);
            this.status = new SimpleStringProperty(status);
        }

        public SimpleIntegerProperty violationIdProperty() { return violationId; }
        public SimpleIntegerProperty vehicleIdProperty() { return vehicleId; }
        public SimpleStringProperty violationDateProperty() { return violationDate; }
        public SimpleStringProperty violationTypeProperty() { return violationType; }
        public SimpleDoubleProperty fineAmountProperty() { return fineAmount; }
        public SimpleStringProperty statusProperty() { return status; }
    }

    @FXML
    public void initialize() {
        reportTypeCombo.getItems().addAll("Accident", "Theft", "Stolen Vehicle", "Suspicious Activity");
        violationStatusCombo.getItems().addAll("PAID", "UNPAID");
        violationStatusCombo.setValue("UNPAID");

        setupReportTable();
        setupViolationTable();
        loadReports();
        loadViolations();
    }

    private void setupReportTable() {
        colReportId.setCellValueFactory(new PropertyValueFactory<>("reportId"));
        colReportVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colReportDate.setCellValueFactory(new PropertyValueFactory<>("reportDate"));
        colReportType.setCellValueFactory(new PropertyValueFactory<>("reportType"));
        colReportDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colOfficer.setCellValueFactory(new PropertyValueFactory<>("officerName"));
        reportTable.setItems(reportData);
    }

    private void setupViolationTable() {
        colViolationId.setCellValueFactory(new PropertyValueFactory<>("violationId"));
        colViolationVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colViolationDate.setCellValueFactory(new PropertyValueFactory<>("violationDate"));
        colViolationType.setCellValueFactory(new PropertyValueFactory<>("violationType"));
        colFineAmount.setCellValueFactory(new PropertyValueFactory<>("fineAmount"));
        colViolationStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        violationTable.setItems(violationData);
    }

    @FXML
    private void handleAddReport() {
        String vehicleId = reportVehicleField.getText();
        LocalDate date = reportDatePicker.getValue();
        String type = reportTypeCombo.getValue();
        String description = reportDescField.getText();
        String officer = officerField.getText();

        if (vehicleId.isEmpty() || date == null || type == null) {
            statusLabel.setText("Please fill required fields!");
            return;
        }

        String sql = "INSERT INTO PoliceReport (vehicle_id, report_date, report_type, description, officer_name) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(vehicleId));
            ps.setDate(2, Date.valueOf(date));
            ps.setString(3, type);
            ps.setString(4, description);
            ps.setString(5, officer);
            ps.executeUpdate();
            statusLabel.setText("Police report added!");
            clearReportFields();
            loadReports();
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddViolation() {
        String vehicleId = violationVehicleField.getText();
        LocalDate date = violationDatePicker.getValue();
        String type = violationTypeField.getText();
        String fine = fineAmountField.getText();
        String status = violationStatusCombo.getValue();

        if (vehicleId.isEmpty() || date == null || type.isEmpty()) {
            statusLabel.setText("Please fill required fields!");
            return;
        }

        String sql = "INSERT INTO Violation (vehicle_id, violation_date, violation_type, fine_amount, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(vehicleId));
            ps.setDate(2, Date.valueOf(date));
            ps.setString(3, type);
            ps.setDouble(4, Double.parseDouble(fine));
            ps.setString(5, status);
            ps.executeUpdate();
            statusLabel.setText("Violation recorded!");
            clearViolationFields();
            loadViolations();
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    private void loadReports() {
        reportData.clear();
        String sql = "SELECT * FROM PoliceReport ORDER BY report_date DESC";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                reportData.add(new PoliceReport(
                        rs.getInt("report_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("report_date").toString(),
                        rs.getString("report_type"),
                        rs.getString("description"),
                        rs.getString("officer_name")
                ));
            }
        } catch (Exception e) {
            statusLabel.setText("Error loading reports: " + e.getMessage());
        }
    }

    private void loadViolations() {
        violationData.clear();
        String sql = "SELECT * FROM Violation ORDER BY violation_date DESC";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                violationData.add(new Violation(
                        rs.getInt("violation_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("violation_date").toString(),
                        rs.getString("violation_type"),
                        rs.getDouble("fine_amount"),
                        rs.getString("status") != null ? rs.getString("status") : "UNPAID"
                ));
            }
        } catch (Exception e) {
            statusLabel.setText("Error loading violations: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadReports();
        loadViolations();
        statusLabel.setText("Data refreshed!");
    }

    /**
     * Navigates back to the Admin Dashboard.
     * Tries multiple possible FXML paths to find the dashboard.
     */
    @FXML
    private void goBack() {
        try {
            // Try multiple possible paths for the admin dashboard FXML
            String[] possiblePaths = {
                    "/com/example/vehicle_identification_system/admin-dashboard-view.fxml",
                    "/com/example/vehicle_identification_system/main-view.fxml",
                    "/com/example/vehicle_identification_system/dashboard-view.fxml",
                    "/com/example/vehicle_identification_system/AdminDashboard.fxml",
                    "/com/example/vehicle_identification_system/MainView.fxml"
            };

            FXMLLoader loader = null;
            Parent dashboard = null;
            String loadedPath = null;

            for (String path : possiblePaths) {
                java.net.URL resource = getClass().getResource(path);
                if (resource != null) {
                    System.out.println("Loading dashboard from: " + path);
                    loader = new FXMLLoader(resource);
                    dashboard = loader.load();
                    loadedPath = path;
                    break;
                }
            }

            if (dashboard != null && loader != null) {
                // Try to set user info if the controller has the method
                Object controller = loader.getController();
                if (controller instanceof MainController) {
                    ((MainController) controller).setLoggedInUser("ADMIN", "ADMIN");
                } else if (controller instanceof AdminDashboardController) {
                    // If you have an AdminDashboardController, you can set user info here
                    // ((AdminDashboardController) controller).setUserInfo("ADMIN", "ADMIN", 1);
                }

                Stage stage = (Stage) statusLabel.getScene().getWindow();
                Scene scene = new Scene(dashboard, 1200, 800);
                stage.setScene(scene);
                stage.setTitle("Vehicle Identification System - Admin Dashboard");
                stage.show();
                statusLabel.setText("Returning to admin dashboard...");
            } else {
                // If no dashboard FXML found, show error
                statusLabel.setText("Dashboard view not found. Please check FXML files.");
                showAlert("Navigation Error",
                        "Could not find admin dashboard FXML file.\n\n" +
                                "Expected locations:\n" +
                                "• /com/example/vehicle_identification_system/admin-dashboard-view.fxml\n" +
                                "• /com/example/vehicle_identification_system/main-view.fxml",
                        Alert.AlertType.ERROR);
            }
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error going back: " + e.getMessage());
            showAlert("Navigation Error", "Failed to load admin dashboard: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Alternative simple goBack method - just closes the current window
     * Use this if the above doesn't work
     */
    @FXML
    private void goBackSimple() {
        Stage stage = (Stage) statusLabel.getScene().getWindow();
        stage.close();
        statusLabel.setText("Police management closed.");
    }

    /**
     * Logs out the current user and returns to the login screen.
     * Tries multiple possible paths for the login FXML.
     */
    @FXML
    private void handleLogout() {
        try {
            // Try multiple possible paths for login FXML
            String[] possiblePaths = {
                    "/com/example/vehicle_identification_system/login-view.fxml",
                    "/com/example/vehicle_identification_system/Login.fxml",
                    "/com/example/vehicle_identification_system/LoginView.fxml"
            };

            Parent loginView = null;
            for (String path : possiblePaths) {
                java.net.URL resource = getClass().getResource(path);
                if (resource != null) {
                    loginView = FXMLLoader.load(resource);
                    break;
                }
            }

            if (loginView != null) {
                Stage stage = (Stage) statusLabel.getScene().getWindow();
                Scene scene = new Scene(loginView, 600, 600);
                stage.setScene(scene);
                stage.setTitle("Vehicle Identification System - Login");
                stage.show();
                statusLabel.setText("Logged out successfully.");
            } else {
                statusLabel.setText("Login view not found.");
                showAlert("Navigation Error", "Could not find login FXML file.", Alert.AlertType.ERROR);
            }
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error logging out: " + e.getMessage());
        }
    }

    /**
     * Shows an alert dialog with the specified title and message.
     *
     * @param title The alert title
     * @param message The alert message
     * @param type The alert type (ERROR, INFORMATION, WARNING)
     */
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearReportFields() {
        reportVehicleField.clear();
        reportDatePicker.setValue(null);
        reportTypeCombo.setValue(null);
        reportDescField.clear();
        officerField.clear();
    }

    private void clearViolationFields() {
        violationVehicleField.clear();
        violationDatePicker.setValue(null);
        violationTypeField.clear();
        fineAmountField.clear();
        violationStatusCombo.setValue("UNPAID");
    }
}