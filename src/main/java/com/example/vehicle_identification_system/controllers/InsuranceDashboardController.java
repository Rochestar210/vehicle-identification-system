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

public class InsuranceDashboardController {

    @FXML private Label userNameLabel;
    @FXML private Label lastUpdatedLabel;
    @FXML private Label statusLabel;
    @FXML private Label footerStatusLabel;
    @FXML private Label dbStatusLabel;
    @FXML private Label versionLabel;
    @FXML private TextField globalSearchField;
    @FXML private Button refreshBtn;

    @FXML private Label activePoliciesLabel;
    @FXML private Label expiringPoliciesLabel;
    @FXML private Label totalInsuredLabel;
    @FXML private ProgressBar activeProgress;
    @FXML private ProgressIndicator expiringIndicator;
    @FXML private ProgressBar coverageProgress;

    @FXML private TableView<InsurancePolicy> policiesTable;
    @FXML private TableColumn<InsurancePolicy, Integer> colPolicyId;
    @FXML private TableColumn<InsurancePolicy, String> colPolicyNumber;
    @FXML private TableColumn<InsurancePolicy, String> colVehicleReg;
    @FXML private TableColumn<InsurancePolicy, String> colProvider;
    @FXML private TableColumn<InsurancePolicy, String> colStartDate;
    @FXML private TableColumn<InsurancePolicy, String> colEndDate;
    @FXML private TableColumn<InsurancePolicy, Double> colCoverageAmount;
    @FXML private TableColumn<InsurancePolicy, String> colStatus;

    // Add Policy Form fields
    @FXML private ComboBox<String> vehicleComboBox;
    @FXML private TextField ownerNameField;
    @FXML private TextField ownerPhoneField;
    @FXML private TextField vehicleRegField;
    @FXML private TextField policyNumberField;
    @FXML private TextField providerField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextField coverageAmountField;
    @FXML private ComboBox<String> policyStatusCombo;
    @FXML private Label formStatus;

    @FXML private TextField searchField;
    @FXML private Pagination policyPagination;
    @FXML private Label recordCountLabel;
    @FXML private Label pageInfoLabel;
    @FXML private VBox eventsContainer;

    private ObservableList<InsurancePolicy> policyList = FXCollections.observableArrayList();
    private ObservableList<InsurancePolicy> filteredList = FXCollections.observableArrayList();
    private ObservableList<String> vehicleList = FXCollections.observableArrayList();
    private int currentPage = 0;
    private final int ITEMS_PER_PAGE = 10;

    public static class InsurancePolicy {
        private final SimpleIntegerProperty policyId;
        private final SimpleStringProperty policyNumber;
        private final SimpleStringProperty vehicleReg;
        private final SimpleStringProperty provider;
        private final SimpleStringProperty startDate;
        private final SimpleStringProperty endDate;
        private final SimpleDoubleProperty coverageAmount;
        private final SimpleStringProperty status;

        public InsurancePolicy(int id, String policyNum, String vehicleReg, String provider,
                               String start, String end, double amount, String status) {
            this.policyId = new SimpleIntegerProperty(id);
            this.policyNumber = new SimpleStringProperty(policyNum);
            this.vehicleReg = new SimpleStringProperty(vehicleReg);
            this.provider = new SimpleStringProperty(provider);
            this.startDate = new SimpleStringProperty(start);
            this.endDate = new SimpleStringProperty(end);
            this.coverageAmount = new SimpleDoubleProperty(amount);
            this.status = new SimpleStringProperty(status);
        }

        public SimpleIntegerProperty policyIdProperty() { return policyId; }
        public SimpleStringProperty policyNumberProperty() { return policyNumber; }
        public SimpleStringProperty vehicleRegProperty() { return vehicleReg; }
        public SimpleStringProperty providerProperty() { return provider; }
        public SimpleStringProperty startDateProperty() { return startDate; }
        public SimpleStringProperty endDateProperty() { return endDate; }
        public SimpleDoubleProperty coverageAmountProperty() { return coverageAmount; }
        public SimpleStringProperty statusProperty() { return status; }
    }

    @FXML
    public void initialize() {
        policyStatusCombo.getItems().addAll("ACTIVE", "EXPIRED", "CANCELLED", "PENDING");
        policyStatusCombo.setValue("ACTIVE");

        colPolicyId.setCellValueFactory(new PropertyValueFactory<>("policyId"));
        colPolicyNumber.setCellValueFactory(new PropertyValueFactory<>("policyNumber"));
        colVehicleReg.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colProvider.setCellValueFactory(new PropertyValueFactory<>("provider"));
        colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        colCoverageAmount.setCellValueFactory(new PropertyValueFactory<>("coverageAmount"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        if (policyPagination != null) {
            policyPagination.setPageFactory(this::createPage);
        }

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> filterPolicies(newVal));
        }

        if (userNameLabel != null) userNameLabel.setText("Insurance Agent");
        if (versionLabel != null) versionLabel.setText("v1.0.0 | Faculty of ICT");

        if (lastUpdatedLabel != null) {
            lastUpdatedLabel.setText("Last updated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }

        loadVehicles();
        populateEventsContainer();
        loadDashboardData();
        loadPolicies();
        checkDatabaseStatus();
    }

    private void loadVehicles() {
        vehicleComboBox.getItems().clear();
        String sql = "SELECT v.vehicle_id, v.registration_number, v.make, v.model, v.year, " +
                "c.name as owner_name, c.phone as owner_phone " +
                "FROM Vehicle v JOIN Customer c ON v.owner_id = c.customer_id";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String display = rs.getInt("vehicle_id") + " - " + rs.getString("registration_number") +
                        " (" + rs.getString("make") + " " + rs.getString("model") + ")";
                vehicleComboBox.getItems().add(display);
                vehicleList.add(display);
            }
        } catch (SQLException e) {
            statusLabel.setText("Error loading vehicles: " + e.getMessage());
        }
    }

    @FXML
    private void onVehicleSelected() {
        String selected = vehicleComboBox.getValue();
        if (selected == null) return;

        int vehicleId = Integer.parseInt(selected.split(" - ")[0]);

        String sql = "SELECT v.vehicle_id, v.registration_number, v.make, v.model, v.year, " +
                "c.name as owner_name, c.phone as owner_phone, c.email " +
                "FROM Vehicle v JOIN Customer c ON v.owner_id = c.customer_id " +
                "WHERE v.vehicle_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                vehicleRegField.setText(rs.getString("registration_number"));
                ownerNameField.setText(rs.getString("owner_name"));
                ownerPhoneField.setText(rs.getString("owner_phone"));
                statusLabel.setText("Vehicle selected: " + rs.getString("registration_number"));
            }
        } catch (SQLException e) {
            statusLabel.setText("Error loading vehicle details: " + e.getMessage());
        }
    }

    private void populateEventsContainer() {
        if (eventsContainer != null) {
            eventsContainer.getChildren().clear();
            String[] events = {
                    "New policy issued", "Premium payment received", "Customer inquiry handled",
                    "Policy document generated", "Policy renewed", "Expiration reminder sent",
                    "Monthly report generated", "Vehicle verification completed", "Payment processed",
                    "Policy terms updated", "Email notification sent", "Claim filed",
                    "Claim approved", "Document uploaded", "Policy cancelled",
                    "Provider changed", "Schedule updated", "Annual review completed",
                    "Coverage increased", "Premium adjusted", "Customer satisfaction survey"
            };
            for (String event : events) {
                Label eventLabel = new Label(event);
                eventLabel.setStyle("-fx-padding: 5; -fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0;");
                eventLabel.setMaxWidth(Double.MAX_VALUE);
                eventsContainer.getChildren().add(eventLabel);
            }
        }
    }

    private void filterPolicies(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            filteredList.setAll(policyList);
        } else {
            String lowerSearch = searchText.toLowerCase().trim();
            filteredList.clear();
            for (InsurancePolicy p : policyList) {
                if (p.policyNumberProperty().get().toLowerCase().contains(lowerSearch) ||
                        p.vehicleRegProperty().get().toLowerCase().contains(lowerSearch) ||
                        p.providerProperty().get().toLowerCase().contains(lowerSearch)) {
                    filteredList.add(p);
                }
            }
        }
        if (policyPagination != null) {
            policyPagination.setCurrentPageIndex(0);
        }
        updateTablePage();
        int pageCount = (int) Math.ceil(filteredList.size() / (double) ITEMS_PER_PAGE);
        if (policyPagination != null) {
            policyPagination.setPageCount(Math.max(pageCount, 1));
        }
        if (recordCountLabel != null) {
            recordCountLabel.setText(filteredList.size() + " records");
        }
    }

    private javafx.scene.Node createPage(int pageIndex) {
        currentPage = pageIndex;
        updateTablePage();
        return new javafx.scene.layout.AnchorPane();
    }

    private void updateTablePage() {
        int fromIndex = currentPage * ITEMS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ITEMS_PER_PAGE, filteredList.size());
        if (fromIndex <= toIndex && policiesTable != null) {
            policiesTable.setItems(FXCollections.observableArrayList(
                    filteredList.subList(fromIndex, toIndex)
            ));
        }
        int totalPages = (int) Math.ceil(filteredList.size() / (double) ITEMS_PER_PAGE);
        if (pageInfoLabel != null) {
            pageInfoLabel.setText((currentPage + 1) + " of " + Math.max(totalPages, 1));
        }
    }

    private void loadDashboardData() {
        loadActivePoliciesCount();
        loadExpiringPoliciesCount();
        loadTotalInsuredValue();
    }

    private void loadActivePoliciesCount() {
        String sql = "SELECT COUNT(*) as count FROM Insurance WHERE status = 'ACTIVE'";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int count = rs.getInt("count");
                if (activePoliciesLabel != null) activePoliciesLabel.setText(String.valueOf(count));
                if (activeProgress != null) activeProgress.setProgress(Math.min(count / 100.0, 1.0));
            }
        } catch (SQLException e) {
            if (activePoliciesLabel != null) activePoliciesLabel.setText("0");
        }
    }

    private void loadExpiringPoliciesCount() {
        String sql = "SELECT COUNT(*) as count FROM Insurance WHERE end_date < CURRENT_DATE + INTERVAL '30 days' AND status = 'ACTIVE'";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int count = rs.getInt("count");
                if (expiringPoliciesLabel != null) expiringPoliciesLabel.setText(String.valueOf(count));
                if (expiringIndicator != null) expiringIndicator.setProgress(Math.min(count / 50.0, 1.0));
            }
        } catch (SQLException e) {
            if (expiringPoliciesLabel != null) expiringPoliciesLabel.setText("0");
        }
    }

    private void loadTotalInsuredValue() {
        String sql = "SELECT SUM(coverage_amount) as total FROM Insurance WHERE status = 'ACTIVE'";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                double total = rs.getDouble("total");
                if (totalInsuredLabel != null) totalInsuredLabel.setText(String.format("M%.2f", total));
                if (coverageProgress != null) coverageProgress.setProgress(Math.min(total / 1000000.0, 1.0));
            }
        } catch (SQLException e) {
            if (totalInsuredLabel != null) totalInsuredLabel.setText("M0");
        }
    }

    private void loadPolicies() {
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT i.*, v.registration_number FROM Insurance i JOIN Vehicle v ON i.vehicle_id = v.vehicle_id ORDER BY i.end_date")) {
            policyList.clear();
            while (rs.next()) {
                policyList.add(new InsurancePolicy(
                        rs.getInt("insurance_id"),
                        rs.getString("policy_number"),
                        rs.getString("registration_number"),
                        rs.getString("provider"),
                        rs.getDate("start_date").toString(),
                        rs.getDate("end_date").toString(),
                        rs.getDouble("coverage_amount"),
                        rs.getString("status")
                ));
            }
            filteredList.setAll(policyList);
            updateTablePage();
            int pageCount = (int) Math.ceil(policyList.size() / (double) ITEMS_PER_PAGE);
            if (policyPagination != null) {
                policyPagination.setPageCount(Math.max(pageCount, 1));
            }
            if (recordCountLabel != null) {
                recordCountLabel.setText(policyList.size() + " records");
            }
        } catch (SQLException e) {
            if (statusLabel != null) statusLabel.setText("Error loading policies: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddPolicy() {
        System.out.println("=== ADD POLICY BUTTON CLICKED ===");

        String selectedVehicle = vehicleComboBox.getValue();
        String policyNumber = policyNumberField.getText().trim();
        String provider = providerField.getText().trim();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        String coverageAmount = coverageAmountField.getText().trim();
        String status = policyStatusCombo.getValue();

        if (selectedVehicle == null || policyNumber.isEmpty() || provider.isEmpty() ||
                startDate == null || endDate == null || coverageAmount.isEmpty()) {
            if (statusLabel != null) statusLabel.setText("Please fill all fields!");
            System.out.println("Validation failed - missing fields");
            animateStatus();
            return;
        }

        int vehicleId = Integer.parseInt(selectedVehicle.split(" - ")[0]);

        String sql = "INSERT INTO Insurance (vehicle_id, policy_number, provider, start_date, end_date, coverage_amount, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            ps.setString(2, policyNumber);
            ps.setString(3, provider);
            ps.setDate(4, Date.valueOf(startDate));
            ps.setDate(5, Date.valueOf(endDate));
            ps.setDouble(6, Double.parseDouble(coverageAmount));
            ps.setString(7, status);

            int rows = ps.executeUpdate();
            System.out.println("Rows inserted: " + rows);

            if (statusLabel != null) {
                statusLabel.setText("Policy added successfully!");
                statusLabel.setStyle("-fx-text-fill: #2ecc71;");
            }
            handleClearForm();
            loadPolicies();
            loadDashboardData();
            animateStatus();
        } catch (NumberFormatException e) {
            System.out.println("Number format error: " + e.getMessage());
            if (statusLabel != null) statusLabel.setText("Invalid coverage amount!");
            animateStatus();
        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
            if (e.getMessage().contains("unique constraint")) {
                if (statusLabel != null) statusLabel.setText("Policy number already exists!");
            } else {
                if (statusLabel != null) statusLabel.setText("Error: " + e.getMessage());
            }
            animateStatus();
        }
    }

    @FXML
    private void handleSearch() {
        filterPolicies(searchField.getText());
        if (statusLabel != null) {
            statusLabel.setText("Search completed.");
        }
        animateStatus();
    }

    @FXML
    private void handleClearForm() {
        vehicleComboBox.setValue(null);
        ownerNameField.clear();
        ownerPhoneField.clear();
        vehicleRegField.clear();
        policyNumberField.clear();
        providerField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        coverageAmountField.clear();
        policyStatusCombo.setValue("ACTIVE");
        if (statusLabel != null) statusLabel.setText("Form cleared.");
        animateStatus();
    }

    @FXML
    private void handleRefresh() {
        loadPolicies();
        loadDashboardData();
        loadVehicles();
        if (statusLabel != null) statusLabel.setText("Data refreshed!");
        animateStatus();
        if (lastUpdatedLabel != null) {
            lastUpdatedLabel.setText("Last updated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
    }

    @FXML
    private void handleExportPolicies() {
        try {
            String fileName = "insurance_policies_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
            try (FileWriter writer = new FileWriter(new File(fileName))) {
                writer.write("ID,Policy Number,Vehicle Reg,Provider,Start Date,End Date,Coverage Amount,Status\n");
                for (InsurancePolicy p : policyList) {
                    writer.write(String.format("%d,%s,%s,%s,%s,%s,%.2f,%s\n",
                            p.policyIdProperty().get(),
                            p.policyNumberProperty().get(),
                            p.vehicleRegProperty().get(),
                            p.providerProperty().get(),
                            p.startDateProperty().get(),
                            p.endDateProperty().get(),
                            p.coverageAmountProperty().get(),
                            p.statusProperty().get()));
                }
            }
            if (statusLabel != null) statusLabel.setText("Exported to " + fileName);
            animateStatus();
        } catch (IOException e) {
            if (statusLabel != null) statusLabel.setText("Export failed: " + e.getMessage());
        }
    }

    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicle_identification_system/main-view.fxml"));
            Parent dashboard = loader.load();
            MainController mainController = loader.getController();
            mainController.setLoggedInUser("ADMIN", "ADMIN");
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            Scene scene = new Scene(dashboard, 1200, 800);
            stage.setScene(scene);
            stage.setTitle("Vehicle Identification System - Admin Dashboard");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            if (statusLabel != null) statusLabel.setText("Error going back: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicle_identification_system/login-view.fxml"));
            Parent loginView = loader.load();
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            Scene scene = new Scene(loginView, 600, 600);
            stage.setScene(scene);
            stage.setTitle("Vehicle Identification System - Login");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            if (statusLabel != null) statusLabel.setText("Error logging out: " + e.getMessage());
        }
    }

    @FXML
    private void handleExit() {
        javafx.application.Platform.exit();
    }

    @FXML
    private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Insurance Module");
        alert.setContentText("Insurance Management Module v1.0\n\nVehicle Identification System\nFaculty of ICT\n© 2026");
        alert.showAndWait();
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