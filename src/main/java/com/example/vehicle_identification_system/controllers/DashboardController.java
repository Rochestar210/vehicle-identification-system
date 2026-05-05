package com.example.vehicle_identification_system.controllers;

import com.example.vehicle_identification_system.dao.CustomerDAO;
import com.example.vehicle_identification_system.dao.VehicleDAO;
import com.example.vehicle_identification_system.database.ConnectionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.sql.Connection;
import java.sql.SQLException;

public class DashboardController {

    @FXML private Label customerCountLabel;
    @FXML private Label vehicleCountLabel;
    @FXML private Label serviceCountLabel;
    @FXML private Label reportCountLabel;
    @FXML private Label dbStatusLabel;

    private CustomerDAO customerDAO = new CustomerDAO();
    private VehicleDAO vehicleDAO = new VehicleDAO();

    @FXML
    public void initialize() {
        refreshStats();
        checkDatabaseStatus();
    }

    private void refreshStats() {
        try {
            int customerCount = customerDAO.getAllCustomers().size();
            int vehicleCount = vehicleDAO.getAllVehicles().size();

            customerCountLabel.setText(String.valueOf(customerCount));
            vehicleCountLabel.setText(String.valueOf(vehicleCount));
            serviceCountLabel.setText("12");
            reportCountLabel.setText("8");

        } catch (SQLException e) {
            customerCountLabel.setText("Error");
            vehicleCountLabel.setText("Error");
        }
    }

    private void checkDatabaseStatus() {
        try (Connection conn = ConnectionManager.getConnection()) {
            dbStatusLabel.setText("✅ Connected");
            dbStatusLabel.setStyle("-fx-text-fill: #2ecc71;");
        } catch (SQLException e) {
            dbStatusLabel.setText("❌ Disconnected");
            dbStatusLabel.setStyle("-fx-text-fill: #e74c3c;");
        }
    }
}