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
import java.time.format.DateTimeFormatter;

public class InsuranceController {

    // KPI Labels
    @FXML private Label totalPoliciesLabel;
    @FXML private Label activePoliciesLabel;
    @FXML private Label expiredPoliciesLabel;
    @FXML private Label totalPremiumLabel;

    // Form Fields
    @FXML private ComboBox<String> vehicleComboBox;
    @FXML private TextField vehicleIdField;
    @FXML private TextField vehicleRegField;
    @FXML private TextField ownerNameField;
    @FXML private ComboBox<String> insuranceTypeCombo;
    @FXML private ComboBox<String> providerCombo;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextField premiumField;

    // Table
    @FXML private TableView<InsurancePolicy> insuranceTable;
    @FXML private TableColumn<InsurancePolicy, Integer> colPolicyId;
    @FXML private TableColumn<InsurancePolicy, Integer> colVehicleId;
    @FXML private TableColumn<InsurancePolicy, String> colVehicleReg;
    @FXML private TableColumn<InsurancePolicy, String> colOwnerName;
    @FXML private TableColumn<InsurancePolicy, String> colInsuranceType;
    @FXML private TableColumn<InsurancePolicy, String> colProvider;
    @FXML private TableColumn<InsurancePolicy, String> colStartDate;
    @FXML private TableColumn<InsurancePolicy, String> colEndDate;
    @FXML private TableColumn<InsurancePolicy, Double> colPremium;
    @FXML private TableColumn<InsurancePolicy, String> colStatus;

    @FXML private TextField searchField;
    @FXML private Label statusLabel;

    private ObservableList<InsurancePolicy> policyList = FXCollections.observableArrayList();
    private ObservableList<String> vehicleList = FXCollections.observableArrayList();
    private int selectedVehicleId = -1;

    // Inner class for Insurance Policy
    public static class InsurancePolicy {
        private final SimpleIntegerProperty policyId;
        private final SimpleIntegerProperty vehicleId;
        private final SimpleStringProperty vehicleReg;
        private final SimpleStringProperty ownerName;
        private final SimpleStringProperty insuranceType;
        private final SimpleStringProperty provider;
        private final SimpleStringProperty startDate;
        private final SimpleStringProperty endDate;
        private final SimpleDoubleProperty premium;
        private final SimpleStringProperty status;

        public InsurancePolicy(int policyId, int vehicleId, String vehicleReg, String ownerName,
                               String insuranceType, String provider, String startDate,
                               String endDate, double premium, String status) {
            this.policyId = new SimpleIntegerProperty(policyId);
            this.vehicleId = new SimpleIntegerProperty(vehicleId);
            this.vehicleReg = new SimpleStringProperty(vehicleReg);
            this.ownerName = new SimpleStringProperty(ownerName);
            this.insuranceType = new SimpleStringProperty(insuranceType);
            this.provider = new SimpleStringProperty(provider);
            this.startDate = new SimpleStringProperty(startDate);
            this.endDate = new SimpleStringProperty(endDate);
            this.premium = new SimpleDoubleProperty(premium);
            this.status = new SimpleStringProperty(status);
        }

        public SimpleIntegerProperty policyIdProperty() { return policyId; }
        public SimpleIntegerProperty vehicleIdProperty() { return vehicleId; }
        public SimpleStringProperty vehicleRegProperty() { return vehicleReg; }
        public SimpleStringProperty ownerNameProperty() { return ownerName; }
        public SimpleStringProperty insuranceTypeProperty() { return insuranceType; }
        public SimpleStringProperty providerProperty() { return provider; }
        public SimpleStringProperty startDateProperty() { return startDate; }
        public SimpleStringProperty endDateProperty() { return endDate; }
        public SimpleDoubleProperty premiumProperty() { return premium; }
        public SimpleStringProperty statusProperty() { return status; }
    }

    @FXML
    public void initialize() {
        // Setup table columns
        colPolicyId.setCellValueFactory(new PropertyValueFactory<>("policyId"));
        colVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colVehicleReg.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colOwnerName.setCellValueFactory(new PropertyValueFactory<>("ownerName"));
        colInsuranceType.setCellValueFactory(new PropertyValueFactory<>("insuranceType"));
        colProvider.setCellValueFactory(new PropertyValueFactory<>("provider"));
        colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        colPremium.setCellValueFactory(new PropertyValueFactory<>("premium"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Add dropdown items
        insuranceTypeCombo.getItems().addAll(
                "Comprehensive",
                "Third Party",
                "Third Party Fire and Theft",
                "Liability Only",
                "Collision",
                "Personal Injury"
        );

        providerCombo.getItems().addAll(
                "Global Insurance",
                "Alliance Insurance",
                "Premier Assurance",
                "Direct Cover",
                "Shield Insurance",
                "Standard Bank Insurance"
        );

        // Setup vehicle selection listener
        vehicleComboBox.setOnAction(event -> onVehicleSelected());

        // Setup search listener
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> filterPolicies(newVal));
        }

        // Set default dates
        startDatePicker.setValue(LocalDate.now());
        endDatePicker.setValue(LocalDate.now().plusYears(1));

        createTableIfNotExists();
        loadVehiclesFromDatabase();
        loadPolicies();
    }

    private void loadVehiclesFromDatabase() {
        vehicleList.clear();
        String sql = "SELECT v.vehicle_id, v.registration_number, v.make, v.model, v.year, " +
                "c.name as owner_name FROM Vehicle v " +
                "LEFT JOIN Customer c ON v.owner_id = c.customer_id " +
                "ORDER BY v.vehicle_id";

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int vehicleId = rs.getInt("vehicle_id");
                String regNumber = rs.getString("registration_number");
                String make = rs.getString("make");
                String model = rs.getString("model");
                String ownerName = rs.getString("owner_name");

                String display = vehicleId + " - " + regNumber + " (" + make + " " + model + ")";
                if (ownerName != null) {
                    display += " - Owner: " + ownerName;
                }
                vehicleList.add(display);
            }

            vehicleComboBox.setItems(vehicleList);
            if (!vehicleList.isEmpty()) {
                statusLabel.setText("Loaded " + vehicleList.size() + " vehicles");
            } else {
                statusLabel.setText("No vehicles found. Please add vehicles first.");
            }
        } catch (SQLException e) {
            statusLabel.setText("Error loading vehicles: " + e.getMessage());
        }
    }

    @FXML
    private void refreshVehicles() {
        loadVehiclesFromDatabase();
        statusLabel.setText("Vehicle list refreshed!");
    }

    private void onVehicleSelected() {
        String selected = vehicleComboBox.getValue();
        if (selected == null || selected.isEmpty()) {
            return;
        }

        // Extract vehicle ID from selection (format: "ID - REG (MAKE MODEL)")
        String vehicleIdStr = selected.split(" - ")[0];
        selectedVehicleId = Integer.parseInt(vehicleIdStr);

        // Load vehicle and owner details from database
        String sql = "SELECT v.vehicle_id, v.registration_number, v.make, v.model, " +
                "c.customer_id, c.name, c.phone, c.email, c.address " +
                "FROM Vehicle v " +
                "LEFT JOIN Customer c ON v.owner_id = c.customer_id " +
                "WHERE v.vehicle_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedVehicleId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                vehicleIdField.setText(String.valueOf(selectedVehicleId));
                vehicleRegField.setText(rs.getString("registration_number"));
                String ownerName = rs.getString("name");
                ownerNameField.setText(ownerName != null ? ownerName : "No owner assigned");
                statusLabel.setText("Selected: " + rs.getString("registration_number"));
            }
        } catch (SQLException e) {
            statusLabel.setText("Error loading vehicle details: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddPolicy() {
        if (selectedVehicleId == -1) {
            showAlert("Error", "Please select a vehicle first!", Alert.AlertType.ERROR);
            return;
        }

        String insuranceType = insuranceTypeCombo.getValue();
        String provider = providerCombo.getValue();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        String premiumText = premiumField.getText().trim();

        if (insuranceType == null || provider == null ||
                startDate == null || endDate == null || premiumText.isEmpty()) {
            showAlert("Error", "Please fill all required fields!", Alert.AlertType.ERROR);
            return;
        }

        double premium;
        try {
            premium = Double.parseDouble(premiumText);
        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid premium amount!", Alert.AlertType.ERROR);
            return;
        }

        if (endDate.isBefore(startDate)) {
            showAlert("Error", "End date cannot be before start date!", Alert.AlertType.ERROR);
            return;
        }

        String status = endDate.isBefore(LocalDate.now()) ? "Expired" : "Active";

        String sql = "INSERT INTO InsurancePolicy (vehicle_id, insurance_type, provider, start_date, end_date, premium, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedVehicleId);
            ps.setString(2, insuranceType);
            ps.setString(3, provider);
            ps.setDate(4, Date.valueOf(startDate));
            ps.setDate(5, Date.valueOf(endDate));
            ps.setDouble(6, premium);
            ps.setString(7, status);
            ps.executeUpdate();

            showAlert("Success", "Insurance policy added successfully!", Alert.AlertType.INFORMATION);
            clearForm();
            loadPolicies();
        } catch (SQLException e) {
            showAlert("Error", "Database error: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        statusLabel.setText("Form cleared.");
    }

    @FXML
    private void handleRefresh() {
        loadVehiclesFromDatabase();
        loadPolicies();
        statusLabel.setText("Data refreshed!");
    }

    private void filterPolicies(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            insuranceTable.setItems(policyList);
        } else {
            String lowerSearch = searchText.toLowerCase().trim();
            ObservableList<InsurancePolicy> filtered = FXCollections.observableArrayList();
            for (InsurancePolicy p : policyList) {
                if (p.vehicleRegProperty().get().toLowerCase().contains(lowerSearch) ||
                        p.ownerNameProperty().get().toLowerCase().contains(lowerSearch)) {
                    filtered.add(p);
                }
            }
            insuranceTable.setItems(filtered);
        }
    }

    private void loadPolicies() {
        policyList.clear();
        String sql = "SELECT p.*, v.registration_number, c.name as owner_name FROM InsurancePolicy p " +
                "JOIN Vehicle v ON p.vehicle_id = v.vehicle_id " +
                "LEFT JOIN Customer c ON v.owner_id = c.customer_id " +
                "ORDER BY p.policy_id DESC";

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                policyList.add(new InsurancePolicy(
                        rs.getInt("policy_id"),
                        rs.getInt("vehicle_id"),
                        rs.getString("registration_number"),
                        rs.getString("owner_name") != null ? rs.getString("owner_name") : "Unknown",
                        rs.getString("insurance_type"),
                        rs.getString("provider"),
                        rs.getDate("start_date").toString(),
                        rs.getDate("end_date").toString(),
                        rs.getDouble("premium"),
                        rs.getString("status")
                ));
            }
            insuranceTable.setItems(policyList);
            updateStatistics();
            statusLabel.setText("Loaded " + policyList.size() + " policies");
        } catch (SQLException e) {
            statusLabel.setText("Error loading policies: " + e.getMessage());
        }
    }

    private void updateStatistics() {
        int total = policyList.size();
        int active = 0;
        int expired = 0;
        double totalPremium = 0;

        for (InsurancePolicy p : policyList) {
            if ("Active".equals(p.statusProperty().get())) {
                active++;
            } else {
                expired++;
            }
            totalPremium += p.premiumProperty().get();
        }

        totalPoliciesLabel.setText(String.valueOf(total));
        activePoliciesLabel.setText(String.valueOf(active));
        expiredPoliciesLabel.setText(String.valueOf(expired));
        totalPremiumLabel.setText(String.format("M%.2f", totalPremium));
    }

    private void createTableIfNotExists() {
        String sql = """
            CREATE TABLE IF NOT EXISTS InsurancePolicy (
                policy_id SERIAL PRIMARY KEY,
                vehicle_id INTEGER NOT NULL REFERENCES Vehicle(vehicle_id),
                insurance_type VARCHAR(100) NOT NULL,
                provider VARCHAR(100) NOT NULL,
                start_date DATE NOT NULL,
                end_date DATE NOT NULL,
                premium DECIMAL(10,2) NOT NULL,
                status VARCHAR(20) DEFAULT 'Active',
                created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            statusLabel.setText("Database error: " + e.getMessage());
        }
    }

    private void clearForm() {
        vehicleComboBox.setValue(null);
        vehicleIdField.clear();
        vehicleRegField.clear();
        ownerNameField.clear();
        insuranceTypeCombo.setValue(null);
        providerCombo.setValue(null);
        startDatePicker.setValue(LocalDate.now());
        endDatePicker.setValue(LocalDate.now().plusYears(1));
        premiumField.clear();
        selectedVehicleId = -1;
    }

    @FXML
    private void goBack() {
        navigateToPage("/com/example/vehicle_identification_system/admin-dashboard-view.fxml", "Admin Dashboard", 1200, 800);
    }

    @FXML
    private void handleLogout() {
        navigateToPage("/com/example/vehicle_identification_system/login-view.fxml", "Login", 600, 600);
    }

    private void navigateToPage(String fxmlPath, String title, int width, int height) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            Scene scene = new Scene(root, width, height);
            stage.setScene(scene);
            stage.setTitle("Vehicle Identification System - " + title);
            stage.show();
        } catch (IOException e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}