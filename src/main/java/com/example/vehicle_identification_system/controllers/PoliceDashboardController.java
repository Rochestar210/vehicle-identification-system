package com.example.vehicle_identification_system.controllers;

import com.example.vehicle_identification_system.database.ConnectionManager;
import javafx.animation.FadeTransition;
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
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Controller for Police Dashboard.
 * Handles police reports, violations, and vehicle investigations.
 *
 * <p>This controller manages the police interface of the Vehicle
 * Identification System. It allows police officers to file reports,
 * record violations, search vehicles, and view statistics.</p>
 *
 * @author Your Name
 * @version 2.0
 * @since 2024
 */
public class PoliceDashboardController {

    // ==================== FXML UI COMPONENTS ====================

    // Header Elements
    @FXML private Label officerNameLabel;
    @FXML private Label lastUpdatedLabel;
    @FXML private Label statusLabel;
    @FXML private Label footerStatusLabel;
    @FXML private Label dbStatusLabel;
    @FXML private Label versionLabel;
    @FXML private TextField globalSearchField;
    @FXML private Button refreshBtn;

    // Stats Labels
    @FXML private Label totalReportsLabel;
    @FXML private Label activeViolationsLabel;
    @FXML private Label stolenVehiclesLabel;

    // Progress Components
    @FXML private ProgressBar reportsProgress;
    @FXML private ProgressIndicator violationsIndicator;
    @FXML private ProgressBar stolenProgress;

    // Tables
    @FXML private TableView<PoliceReportInfo> recentReportsTable;
    @FXML private TableColumn<PoliceReportInfo, Integer> colReportId;
    @FXML private TableColumn<PoliceReportInfo, String> colReportVehicle;
    @FXML private TableColumn<PoliceReportInfo, String> colReportType;
    @FXML private TableColumn<PoliceReportInfo, String> colReportDate;
    @FXML private TableColumn<PoliceReportInfo, String> colOfficer;
    @FXML private TableColumn<PoliceReportInfo, String> colReportDesc;

    @FXML private TableView<ViolationInfo> violationsTable;
    @FXML private TableColumn<ViolationInfo, Integer> colViolationId;
    @FXML private TableColumn<ViolationInfo, String> colViolationVehicle;
    @FXML private TableColumn<ViolationInfo, String> colViolationType;
    @FXML private TableColumn<ViolationInfo, String> colViolationDate;
    @FXML private TableColumn<ViolationInfo, Double> colFineAmount;
    @FXML private TableColumn<ViolationInfo, String> colViolationStatus;

    // Add Report Form
    @FXML private TextField reportVehicleField;
    @FXML private DatePicker reportDatePicker;
    @FXML private ComboBox<String> reportTypeCombo;
    @FXML private TextField officerField;
    @FXML private TextArea reportDescField;
    @FXML private TextField reportSearchField;

    // Add Violation Form
    @FXML private TextField violationVehicleField;
    @FXML private DatePicker violationDatePicker;
    @FXML private TextField violationTypeField;
    @FXML private TextField fineAmountField;
    @FXML private ComboBox<String> violationStatusCombo;

    // Search
    @FXML private TextField searchVehicleField;
    @FXML private TextArea vehicleInfoArea;
    @FXML private Label searchStatus;

    // Pagination
    @FXML private Pagination reportPagination;
    @FXML private Pagination violationPagination;
    @FXML private Label reportCountLabel;
    @FXML private Label reportPageInfo;
    @FXML private Label violationCountLabel;

    // Alerts Container
    @FXML private VBox alertsContainer;

    // ==================== DATA MODELS ====================

    private ObservableList<PoliceReportInfo> reportList = FXCollections.observableArrayList();
    private ObservableList<ViolationInfo> violationList = FXCollections.observableArrayList();
    private ObservableList<PoliceReportInfo> filteredReportList = FXCollections.observableArrayList();
    private int currentReportPage = 0;
    private final int ITEMS_PER_PAGE = 8;

    /**
     * Inner class representing a police report.
     */
    public static class PoliceReportInfo {
        private final SimpleIntegerProperty reportId;
        private final SimpleStringProperty vehicleReg;
        private final SimpleStringProperty reportType;
        private final SimpleStringProperty reportDate;
        private final SimpleStringProperty officer;
        private final SimpleStringProperty description;

        public PoliceReportInfo(int id, String vehicleReg, String type, String date, String officer, String description) {
            this.reportId = new SimpleIntegerProperty(id);
            this.vehicleReg = new SimpleStringProperty(vehicleReg);
            this.reportType = new SimpleStringProperty(type);
            this.reportDate = new SimpleStringProperty(date);
            this.officer = new SimpleStringProperty(officer);
            this.description = new SimpleStringProperty(description);
        }

        public SimpleIntegerProperty reportIdProperty() { return reportId; }
        public SimpleStringProperty vehicleRegProperty() { return vehicleReg; }
        public SimpleStringProperty reportTypeProperty() { return reportType; }
        public SimpleStringProperty reportDateProperty() { return reportDate; }
        public SimpleStringProperty officerProperty() { return officer; }
        public SimpleStringProperty descriptionProperty() { return description; }
    }

    /**
     * Inner class representing a traffic violation.
     */
    public static class ViolationInfo {
        private final SimpleIntegerProperty violationId;
        private final SimpleStringProperty vehicleReg;
        private final SimpleStringProperty violationType;
        private final SimpleStringProperty violationDate;
        private final SimpleDoubleProperty fineAmount;
        private final SimpleStringProperty status;

        public ViolationInfo(int id, String vehicleReg, String type, String date, double fine, String status) {
            this.violationId = new SimpleIntegerProperty(id);
            this.vehicleReg = new SimpleStringProperty(vehicleReg);
            this.violationType = new SimpleStringProperty(type);
            this.violationDate = new SimpleStringProperty(date);
            this.fineAmount = new SimpleDoubleProperty(fine);
            this.status = new SimpleStringProperty(status);
        }

        public SimpleIntegerProperty violationIdProperty() { return violationId; }
        public SimpleStringProperty vehicleRegProperty() { return vehicleReg; }
        public SimpleStringProperty violationTypeProperty() { return violationType; }
        public SimpleStringProperty violationDateProperty() { return violationDate; }
        public SimpleDoubleProperty fineAmountProperty() { return fineAmount; }
        public SimpleStringProperty statusProperty() { return status; }
    }

    // ==================== INITIALIZATION ====================

    @FXML
    public void initialize() {
        // Setup report type combo box
        reportTypeCombo.getItems().addAll("Accident", "Theft", "Stolen Vehicle", "Suspicious Activity", "Traffic Violation");
        reportTypeCombo.setValue("Accident");

        // Setup violation status combo box
        violationStatusCombo.getItems().addAll("PAID", "UNPAID");
        violationStatusCombo.setValue("UNPAID");

        // Setup report table columns
        colReportId.setCellValueFactory(new PropertyValueFactory<>("reportId"));
        colReportVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colReportType.setCellValueFactory(new PropertyValueFactory<>("reportType"));
        colReportDate.setCellValueFactory(new PropertyValueFactory<>("reportDate"));
        colOfficer.setCellValueFactory(new PropertyValueFactory<>("officer"));
        colReportDesc.setCellValueFactory(new PropertyValueFactory<>("description"));

        // Setup violation table columns
        colViolationId.setCellValueFactory(new PropertyValueFactory<>("violationId"));
        colViolationVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colViolationType.setCellValueFactory(new PropertyValueFactory<>("violationType"));
        colViolationDate.setCellValueFactory(new PropertyValueFactory<>("violationDate"));
        colFineAmount.setCellValueFactory(new PropertyValueFactory<>("fineAmount"));
        colViolationStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Setup pagination
        reportPagination.setPageFactory(this::createReportPage);
        violationPagination.setPageFactory(this::createViolationPage);

        // Setup search listener for reports
        if (reportSearchField != null) {
            reportSearchField.textProperty().addListener((obs, oldVal, newVal) -> filterReports(newVal));
        }

        // Set default labels
        if (officerNameLabel != null) officerNameLabel.setText("Officer Smith");
        if (versionLabel != null) versionLabel.setText("v1.0.0 | Faculty of ICT");

        // Set last updated timestamp
        if (lastUpdatedLabel != null) {
            lastUpdatedLabel.setText("Last updated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }

        populateAlertsContainer();
        loadDashboardData();
        loadRecentReports();
        loadViolations();
        checkDatabaseStatus();
    }

    // ==================== UI POPULATION METHODS ====================

    private void populateAlertsContainer() {
        if (alertsContainer != null) {
            alertsContainer.getChildren().clear();
            String[] alerts = {
                    "Stolen vehicle reported - ABC-1234",
                    "BOLO: Suspicious activity near downtown",
                    "New traffic violation recorded",
                    "Police report filed for accident on Main St",
                    "Unpaid violation notice sent to owner"
            };
            for (String alert : alerts) {
                Label alertLabel = new Label(alert);
                alertLabel.setStyle("-fx-padding: 6; -fx-background-color: #fff5f5; -fx-border-color: #ffcccc; -fx-border-width: 0 0 1 0; -fx-text-fill: #c0392b;");
                alertLabel.setMaxWidth(Double.MAX_VALUE);
                alertsContainer.getChildren().add(alertLabel);
            }
        }
    }

    // ==================== FILTER AND PAGINATION METHODS ====================

    private void filterReports(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            filteredReportList.setAll(reportList);
        } else {
            String lowerSearch = searchText.toLowerCase().trim();
            filteredReportList.clear();
            for (PoliceReportInfo r : reportList) {
                if (r.vehicleRegProperty().get().toLowerCase().contains(lowerSearch) ||
                        r.reportTypeProperty().get().toLowerCase().contains(lowerSearch) ||
                        r.officerProperty().get().toLowerCase().contains(lowerSearch)) {
                    filteredReportList.add(r);
                }
            }
        }
        reportPagination.setCurrentPageIndex(0);
        updateReportTablePage();
        int pageCount = (int) Math.ceil(filteredReportList.size() / (double) ITEMS_PER_PAGE);
        reportPagination.setPageCount(Math.max(pageCount, 1));
        if (reportCountLabel != null) reportCountLabel.setText(filteredReportList.size() + " records");
    }

    private javafx.scene.Node createReportPage(int pageIndex) {
        currentReportPage = pageIndex;
        updateReportTablePage();
        return new javafx.scene.layout.AnchorPane();
    }

    private javafx.scene.Node createViolationPage(int pageIndex) {
        updateViolationTablePage();
        return new javafx.scene.layout.AnchorPane();
    }

    private void updateReportTablePage() {
        int fromIndex = currentReportPage * ITEMS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ITEMS_PER_PAGE, filteredReportList.size());
        if (fromIndex <= toIndex && !filteredReportList.isEmpty()) {
            recentReportsTable.setItems(FXCollections.observableArrayList(
                    filteredReportList.subList(fromIndex, toIndex)
            ));
        }
        if (reportPageInfo != null) {
            int totalPages = (int) Math.ceil(filteredReportList.size() / (double) ITEMS_PER_PAGE);
            reportPageInfo.setText((currentReportPage + 1) + " of " + Math.max(totalPages, 1));
        }
    }

    private void updateViolationTablePage() {
        violationsTable.setItems(violationList);
        if (violationCountLabel != null) violationCountLabel.setText(violationList.size() + " records");
    }

    // ==================== DATA LOADING METHODS ====================

    private void loadDashboardData() {
        loadTotalReports();
        loadActiveViolations();
        loadStolenVehicles();
    }

    private void loadTotalReports() {
        String sql = "SELECT COUNT(*) as count FROM PoliceReport";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int count = rs.getInt("count");
                totalReportsLabel.setText(String.valueOf(count));
                if (reportsProgress != null) reportsProgress.setProgress(Math.min(count / 100.0, 1.0));
            }
        } catch (SQLException e) {
            totalReportsLabel.setText("0");
        }
    }

    private void loadActiveViolations() {
        String sql = "SELECT COUNT(*) as count FROM Violation WHERE status = 'UNPAID'";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int count = rs.getInt("count");
                activeViolationsLabel.setText(String.valueOf(count));
                if (violationsIndicator != null) violationsIndicator.setProgress(Math.min(count / 50.0, 1.0));
            }
        } catch (SQLException e) {
            activeViolationsLabel.setText("0");
        }
    }

    private void loadStolenVehicles() {
        String sql = "SELECT COUNT(*) as count FROM PoliceReport WHERE report_type = 'Theft' OR report_type = 'Stolen Vehicle'";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int count = rs.getInt("count");
                stolenVehiclesLabel.setText(String.valueOf(count));
                if (stolenProgress != null) stolenProgress.setProgress(Math.min(count / 20.0, 1.0));
            }
        } catch (SQLException e) {
            stolenVehiclesLabel.setText("0");
        }
    }

    private void loadRecentReports() {
        reportList.clear();
        String sql = "SELECT p.*, v.registration_number FROM PoliceReport p " +
                "JOIN Vehicle v ON p.vehicle_id = v.vehicle_id " +
                "ORDER BY p.report_date DESC";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                reportList.add(new PoliceReportInfo(
                        rs.getInt("report_id"),
                        rs.getString("registration_number"),
                        rs.getString("report_type"),
                        rs.getDate("report_date").toString(),
                        rs.getString("officer_name") != null ? rs.getString("officer_name") : "Unknown",
                        rs.getString("description") != null ? rs.getString("description") : ""
                ));
            }
            filteredReportList.setAll(reportList);
            updateReportTablePage();
            int pageCount = (int) Math.ceil(reportList.size() / (double) ITEMS_PER_PAGE);
            reportPagination.setPageCount(Math.max(pageCount, 1));
            if (reportCountLabel != null) reportCountLabel.setText(reportList.size() + " records");
        } catch (SQLException e) {
            statusLabel.setText("Error loading reports: " + e.getMessage());
        }
    }

    private void loadViolations() {
        violationList.clear();
        String sql = "SELECT v.*, ve.registration_number FROM Violation v " +
                "JOIN Vehicle ve ON v.vehicle_id = ve.vehicle_id " +
                "ORDER BY v.violation_date DESC";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                violationList.add(new ViolationInfo(
                        rs.getInt("violation_id"),
                        rs.getString("registration_number"),
                        rs.getString("violation_type"),
                        rs.getDate("violation_date").toString(),
                        rs.getDouble("fine_amount"),
                        rs.getString("status") != null ? rs.getString("status") : "UNPAID"
                ));
            }
            updateViolationTablePage();
            int pageCount = (int) Math.ceil(violationList.size() / (double) ITEMS_PER_PAGE);
            violationPagination.setPageCount(Math.max(pageCount, 1));
        } catch (SQLException e) {
            statusLabel.setText("Error loading violations: " + e.getMessage());
        }
    }

    // ==================== SEARCH VEHICLE - FIXED VERSION ====================

    @FXML
    private void handleSearchVehicle() {
        String searchTerm = searchVehicleField.getText().trim();
        if (searchTerm.isEmpty()) {
            vehicleInfoArea.setText("Enter a registration number or vehicle ID to search");
            return;
        }

        // Method 1: Search by registration number first
        String sql = "SELECT v.*, c.name as owner_name, c.phone, c.email " +
                "FROM Vehicle v LEFT JOIN Customer c ON v.owner_id = c.customer_id " +
                "WHERE v.registration_number ILIKE ?";

        try (Connection conn = ConnectionManager.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + searchTerm + "%");
            ResultSet rs = ps.executeQuery();

            StringBuilder info = new StringBuilder();
            boolean found = false;

            while (rs.next()) {
                found = true;
                info.append("=== VEHICLE INFORMATION ===\n");
                info.append("Registration: ").append(rs.getString("registration_number")).append("\n");
                info.append("Make: ").append(rs.getString("make")).append("\n");
                info.append("Model: ").append(rs.getString("model")).append("\n");
                info.append("Year: ").append(rs.getInt("year")).append("\n");
                info.append("\n=== OWNER INFORMATION ===\n");
                info.append("Name: ").append(rs.getString("owner_name") != null ? rs.getString("owner_name") : "No owner assigned").append("\n");
                info.append("Phone: ").append(rs.getString("phone") != null ? rs.getString("phone") : "N/A").append("\n");
                info.append("Email: ").append(rs.getString("email") != null ? rs.getString("email") : "N/A").append("\n");
                info.append("\n---\n");
            }
            rs.close();

            // If no results by registration, try by ID (if searchTerm is a number)
            if (!found) {
                try {
                    int vehicleId = Integer.parseInt(searchTerm);
                    String idSql = "SELECT v.*, c.name as owner_name, c.phone, c.email " +
                            "FROM Vehicle v LEFT JOIN Customer c ON v.owner_id = c.customer_id " +
                            "WHERE v.vehicle_id = ?";
                    PreparedStatement ps2 = conn.prepareStatement(idSql);
                    ps2.setInt(1, vehicleId);
                    ResultSet rs2 = ps2.executeQuery();

                    if (rs2.next()) {
                        found = true;
                        info.append("=== VEHICLE INFORMATION ===\n");
                        info.append("Registration: ").append(rs2.getString("registration_number")).append("\n");
                        info.append("Make: ").append(rs2.getString("make")).append("\n");
                        info.append("Model: ").append(rs2.getString("model")).append("\n");
                        info.append("Year: ").append(rs2.getInt("year")).append("\n");
                        info.append("\n=== OWNER INFORMATION ===\n");
                        info.append("Name: ").append(rs2.getString("owner_name") != null ? rs2.getString("owner_name") : "No owner assigned").append("\n");
                        info.append("Phone: ").append(rs2.getString("phone") != null ? rs2.getString("phone") : "N/A").append("\n");
                        info.append("Email: ").append(rs2.getString("email") != null ? rs2.getString("email") : "N/A").append("\n");
                    }
                    rs2.close();
                    ps2.close();
                } catch (NumberFormatException e) {
                    // Not a number, skip ID search
                }
            }

            if (!found) {
                vehicleInfoArea.setText("No vehicle found matching: " + searchTerm);
            } else {
                vehicleInfoArea.setText(info.toString());
                statusLabel.setText("Search completed - " + (found ? "Vehicle found" : "No results"));
            }
        } catch (SQLException e) {
            vehicleInfoArea.setText("Error searching: " + e.getMessage());
            statusLabel.setText("Search error");
        }
    }

    // ==================== BUTTON HANDLERS ====================

    @FXML
    private void handleAddReport() {
        String vehicleId = reportVehicleField.getText().trim();
        LocalDate date = reportDatePicker.getValue();
        String type = reportTypeCombo.getValue();
        String description = reportDescField.getText().trim();
        String officer = officerField.getText().trim();

        if (vehicleId.isEmpty() || date == null || type == null) {
            statusLabel.setText("Please fill required fields!");
            animateStatus();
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
            statusLabel.setText("Report added successfully!");
            statusLabel.setStyle("-fx-text-fill: #2ecc71;");
            clearReportForm();
            loadRecentReports();
            loadDashboardData();
            animateStatus();
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
            animateStatus();
        } catch (NumberFormatException e) {
            statusLabel.setText("Error: Invalid Vehicle ID format!");
            animateStatus();
        }
    }

    @FXML
    private void handleAddViolation() {
        String vehicleId = violationVehicleField.getText().trim();
        LocalDate date = violationDatePicker.getValue();
        String type = violationTypeField.getText().trim();
        String fine = fineAmountField.getText().trim();
        String status = violationStatusCombo.getValue();

        if (vehicleId.isEmpty() || date == null || type.isEmpty() || fine.isEmpty()) {
            statusLabel.setText("Please fill all fields!");
            animateStatus();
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
            statusLabel.setStyle("-fx-text-fill: #2ecc71;");
            clearViolationForm();
            loadViolations();
            loadDashboardData();
            animateStatus();
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
            animateStatus();
        } catch (NumberFormatException e) {
            statusLabel.setText("Error: Invalid fine amount!");
            animateStatus();
        }
    }

    @FXML
    private void handleClearSearch() {
        searchVehicleField.clear();
        vehicleInfoArea.clear();
        statusLabel.setText("Search cleared");
        animateStatus();
    }

    @FXML
    private void handleClearReport() {
        clearReportForm();
        statusLabel.setText("Report form cleared");
        animateStatus();
    }

    @FXML
    private void handleClearViolation() {
        clearViolationForm();
        statusLabel.setText("Violation form cleared");
        animateStatus();
    }

    @FXML
    private void handleExportReports() {
        try {
            String fileName = "police_reports_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
            try (FileWriter writer = new FileWriter(new File(fileName))) {
                writer.write("ID,Vehicle,Report Type,Date,Officer,Description\n");
                for (PoliceReportInfo r : reportList) {
                    writer.write(String.format("%d,%s,%s,%s,%s,\"%s\"\n",
                            r.reportIdProperty().get(),
                            r.vehicleRegProperty().get(),
                            r.reportTypeProperty().get(),
                            r.reportDateProperty().get(),
                            r.officerProperty().get(),
                            r.descriptionProperty().get().replace("\"", "\"\"")));
                }
            }
            statusLabel.setText("Exported to " + fileName);
            animateStatus();
        } catch (IOException e) {
            statusLabel.setText("Export failed: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadRecentReports();
        loadViolations();
        loadDashboardData();
        statusLabel.setText("Data refreshed!");
        animateStatus();
        if (lastUpdatedLabel != null) {
            lastUpdatedLabel.setText("Last updated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
    }

    // ==================== NAVIGATION METHODS ====================

    @FXML
    private void goBack() {
        try {
            String[] possiblePaths = {
                    "/com/example/vehicle_identification_system/admin-dashboard-view.fxml",
                    "/com/example/vehicle_identification_system/main-view.fxml"
            };
            Parent dashboard = null;
            for (String path : possiblePaths) {
                java.net.URL resource = getClass().getResource(path);
                if (resource != null) {
                    dashboard = FXMLLoader.load(resource);
                    break;
                }
            }
            if (dashboard != null) {
                Stage stage = (Stage) statusLabel.getScene().getWindow();
                stage.setScene(new Scene(dashboard, 1200, 800));
                stage.setTitle("Vehicle Identification System - Admin Dashboard");
                stage.show();
            }
        } catch (IOException e) {
            statusLabel.setText("Error going back: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        try {
            Parent loginView = FXMLLoader.load(getClass().getResource("/com/example/vehicle_identification_system/login-view.fxml"));
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            stage.setScene(new Scene(loginView, 600, 600));
            stage.setTitle("Vehicle Identification System - Login");
            stage.show();
        } catch (IOException e) {
            statusLabel.setText("Error logging out: " + e.getMessage());
        }
    }

    @FXML
    private void handleExit() {
        javafx.application.Platform.exit();
    }

    @FXML
    private void handleExportReport() {
        statusLabel.setText("Export Report - Coming soon.");
        animateStatus();
    }

    @FXML
    private void handlePrint() {
        statusLabel.setText("Print - Coming soon.");
        animateStatus();
    }

    @FXML
    private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Police Module");
        alert.setContentText("Police Investigation Module v1.0\n\nVehicle Identification System\nFaculty of ICT\n© 2026");
        alert.showAndWait();
    }

    // ==================== HELPER METHODS ====================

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

    private void clearReportForm() {
        reportVehicleField.clear();
        reportDatePicker.setValue(null);
        reportTypeCombo.setValue("Accident");
        reportDescField.clear();
        officerField.clear();
    }

    private void clearViolationForm() {
        violationVehicleField.clear();
        violationDatePicker.setValue(null);
        violationTypeField.clear();
        fineAmountField.clear();
        violationStatusCombo.setValue("UNPAID");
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
}