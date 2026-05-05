package com.example.vehicle_identification_system.controllers;

import com.example.vehicle_identification_system.dao.CustomerDAO;
import com.example.vehicle_identification_system.dao.VehicleDAO;
import com.example.vehicle_identification_system.database.ConnectionManager;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.VBox;
import javafx.util.Callback;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class DummyController {

    @FXML private ScrollPane scrollPane;
    @FXML private VBox dummyItemsContainer;
    @FXML private Pagination pagination;
    @FXML private Label pageInfoLabel;
    @FXML private Label javaVersionLabel;
    @FXML private Label dbStatusLabel;
    @FXML private Label totalCustomersLabel;
    @FXML private Label totalVehiclesLabel;
    @FXML private Label totalServicesLabel;
    @FXML private Label totalReportsLabel;
    @FXML private BarChart<String, Number> vehicleChart;
    @FXML private PieChart serviceChart;

    private CustomerDAO customerDAO = new CustomerDAO();
    private VehicleDAO vehicleDAO = new VehicleDAO();

    private String[] dummyItems = {
            "Toyota Camry 2020", "Honda Civic 2021", "Ford Focus 2019",
            "BMW X5 2022", "Mercedes C200", "Audi A4 2021",
            "Volkswagen Golf", "Hyundai Tucson", "Kia Sportage",
            "Nissan Qashqai", "Mazda CX5", "Subaru Outback",
            "Lexus RX350", "Volvo XC60", "Jeep Wrangler",
            "Land Rover Discovery", "Porsche Cayenne", "Tesla Model 3",
            "Ford Mustang", "Chevrolet Camaro", "Dodge Charger",
            "Ferrari F8", "Lamborghini Urus", "Rolls Royce Phantom"
    };

    @FXML
    public void initialize() {
        // Populate ScrollPane
        for (String item : dummyItems) {
            Label label = new Label(item);
            label.setStyle("-fx-padding: 5; -fx-border-color: #ccc; -fx-border-width: 0 0 1 0;");
            label.setMaxWidth(Double.MAX_VALUE);
            dummyItemsContainer.getChildren().add(label);
        }

        // Setup Pagination
        pagination.setPageFactory(new Callback<Integer, Node>() {
            @Override
            public Node call(Integer pageIndex) {
                return createPage(pageIndex);
            }
        });

        // Set Java version
        javaVersionLabel.setText(System.getProperty("java.version"));

        // Load charts and stats
        loadCharts();
        loadSystemStats();
        checkDatabaseStatus();
    }

    private Node createPage(int pageIndex) {
        VBox pageBox = new VBox(10);
        pageBox.setStyle("-fx-padding: 15;");

        String[] titles = {"Getting Started", "Customer Management", "Vehicle Registration", "Police Module", "Service History"};
        String[] contents = {
                "Welcome to Vehicle Identification System. This application helps manage vehicles, customers, and incidents.",
                "Add, update, and delete customer information. Each customer can own multiple vehicles.",
                "Register vehicles with unique registration numbers. Link vehicles to customers.",
                "Track police reports, accidents, thefts, and violations with fine amounts.",
                "Record service history including service type, date, description, and cost."
        };

        Label title = new Label(titles[pageIndex]);
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label content = new Label(contents[pageIndex]);
        content.setStyle("-fx-font-size: 14px;");
        content.setWrapText(true);

        pageBox.getChildren().addAll(title, content);
        pageInfoLabel.setText("Page " + (pageIndex + 1) + " of 5 - " + titles[pageIndex]);

        return pageBox;
    }

    private void loadCharts() {
        // Load Bar Chart - Vehicles by Make
        Map<String, Integer> vehicleCounts = getVehicleCountsByMake();

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Vehicles");

        for (Map.Entry<String, Integer> entry : vehicleCounts.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        vehicleChart.getData().clear();
        vehicleChart.getData().add(series);

        // Load Pie Chart - Service Costs
        Map<String, Double> serviceCosts = getServiceCosts();

        serviceChart.getData().clear();
        for (Map.Entry<String, Double> entry : serviceCosts.entrySet()) {
            PieChart.Data slice = new PieChart.Data(entry.getKey() + " ($" + entry.getValue() + ")", entry.getValue());
            serviceChart.getData().add(slice);
        }
    }

    private Map<String, Integer> getVehicleCountsByMake() {
        Map<String, Integer> counts = new HashMap<>();
        String sql = "SELECT make, COUNT(*) as count FROM Vehicle GROUP BY make ORDER BY count DESC LIMIT 5";

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                counts.put(rs.getString("make"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            // If no data, use sample data
            counts.put("Toyota", 5);
            counts.put("Honda", 3);
            counts.put("Ford", 2);
            counts.put("BMW", 2);
            counts.put("Mercedes", 1);
        }
        return counts;
    }

    private Map<String, Double> getServiceCosts() {
        Map<String, Double> costs = new HashMap<>();
        String sql = "SELECT service_type, SUM(cost) as total FROM Service GROUP BY service_type";

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                costs.put(rs.getString("service_type"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            // If no data, use sample data
            costs.put("Oil Change", 450.00);
            costs.put("Brake Service", 600.00);
            costs.put("Tire Rotation", 200.00);
            costs.put("Engine Check", 350.00);
        }
        return costs;
    }

    private void loadSystemStats() {
        try {
            int customerCount = customerDAO.getAllCustomers().size();
            int vehicleCount = vehicleDAO.getAllVehicles().size();

            totalCustomersLabel.setText(String.valueOf(customerCount));
            totalVehiclesLabel.setText(String.valueOf(vehicleCount));

            // Get service count
            String serviceSql = "SELECT COUNT(*) as count FROM Service";
            try (Connection conn = ConnectionManager.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(serviceSql)) {
                if (rs.next()) {
                    totalServicesLabel.setText(String.valueOf(rs.getInt("count")));
                }
            }

            // Get report count
            String reportSql = "SELECT COUNT(*) as count FROM PoliceReport";
            try (Connection conn = ConnectionManager.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(reportSql)) {
                if (rs.next()) {
                    totalReportsLabel.setText(String.valueOf(rs.getInt("count")));
                }
            }

        } catch (SQLException e) {
            totalCustomersLabel.setText("N/A");
            totalVehiclesLabel.setText("N/A");
            totalServicesLabel.setText("N/A");
            totalReportsLabel.setText("N/A");
        }
    }

    private void checkDatabaseStatus() {
        try (Connection conn = ConnectionManager.getConnection()) {
            dbStatusLabel.setText("Connected");
            dbStatusLabel.setStyle("-fx-text-fill: #2ecc71;");
        } catch (SQLException e) {
            dbStatusLabel.setText("Disconnected");
            dbStatusLabel.setStyle("-fx-text-fill: #e74c3c;");
        }
    }
}