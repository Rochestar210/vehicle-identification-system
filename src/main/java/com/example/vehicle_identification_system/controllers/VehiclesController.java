package com.example.vehicle_identification_system.controllers;

import com.example.vehicle_identification_system.dao.VehicleDAO;
import com.example.vehicle_identification_system.model.Vehicle;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.TableRow;
import javafx.scene.effect.DropShadow;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Controller for Vehicle Management.
 * Provides CRUD operations for managing vehicle records.
 */
public class VehiclesController {

    @FXML private TableView<Vehicle> vehicleTable;
    @FXML private TableColumn<Vehicle, Integer> colVehicleId;
    @FXML private TableColumn<Vehicle, String> colRegNumber;
    @FXML private TableColumn<Vehicle, String> colMake;
    @FXML private TableColumn<Vehicle, String> colModel;
    @FXML private TableColumn<Vehicle, Integer> colYear;
    @FXML private TextField regField, makeField, modelField, yearField, ownerIdField;
    @FXML private Label statusLabel;
    @FXML private Button fancyButton;

    private VehicleDAO vehicleDAO = new VehicleDAO();
    private ObservableList<Vehicle> vehicleList = FXCollections.observableArrayList();

    /**
     * Initializes the controller.
     * Sets up table columns, visual effects, and loads vehicle data.
     */
    @FXML
    public void initialize() {
        colVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colRegNumber.setCellValueFactory(new PropertyValueFactory<>("registrationNumber"));
        colMake.setCellValueFactory(new PropertyValueFactory<>("make"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));

        // DropShadow effect for fancy button (if exists)
        if (fancyButton != null) {
            DropShadow dropShadow = new DropShadow();
            dropShadow.setRadius(5.0);
            dropShadow.setOffsetX(3.0);
            dropShadow.setOffsetY(3.0);
            fancyButton.setEffect(dropShadow);

            // FadeTransition effect
            FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1.5), fancyButton);
            fadeTransition.setFromValue(1.0);
            fadeTransition.setToValue(0.3);
            fadeTransition.setCycleCount(FadeTransition.INDEFINITE);
            fadeTransition.setAutoReverse(true);
            fadeTransition.play();

            // Tooltip
            Tooltip tooltip = new Tooltip("Click to register a new vehicle");
            Tooltip.install(fancyButton, tooltip);
        }

        // Table row hover effect
        vehicleTable.setRowFactory(tv -> {
            TableRow<Vehicle> row = new TableRow<>();
            row.setOnMouseEntered(e -> row.setStyle("-fx-background-color: #d5f5e3;"));
            row.setOnMouseExited(e -> row.setStyle(""));
            return row;
        });

        loadVehicles();
    }

    /**
     * Handles adding a new vehicle to the database.
     * Validates input fields and shows a progress indicator during the operation.
     */
    @FXML
    private void handleAddVehicle() {
        String regNumber = regField.getText().trim();
        String make = makeField.getText().trim();
        String model = modelField.getText().trim();
        String yearText = yearField.getText().trim();
        String ownerIdText = ownerIdField.getText().trim();

        if (regNumber.isEmpty() || make.isEmpty() || yearText.isEmpty()) {
            showAlert("Error", "Please fill required fields (Registration, Make, Year)!", Alert.AlertType.ERROR);
            return;
        }

        try {
            int year = Integer.parseInt(yearText);
            int ownerId = ownerIdText.isEmpty() ? 1 : Integer.parseInt(ownerIdText);

            vehicleDAO.addVehicle(regNumber, make, model, year, ownerId);
            showAlert("Success", "Vehicle added successfully!", Alert.AlertType.INFORMATION);
            loadVehicles();
            clearFields();
        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid number format! Year and Owner ID must be numbers.", Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showAlert("Error", "Database error: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Refreshes the vehicle table with the latest data from the database.
     */
    @FXML
    private void handleRefresh() {
        loadVehicles();
        statusLabel.setText("Data refreshed!");
    }

    /**
     * Loads all vehicles from the database into the table view.
     */
    private void loadVehicles() {
        try {
            vehicleList.clear();
            vehicleList.addAll(vehicleDAO.getAllVehicles());
            vehicleTable.setItems(vehicleList);
            statusLabel.setText("Loaded " + vehicleList.size() + " vehicles");
        } catch (SQLException e) {
            statusLabel.setText("Error loading vehicles: " + e.getMessage());
        }
    }

    /**
     * Clears all input fields in the vehicle registration form.
     */
    private void clearFields() {
        regField.clear();
        makeField.clear();
        modelField.clear();
        yearField.clear();
        ownerIdField.clear();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        statusLabel.setText(message);
    }

    /**
     * Navigates back to the Admin Dashboard.
     */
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
            statusLabel.setText("Error going back: " + e.getMessage());
        }
    }

    /**
     * Logs out the current user and returns to the login screen.
     */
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
            statusLabel.setText("Error logging out: " + e.getMessage());
        }
    }
}