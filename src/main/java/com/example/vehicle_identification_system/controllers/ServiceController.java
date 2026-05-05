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

/**
 * Controller for Service History Management.
 * Handles vehicle service records for workshop personnel.
 *
 * <p>This controller manages the service history interface of the Vehicle
 * Identification System. It allows workshop staff to record new services
 * and view the service history of vehicles.</p>
 *
 * <p>Features include:</p>
 * <ul>
 *   <li>Recording new service records for vehicles</li>
 *   <li>Viewing all service records in a table</li>
 *   <li>Displaying service cost formatted in Maloti (M)</li>
 *   <li>Refreshing data from the database</li>
 * </ul>
 *
 * @author Your Name
 * @version 1.0
 * @since 2024
 * @see com.example.vehicle_identification_system.database.ConnectionManager
 */
public class ServiceController {

    // ==================== FXML UI COMPONENTS ====================

    @FXML private TextField serviceVehicleField;
    @FXML private TextField serviceTypeField;
    @FXML private TextField serviceCostField;
    @FXML private DatePicker serviceDatePicker;
    @FXML private TextArea serviceDescField;
    @FXML private TableView<ServiceRecord> serviceTable;
    @FXML private TableColumn<ServiceRecord, Integer> colServiceId;
    @FXML private TableColumn<ServiceRecord, Integer> colServiceVehicle;
    @FXML private TableColumn<ServiceRecord, String> colServiceDate;
    @FXML private TableColumn<ServiceRecord, String> colServiceType;
    @FXML private TableColumn<ServiceRecord, String> colServiceDesc;
    @FXML private TableColumn<ServiceRecord, String> colServiceCost;
    @FXML private Label statusLabel;

    // ==================== DATA MODELS ====================

    private ObservableList<ServiceRecord> serviceData = FXCollections.observableArrayList();

    /**
     * Inner class representing a service record.
     * Stores all information about a vehicle's service.
     *
     * @author Your Name
     * @version 1.0
     */
    public static class ServiceRecord {
        private final SimpleIntegerProperty serviceId;
        private final SimpleIntegerProperty vehicleId;
        private final SimpleStringProperty serviceDate;
        private final SimpleStringProperty serviceType;
        private final SimpleStringProperty description;
        private final SimpleDoubleProperty cost;

        /**
         * Constructs a ServiceRecord with the specified parameters.
         *
         * @param id        Unique identifier for the service record
         * @param vehicleId ID of the vehicle being serviced
         * @param date      Date of the service
         * @param type      Type of service performed
         * @param desc      Detailed description of the service
         * @param cost      Cost of the service in Maloti
         */
        public ServiceRecord(int id, int vehicleId, String date, String type, String desc, double cost) {
            this.serviceId = new SimpleIntegerProperty(id);
            this.vehicleId = new SimpleIntegerProperty(vehicleId);
            this.serviceDate = new SimpleStringProperty(date);
            this.serviceType = new SimpleStringProperty(type);
            this.description = new SimpleStringProperty(desc);
            this.cost = new SimpleDoubleProperty(cost);
        }

        public SimpleIntegerProperty serviceIdProperty() { return serviceId; }
        public SimpleIntegerProperty vehicleIdProperty() { return vehicleId; }
        public SimpleStringProperty serviceDateProperty() { return serviceDate; }
        public SimpleStringProperty serviceTypeProperty() { return serviceType; }
        public SimpleStringProperty descriptionProperty() { return description; }
        public SimpleDoubleProperty costProperty() { return cost; }

        public int getServiceId() { return serviceId.get(); }
        public int getVehicleId() { return vehicleId.get(); }
        public String getServiceDate() { return serviceDate.get(); }
        public String getServiceType() { return serviceType.get(); }
        public String getDescription() { return description.get(); }
        public double getCost() { return cost.get(); }
    }

    // ==================== INITIALIZATION ====================

    /**
     * Initializes the controller.
     * Sets up table columns and loads initial service data.
     */
    @FXML
    public void initialize() {
        setupServiceTable();
        loadServices();
    }

    /**
     * Sets up the service table columns and cell value factories.
     * Formats the cost column to display Maloti currency.
     */
    private void setupServiceTable() {
        colServiceId.setCellValueFactory(new PropertyValueFactory<>("serviceId"));
        colServiceVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colServiceDate.setCellValueFactory(new PropertyValueFactory<>("serviceDate"));
        colServiceType.setCellValueFactory(new PropertyValueFactory<>("serviceType"));
        colServiceDesc.setCellValueFactory(new PropertyValueFactory<>("description"));

        // Format cost as Maloti (M)
        colServiceCost.setCellValueFactory(cellData -> {
            double cost = cellData.getValue().getCost();
            return new SimpleStringProperty(String.format("M%.2f", cost));
        });

        serviceTable.setItems(serviceData);
    }

    // ==================== BUTTON HANDLERS ====================

    /**
     * Handles adding a new service record to the database.
     * Validates input fields and shows appropriate status messages.
     */
    @FXML
    private void handleAddService() {
        String vehicleId = serviceVehicleField.getText();
        LocalDate date = serviceDatePicker.getValue();
        String type = serviceTypeField.getText();
        String cost = serviceCostField.getText();
        String description = serviceDescField.getText();

        if (vehicleId.isEmpty() || date == null || type.isEmpty() || cost.isEmpty()) {
            statusLabel.setText("Please fill required fields!");
            return;
        }

        String sql = "INSERT INTO Service (vehicle_id, service_date, service_type, description, cost) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(vehicleId));
            ps.setDate(2, Date.valueOf(date));
            ps.setString(3, type);
            ps.setString(4, description);
            ps.setDouble(5, Double.parseDouble(cost));
            ps.executeUpdate();
            statusLabel.setText("Service recorded successfully!");
            clearFields();
            loadServices();
        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid vehicle ID or cost format!");
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    /**
     * Loads all service records from the database into the table view.
     * Orders records by service date in descending order (newest first).
     */
    private void loadServices() {
        serviceData.clear();
        String sql = "SELECT * FROM Service ORDER BY service_date DESC";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                serviceData.add(new ServiceRecord(
                        rs.getInt("service_id"),
                        rs.getInt("vehicle_id"),
                        rs.getDate("service_date").toString(),
                        rs.getString("service_type"),
                        rs.getString("description"),
                        rs.getDouble("cost")
                ));
            }
            statusLabel.setText("Loaded " + serviceData.size() + " service records");
        } catch (Exception e) {
            statusLabel.setText("Error loading services: " + e.getMessage());
        }
    }

    /**
     * Refreshes the service table with the latest data from the database.
     */
    @FXML
    private void handleRefresh() {
        loadServices();
        statusLabel.setText("Data refreshed!");
    }

    /**
     * Clears all input fields in the service form.
     */
    private void clearFields() {
        serviceVehicleField.clear();
        serviceDatePicker.setValue(null);
        serviceTypeField.clear();
        serviceCostField.clear();
        serviceDescField.clear();
    }

    // ==================== NAVIGATION METHODS ====================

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
                    ((MainController) controller).setLoggedInUser("WORKSHOP", "WORKSHOP");
                } else if (controller instanceof AdminDashboardController) {
                    // If you have an AdminDashboardController, you can set user info here
                    // ((AdminDashboardController) controller).setUserInfo("WORKSHOP", "WORKSHOP", 1);
                }

                Stage stage = (Stage) statusLabel.getScene().getWindow();
                Scene scene = new Scene(dashboard, 1200, 800);
                stage.setScene(scene);
                stage.setTitle("Vehicle Identification System - Workshop Dashboard");
                stage.show();
                statusLabel.setText("Returning to dashboard...");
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
     * Alternative simple goBack method - just closes the current window.
     * Use this if the above doesn't work.
     */
    @FXML
    private void goBackSimple() {
        Stage stage = (Stage) statusLabel.getScene().getWindow();
        stage.close();
        statusLabel.setText("Service management closed.");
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
     * @param title   The alert title
     * @param message The alert message
     * @param type    The alert type (ERROR, INFORMATION, WARNING)
     */
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}