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

public class WorkshopDashboardController {

    @FXML private Label technicianLabel;
    @FXML private Label lastUpdatedLabel;
    @FXML private Label statusLabel;
    @FXML private Label footerStatusLabel;
    @FXML private Label dbStatusLabel;
    @FXML private Label versionLabel;

    // KPI Labels
    @FXML private Label servicesTodayLabel;
    @FXML private Label pendingServicesLabel;
    @FXML private Label revenueLabel;
    @FXML private ProgressBar todayProgress;
    @FXML private ProgressIndicator pendingIndicator;
    @FXML private ProgressBar revenueProgress;

    // Vehicle Selection
    @FXML private ComboBox<String> vehicleComboBox;
    @FXML private TextField serviceVehicleField;
    @FXML private TextField vehicleRegField;

    // Owner Details Labels
    @FXML private Label ownerNameLabel;
    @FXML private Label ownerPhoneLabel;
    @FXML private Label ownerEmailLabel;
    @FXML private Label ownerAddressLabel;

    // Service Form
    @FXML private ComboBox<String> serviceTypeCombo;
    @FXML private DatePicker serviceDatePicker;
    @FXML private TextField serviceCostField;
    @FXML private TextArea serviceDescField;

    // Table
    @FXML private TableView<ServiceRecord> pendingJobsTable;
    @FXML private TableColumn<ServiceRecord, Integer> colJobId;
    @FXML private TableColumn<ServiceRecord, String> colJobVehicle;
    @FXML private TableColumn<ServiceRecord, String> colJobType;
    @FXML private TableColumn<ServiceRecord, String> colJobDate;
    @FXML private TableColumn<ServiceRecord, Double> colJobCost;
    @FXML private TableColumn<ServiceRecord, String> colJobStatus;
    @FXML private TableColumn<ServiceRecord, String> colJobDesc;

    @FXML private TextField serviceSearchField;
    @FXML private Pagination servicePagination;
    @FXML private Label serviceCountLabel;
    @FXML private Label servicePageInfo;
    @FXML private VBox queueContainer;

    private ObservableList<ServiceRecord> serviceList = FXCollections.observableArrayList();
    private ObservableList<ServiceRecord> filteredServiceList = FXCollections.observableArrayList();
    private int currentPage = 0;
    private final int ITEMS_PER_PAGE = 8;

    // Store vehicle data
    private ObservableList<String> vehicleList = FXCollections.observableArrayList();
    private int selectedVehicleId = -1;

    public static class ServiceRecord {
        private final SimpleIntegerProperty serviceId;
        private final SimpleStringProperty vehicleReg;
        private final SimpleStringProperty serviceType;
        private final SimpleStringProperty serviceDate;
        private final SimpleDoubleProperty cost;
        private final SimpleStringProperty status;
        private final SimpleStringProperty description;

        public ServiceRecord(int id, String vehicleReg, String type, String date, double cost, String status, String description) {
            this.serviceId = new SimpleIntegerProperty(id);
            this.vehicleReg = new SimpleStringProperty(vehicleReg);
            this.serviceType = new SimpleStringProperty(type);
            this.serviceDate = new SimpleStringProperty(date);
            this.cost = new SimpleDoubleProperty(cost);
            this.status = new SimpleStringProperty(status);
            this.description = new SimpleStringProperty(description);
        }

        public SimpleIntegerProperty serviceIdProperty() { return serviceId; }
        public SimpleStringProperty vehicleRegProperty() { return vehicleReg; }
        public SimpleStringProperty serviceTypeProperty() { return serviceType; }
        public SimpleStringProperty serviceDateProperty() { return serviceDate; }
        public SimpleDoubleProperty costProperty() { return cost; }
        public SimpleStringProperty statusProperty() { return status; }
        public SimpleStringProperty descriptionProperty() { return description; }

        public int getServiceId() { return serviceId.get(); }
        public String getVehicleReg() { return vehicleReg.get(); }
        public String getServiceType() { return serviceType.get(); }
        public String getServiceDate() { return serviceDate.get(); }
        public double getCost() { return cost.get(); }
        public String getStatus() { return status.get(); }
        public String getDescription() { return description.get(); }
    }

    @FXML
    public void initialize() {
        // Setup table columns
        colJobId.setCellValueFactory(new PropertyValueFactory<>("serviceId"));
        colJobVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colJobType.setCellValueFactory(new PropertyValueFactory<>("serviceType"));
        colJobDate.setCellValueFactory(new PropertyValueFactory<>("serviceDate"));
        colJobCost.setCellValueFactory(new PropertyValueFactory<>("cost"));
        colJobStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colJobDesc.setCellValueFactory(new PropertyValueFactory<>("description"));

        if (servicePagination != null) {
            servicePagination.setPageFactory(this::createPage);
        }

        if (serviceSearchField != null) {
            serviceSearchField.textProperty().addListener((obs, oldVal, newVal) -> filterServices(newVal));
        }

        // Set default date
        if (serviceDatePicker != null) {
            serviceDatePicker.setValue(LocalDate.now());
        }

        if (technicianLabel != null) technicianLabel.setText("Lead Technician");
        if (versionLabel != null) versionLabel.setText("v1.0.0 | Faculty of ICT");

        if (lastUpdatedLabel != null) {
            lastUpdatedLabel.setText("Last updated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }

        populateQueueContainer();
        loadVehicles();
        loadDashboardData();
        loadServices();
        checkDatabaseStatus();
    }

    private void loadVehicles() {
        vehicleList.clear();
        String sql = "SELECT v.vehicle_id, v.registration_number, v.make, v.model, v.year, " +
                "c.customer_id, c.name, c.phone, c.email, c.address " +
                "FROM Vehicle v " +
                "LEFT JOIN Customer c ON v.owner_id = c.customer_id " +
                "ORDER BY v.registration_number";

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String display = rs.getString("vehicle_id") + " - " +
                        rs.getString("registration_number") + " (" +
                        rs.getString("make") + " " + rs.getString("model") + ")";
                vehicleList.add(display);
            }

            if (vehicleComboBox != null) {
                vehicleComboBox.setItems(vehicleList);
            }
        } catch (SQLException e) {
            setStatus("Error loading vehicles: " + e.getMessage(), "error");
        }
    }

    @FXML
    private void refreshVehicles() {
        loadVehicles();
        setStatus("Vehicle list refreshed!", "success");
    }

    @FXML
    private void onVehicleSelected() {
        String selected = vehicleComboBox.getValue();
        if (selected == null || selected.isEmpty()) return;

        // Extract vehicle ID from selection
        String vehicleIdStr = selected.split(" - ")[0];
        selectedVehicleId = Integer.parseInt(vehicleIdStr);

        // Load vehicle and owner details
        String sql = "SELECT v.vehicle_id, v.registration_number, v.make, v.model, v.year, " +
                "c.customer_id, c.name, c.phone, c.email, c.address " +
                "FROM Vehicle v " +
                "LEFT JOIN Customer c ON v.owner_id = c.customer_id " +
                "WHERE v.vehicle_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedVehicleId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // Fill vehicle fields
                if (serviceVehicleField != null) {
                    serviceVehicleField.setText(String.valueOf(selectedVehicleId));
                }
                if (vehicleRegField != null) {
                    vehicleRegField.setText(rs.getString("registration_number"));
                }

                // Fill owner details
                String ownerName = rs.getString("name");
                String phone = rs.getString("phone");
                String email = rs.getString("email");
                String address = rs.getString("address");

                if (ownerNameLabel != null) ownerNameLabel.setText(ownerName != null ? ownerName : "—");
                if (ownerPhoneLabel != null) ownerPhoneLabel.setText(phone != null ? phone : "—");
                if (ownerEmailLabel != null) ownerEmailLabel.setText(email != null ? email : "—");
                if (ownerAddressLabel != null) ownerAddressLabel.setText(address != null ? address : "—");

                setStatus("Selected: " + rs.getString("registration_number") +
                        (ownerName != null ? " - Owner: " + ownerName : ""), "info");
            }
        } catch (SQLException e) {
            setStatus("Error loading vehicle details: " + e.getMessage(), "error");
        }
    }

    private void populateQueueContainer() {
        if (queueContainer != null) {
            queueContainer.getChildren().clear();
            String[] queueItems = {
                    "🔄 Oil Change - Toyota Camry (ABC-1234) - In Progress",
                    "⏳ Brake Service - Honda Civic (XYZ-5678) - Waiting",
                    "📅 Tire Rotation - Ford Focus (DEF-9012) - Scheduled",
                    "🔧 Engine Diagnostic - BMW X5 (GHI-3456) - In Progress",
                    "⚙️ Transmission Service - Mercedes C200 - Waiting"
            };
            for (String item : queueItems) {
                Label queueLabel = new Label(item);
                queueLabel.setStyle("-fx-padding: 8; -fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0; -fx-font-size: 12px;");
                queueLabel.setMaxWidth(Double.MAX_VALUE);
                queueContainer.getChildren().add(queueLabel);
            }
        }
    }

    private void filterServices(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            filteredServiceList.setAll(serviceList);
        } else {
            String lowerSearch = searchText.toLowerCase().trim();
            filteredServiceList.clear();
            for (ServiceRecord s : serviceList) {
                if (s.getVehicleReg().toLowerCase().contains(lowerSearch) ||
                        s.getServiceType().toLowerCase().contains(lowerSearch)) {
                    filteredServiceList.add(s);
                }
            }
        }
        if (servicePagination != null) {
            servicePagination.setCurrentPageIndex(0);
        }
        updateTablePage();
        int pageCount = (int) Math.ceil(filteredServiceList.size() / (double) ITEMS_PER_PAGE);
        if (servicePagination != null) {
            servicePagination.setPageCount(Math.max(pageCount, 1));
        }
        if (serviceCountLabel != null) {
            serviceCountLabel.setText(filteredServiceList.size() + " records");
        }
    }

    private javafx.scene.Node createPage(int pageIndex) {
        currentPage = pageIndex;
        updateTablePage();
        return new javafx.scene.layout.AnchorPane();
    }

    private void updateTablePage() {
        int fromIndex = currentPage * ITEMS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ITEMS_PER_PAGE, filteredServiceList.size());
        if (fromIndex <= toIndex && pendingJobsTable != null) {
            pendingJobsTable.setItems(FXCollections.observableArrayList(
                    filteredServiceList.subList(fromIndex, toIndex)
            ));
        }
        int totalPages = (int) Math.ceil(filteredServiceList.size() / (double) ITEMS_PER_PAGE);
        if (servicePageInfo != null) {
            servicePageInfo.setText((currentPage + 1) + " of " + Math.max(totalPages, 1));
        }
    }

    private void loadDashboardData() {
        loadServicesToday();
        loadPendingCount();
        loadMonthlyRevenue();
    }

    private void loadServicesToday() {
        String sql = "SELECT COUNT(*) as count FROM Service WHERE service_date = CURRENT_DATE";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int count = rs.getInt("count");
                if (servicesTodayLabel != null) servicesTodayLabel.setText(String.valueOf(count));
                if (todayProgress != null) todayProgress.setProgress(Math.min(count / 20.0, 1.0));
            }
        } catch (SQLException e) {
            if (servicesTodayLabel != null) servicesTodayLabel.setText("0");
        }
    }

    private void loadPendingCount() {
        if (pendingServicesLabel != null) pendingServicesLabel.setText("0");
        if (pendingIndicator != null) pendingIndicator.setProgress(0);
    }

    private void loadMonthlyRevenue() {
        String sql = "SELECT COALESCE(SUM(cost), 0) as total FROM Service WHERE service_date >= date('now', 'start of month')";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                double total = rs.getDouble("total");
                if (revenueLabel != null) revenueLabel.setText(String.format("M%.2f", total));
                if (revenueProgress != null) revenueProgress.setProgress(Math.min(total / 50000.0, 1.0));
            }
        } catch (SQLException e) {
            if (revenueLabel != null) revenueLabel.setText("M0.00");
        }
    }

    private void loadServices() {
        serviceList.clear();
        String sql = "SELECT s.service_id, v.registration_number, s.service_type, s.service_date, s.cost, s.description " +
                "FROM Service s JOIN Vehicle v ON s.vehicle_id = v.vehicle_id " +
                "ORDER BY s.service_date DESC";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                serviceList.add(new ServiceRecord(
                        rs.getInt("service_id"),
                        rs.getString("registration_number"),
                        rs.getString("service_type"),
                        rs.getDate("service_date").toString(),
                        rs.getDouble("cost"),
                        "Completed",
                        rs.getString("description") != null ? rs.getString("description") : ""
                ));
            }
            filteredServiceList.setAll(serviceList);
            updateTablePage();
            int pageCount = (int) Math.ceil(serviceList.size() / (double) ITEMS_PER_PAGE);
            if (servicePagination != null) {
                servicePagination.setPageCount(Math.max(pageCount, 1));
            }
            if (serviceCountLabel != null) {
                serviceCountLabel.setText(serviceList.size() + " records");
            }
        } catch (SQLException e) {
            setStatus("Error loading services: " + e.getMessage(), "error");
        }
    }

    @FXML
    private void addService() {
        // Validate vehicle is selected
        if (selectedVehicleId == -1) {
            showAlert("No Vehicle Selected", "Please select a vehicle from the dropdown first!", Alert.AlertType.WARNING);
            return;
        }

        String serviceType = serviceTypeCombo.getValue();
        LocalDate serviceDate = serviceDatePicker.getValue();
        String costText = serviceCostField.getText().trim();
        String description = serviceDescField.getText().trim();

        if (serviceType == null || serviceType.isEmpty()) {
            showAlert("Missing Information", "Please select a Service Type!", Alert.AlertType.WARNING);
            return;
        }
        if (serviceDate == null) {
            showAlert("Missing Information", "Please select a Service Date!", Alert.AlertType.WARNING);
            return;
        }
        if (costText.isEmpty()) {
            showAlert("Missing Information", "Please enter the Cost!", Alert.AlertType.WARNING);
            return;
        }

        double cost;
        try {
            cost = Double.parseDouble(costText);
        } catch (NumberFormatException e) {
            showAlert("Invalid Input", "Please enter a valid cost amount!", Alert.AlertType.ERROR);
            return;
        }

        String sql = "INSERT INTO Service (vehicle_id, service_date, service_type, description, cost) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedVehicleId);
            ps.setDate(2, Date.valueOf(serviceDate));
            ps.setString(3, serviceType);
            ps.setString(4, description);
            ps.setDouble(5, cost);

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                showAlert("Success", "Service added successfully!", Alert.AlertType.INFORMATION);
                setStatus("Service added successfully!", "success");
                clearForm();
                loadServices();
                loadDashboardData();
            }
        } catch (SQLException e) {
            showAlert("Database Error", "Error: " + e.getMessage(), Alert.AlertType.ERROR);
            setStatus("Error: " + e.getMessage(), "error");
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        setStatus("Form cleared.", "info");
    }

    @FXML
    private void refreshDashboard() {
        loadVehicles();
        loadServices();
        loadDashboardData();
        setStatus("All data refreshed!", "success");
        if (lastUpdatedLabel != null) {
            lastUpdatedLabel.setText("Last updated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
    }

    @FXML
    private void handleExportServices() {
        try {
            String fileName = "service_records_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
            try (FileWriter writer = new FileWriter(new File(fileName))) {
                writer.write("ID,Vehicle,Service Type,Date,Cost (M),Description,Status\n");
                for (ServiceRecord s : serviceList) {
                    writer.write(String.format("%d,%s,%s,%s,%.2f,\"%s\",%s\n",
                            s.getServiceId(),
                            s.getVehicleReg(),
                            s.getServiceType(),
                            s.getServiceDate(),
                            s.getCost(),
                            s.getDescription().replace("\"", "\"\""),
                            s.getStatus()));
                }
            }
            setStatus("Exported to " + fileName, "success");
        } catch (IOException e) {
            setStatus("Export failed: " + e.getMessage(), "error");
        }
    }

    @FXML
    private void goBack() {
        try {
            String[] possiblePaths = {
                    "/com/example/vehicle_identification_system/admin-dashboard-view.fxml",
                    "/com/example/vehicle_identification_system/main-view.fxml",
                    "/com/example/vehicle_identification_system/dashboard-view.fxml"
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
                Scene scene = new Scene(dashboard, 1200, 800);
                stage.setScene(scene);
                stage.setTitle("Vehicle Identification System - Admin Dashboard");
                stage.show();
            } else {
                Stage stage = (Stage) statusLabel.getScene().getWindow();
                stage.close();
            }
        } catch (IOException e) {
            setStatus("Error going back: " + e.getMessage(), "error");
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
            setStatus("Error logging out: " + e.getMessage(), "error");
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
        alert.setHeaderText("Workshop Module");
        alert.setContentText("Workshop Service Module v1.0\n\nVehicle Identification System\nFaculty of ICT\n© 2026");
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

    private void clearForm() {
        if (vehicleComboBox != null) vehicleComboBox.setValue(null);
        if (serviceVehicleField != null) serviceVehicleField.clear();
        if (vehicleRegField != null) vehicleRegField.clear();
        if (serviceTypeCombo != null) serviceTypeCombo.setValue(null);
        if (serviceDatePicker != null) serviceDatePicker.setValue(LocalDate.now());
        if (serviceCostField != null) serviceCostField.clear();
        if (serviceDescField != null) serviceDescField.clear();

        // Clear owner details
        if (ownerNameLabel != null) ownerNameLabel.setText("—");
        if (ownerPhoneLabel != null) ownerPhoneLabel.setText("—");
        if (ownerEmailLabel != null) ownerEmailLabel.setText("—");
        if (ownerAddressLabel != null) ownerAddressLabel.setText("—");

        selectedVehicleId = -1;
    }

    private void setStatus(String message, String type) {
        if (statusLabel != null) {
            statusLabel.setText(message);
            switch (type) {
                case "success":
                    statusLabel.setStyle("-fx-text-fill: #2ecc71; -fx-background-color: #EAF7EF;");
                    break;
                case "error":
                    statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-background-color: #FDF0EF;");
                    break;
                default:
                    statusLabel.setStyle("-fx-text-fill: #3498db; -fx-background-color: #E8F4FD;");
                    break;
            }
        }
        if (footerStatusLabel != null) footerStatusLabel.setText(message);

        // Auto-clear after 3 seconds
        new Thread(() -> {
            try {
                Thread.sleep(3000);
                javafx.application.Platform.runLater(() -> {
                    if (statusLabel != null && !statusLabel.getText().contains("Error")) {
                        statusLabel.setText("System Ready");
                        statusLabel.setStyle("-fx-text-fill: #27AE60; -fx-background-color: #EAF7EF;");
                    }
                });
            } catch (InterruptedException e) {
                // Ignore
            }
        }).start();
    }
}