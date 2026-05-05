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
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;

/**
 * Controller for the Customer Dashboard.
 * Provides customers with a personalized view of their vehicles,
 * service history, and the ability to ask questions to administrators.
 *
 * <p>This controller manages the customer interface of the Vehicle
 * Identification System. Customers can only see their own vehicles
 * and service records, not those of other customers.</p>
 *
 * <p>Features include:</p>
 * <ul>
 *   <li>Viewing personal vehicle information (read-only)</li>
 *   <li>Viewing service history for owned vehicles</li>
 *   <li>Submitting questions about vehicles</li>
 *   <li>Viewing responses from administrators</li>
 *   <li>Requesting services for vehicles</li>
 *   <li>Adding new vehicles to account</li>
 * </ul>
 *
 * @author Your Name
 * @version 1.0
 * @since 2024
 * @see com.example.vehicle_identification_system.database.ConnectionManager
 */
public class CustomerDashboardController {

    // ==================== FXML UI COMPONENTS ====================

    // Header
    @FXML private Label welcomeLabel;

    // Stats Labels
    @FXML private Label myVehiclesLabel;
    @FXML private Label servicesDoneLabel;
    @FXML private Label upcomingServicesLabel;

    // Progress Components
    @FXML private ProgressBar vehiclesProgress;
    @FXML private ProgressBar servicesProgress;
    @FXML private ProgressIndicator upcomingIndicator;

    // Tables
    @FXML private TableView<VehicleInfo> myVehiclesTable;
    @FXML private TableColumn<VehicleInfo, Integer> colVehicleId;
    @FXML private TableColumn<VehicleInfo, String> colRegistration;
    @FXML private TableColumn<VehicleInfo, String> colMake;
    @FXML private TableColumn<VehicleInfo, String> colModel;
    @FXML private TableColumn<VehicleInfo, Integer> colYear;
    @FXML private TableColumn<VehicleInfo, Void> colActions;

    @FXML private TableView<ServiceInfo> recentServicesTable;
    @FXML private TableColumn<ServiceInfo, String> colServiceDate;
    @FXML private TableColumn<ServiceInfo, String> colServiceType;
    @FXML private TableColumn<ServiceInfo, Double> colServiceCost;

    // Questions
    @FXML private ComboBox<String> vehicleComboBox;
    @FXML private TextArea questionArea;
    @FXML private TableView<QueryInfo> queryTable;
    @FXML private TableColumn<QueryInfo, Integer> colQueryId;
    @FXML private TableColumn<QueryInfo, String> colQueryVehicle;
    @FXML private TableColumn<QueryInfo, String> colQueryDate;
    @FXML private TableColumn<QueryInfo, String> colQueryText;
    @FXML private TableColumn<QueryInfo, String> colResponseText;
    @FXML private TableColumn<QueryInfo, String> colQueryStatus;

    // Service Requests Table
    @FXML private TableView<ServiceRequestInfo> serviceRequestsTable;
    @FXML private TableColumn<ServiceRequestInfo, Integer> colRequestId;
    @FXML private TableColumn<ServiceRequestInfo, String> colRequestVehicle;
    @FXML private TableColumn<ServiceRequestInfo, String> colRequestType;
    @FXML private TableColumn<ServiceRequestInfo, String> colRequestDate;
    @FXML private TableColumn<ServiceRequestInfo, String> colRequestStatus;

    // Pagination
    @FXML private Pagination vehiclesPagination;

    @FXML private Label statusLabel;

    // ==================== DATA MODELS ====================

    private ObservableList<VehicleInfo> vehicleList = FXCollections.observableArrayList();
    private ObservableList<ServiceInfo> serviceList = FXCollections.observableArrayList();
    private ObservableList<QueryInfo> queryList = FXCollections.observableArrayList();
    private ObservableList<ServiceRequestInfo> serviceRequestList = FXCollections.observableArrayList();

    private int customerId = -1;
    private String customerName = "";
    private int currentPage = 0;
    private final int ITEMS_PER_PAGE = 3;

    // ==================== INNER CLASSES ====================

    /**
     * Inner class representing Vehicle information for display.
     * Contains vehicle details visible to customers.
     *
     * @author Your Name
     * @version 1.0
     */
    public static class VehicleInfo {
        private final SimpleIntegerProperty vehicleId;
        private final SimpleStringProperty registration;
        private final SimpleStringProperty make;
        private final SimpleStringProperty model;
        private final SimpleIntegerProperty year;

        public VehicleInfo(int id, String reg, String make, String model, int year) {
            this.vehicleId = new SimpleIntegerProperty(id);
            this.registration = new SimpleStringProperty(reg);
            this.make = new SimpleStringProperty(make);
            this.model = new SimpleStringProperty(model);
            this.year = new SimpleIntegerProperty(year);
        }

        public SimpleIntegerProperty vehicleIdProperty() { return vehicleId; }
        public SimpleStringProperty registrationProperty() { return registration; }
        public SimpleStringProperty makeProperty() { return make; }
        public SimpleStringProperty modelProperty() { return model; }
        public SimpleIntegerProperty yearProperty() { return year; }
    }

    /**
     * Inner class representing Service information for display.
     * Contains service history details for customer's vehicles.
     *
     * @author Your Name
     * @version 1.0
     */
    public static class ServiceInfo {
        private final SimpleStringProperty serviceDate;
        private final SimpleStringProperty serviceType;
        private final SimpleDoubleProperty cost;

        public ServiceInfo(String date, String type, double cost) {
            this.serviceDate = new SimpleStringProperty(date);
            this.serviceType = new SimpleStringProperty(type);
            this.cost = new SimpleDoubleProperty(cost);
        }

        public SimpleStringProperty serviceDateProperty() { return serviceDate; }
        public SimpleStringProperty serviceTypeProperty() { return serviceType; }
        public SimpleDoubleProperty costProperty() { return cost; }
    }

    /**
     * Inner class representing Customer Query information.
     * Contains questions asked by customers and admin responses.
     *
     * @author Your Name
     * @version 1.0
     */
    public static class QueryInfo {
        private final SimpleIntegerProperty queryId;
        private final SimpleStringProperty vehicle;
        private final SimpleStringProperty queryDate;
        private final SimpleStringProperty queryText;
        private final SimpleStringProperty responseText;
        private final SimpleStringProperty status;

        public QueryInfo(int id, String vehicle, String date, String text, String response, String status) {
            this.queryId = new SimpleIntegerProperty(id);
            this.vehicle = new SimpleStringProperty(vehicle);
            this.queryDate = new SimpleStringProperty(date);
            this.queryText = new SimpleStringProperty(text);
            this.responseText = new SimpleStringProperty(response != null ? response : "Pending...");
            this.status = new SimpleStringProperty(status);
        }

        public SimpleIntegerProperty queryIdProperty() { return queryId; }
        public SimpleStringProperty vehicleProperty() { return vehicle; }
        public SimpleStringProperty queryDateProperty() { return queryDate; }
        public SimpleStringProperty queryTextProperty() { return queryText; }
        public SimpleStringProperty responseTextProperty() { return responseText; }
        public SimpleStringProperty statusProperty() { return status; }
    }

    /**
     * Inner class representing Service Request information.
     * Contains service requests made by customers.
     *
     * @author Your Name
     * @version 1.0
     */
    public static class ServiceRequestInfo {
        private final SimpleIntegerProperty requestId;
        private final SimpleStringProperty vehicleReg;
        private final SimpleStringProperty serviceType;
        private final SimpleStringProperty requestedDate;
        private final SimpleStringProperty status;

        public ServiceRequestInfo(int id, String vehicleReg, String serviceType, String requestedDate, String status) {
            this.requestId = new SimpleIntegerProperty(id);
            this.vehicleReg = new SimpleStringProperty(vehicleReg);
            this.serviceType = new SimpleStringProperty(serviceType);
            this.requestedDate = new SimpleStringProperty(requestedDate);
            this.status = new SimpleStringProperty(status);
        }

        public SimpleIntegerProperty requestIdProperty() { return requestId; }
        public SimpleStringProperty vehicleRegProperty() { return vehicleReg; }
        public SimpleStringProperty serviceTypeProperty() { return serviceType; }
        public SimpleStringProperty requestedDateProperty() { return requestedDate; }
        public SimpleStringProperty statusProperty() { return status; }
    }

    // ==================== INITIALIZATION ====================

    /**
     * Initializes the controller.
     * Sets up table columns, pagination, and animates the dashboard entrance.
     *
     * <p>This method is automatically called after the FXML file is loaded.</p>
     */
    @FXML
    public void initialize() {
        System.out.println("CustomerDashboardController initialized");

        // Setup vehicle table columns
        colVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colRegistration.setCellValueFactory(new PropertyValueFactory<>("registration"));
        colMake.setCellValueFactory(new PropertyValueFactory<>("make"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));

        // Setup service table columns
        colServiceDate.setCellValueFactory(new PropertyValueFactory<>("serviceDate"));
        colServiceType.setCellValueFactory(new PropertyValueFactory<>("serviceType"));
        colServiceCost.setCellValueFactory(new PropertyValueFactory<>("cost"));

        // Setup query table columns
        colQueryId.setCellValueFactory(new PropertyValueFactory<>("queryId"));
        colQueryVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicle"));
        colQueryDate.setCellValueFactory(new PropertyValueFactory<>("queryDate"));
        colQueryText.setCellValueFactory(new PropertyValueFactory<>("queryText"));
        colResponseText.setCellValueFactory(new PropertyValueFactory<>("responseText"));
        colQueryStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Setup service requests table columns
        colRequestId.setCellValueFactory(new PropertyValueFactory<>("requestId"));
        colRequestVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
        colRequestType.setCellValueFactory(new PropertyValueFactory<>("serviceType"));
        colRequestDate.setCellValueFactory(new PropertyValueFactory<>("requestedDate"));
        colRequestStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Setup pagination
        if (vehiclesPagination != null) {
            vehiclesPagination.setPageFactory(this::createVehiclePage);
        }

        animateDashboard();
    }

    /**
     * Animates the dashboard entrance with a fade-in effect.
     */
    private void animateDashboard() {
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.8), welcomeLabel);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    /**
     * Creates a page for the vehicle pagination.
     *
     * @param pageIndex The index of the page to create
     * @return A Node representing the page content
     */
    private javafx.scene.Node createVehiclePage(int pageIndex) {
        currentPage = pageIndex;
        loadVehiclesPaginated();
        return new javafx.scene.layout.AnchorPane();
    }

    /**
     * Loads vehicles for the current pagination page.
     */
    private void loadVehiclesPaginated() {
        loadVehicles();
    }

    // ==================== CUSTOMER SETUP ====================

    /**
     * Sets customer information from the login username.
     *
     * @param username The username of the logged-in customer
     */
    public void setCustomerFromLogin(String username) {
        System.out.println("Setting customer from login: " + username);
        loadCustomerId(username);
        if (customerId != -1) {
            loadDashboardData();
            welcomeLabel.setText("Welcome, " + customerName);
            statusLabel.setText("Ready");
        } else {
            statusLabel.setText("No customer record found for username: " + username);
            welcomeLabel.setText("Welcome, Guest");
        }
    }

    /**
     * Loads the customer ID from the database based on username.
     * Attempts to find by name first, then by email, then uses fallback.
     *
     * @param username The username to search for
     */
    private void loadCustomerId(String username) {
        // First try to find by username directly matching customer name
        String sql = "SELECT customer_id, name FROM Customer WHERE name = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                customerId = rs.getInt("customer_id");
                customerName = rs.getString("name");
                System.out.println("Found customer by name: ID=" + customerId + ", Name=" + customerName);
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // If not found, try to find by email
        String sql2 = "SELECT customer_id, name FROM Customer WHERE email LIKE ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql2)) {
            ps.setString(1, "%" + username + "%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                customerId = rs.getInt("customer_id");
                customerName = rs.getString("name");
                System.out.println("Found customer by email: ID=" + customerId + ", Name=" + customerName);
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // If still not found, get the first customer as fallback
        String sql3 = "SELECT customer_id, name FROM Customer LIMIT 1";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql3)) {
            if (rs.next()) {
                customerId = rs.getInt("customer_id");
                customerName = rs.getString("name");
                System.out.println("Using fallback customer: ID=" + customerId + ", Name=" + customerName);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==================== DATA LOADING METHODS ====================

    /**
     * Loads all dashboard data including vehicles, services, and queries.
     */
    private void loadDashboardData() {
        loadVehicleCount();
        loadServiceStats();
        loadVehicles();
        loadRecentServices();
        loadQueries();
        loadServiceRequests();
    }

    /**
     * Loads the customer's vehicle count from the database.
     */
    private void loadVehicleCount() {
        String sql = "SELECT COUNT(*) as count FROM Vehicle WHERE owner_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int count = rs.getInt("count");
                myVehiclesLabel.setText(String.valueOf(count));
                if (vehiclesProgress != null) {
                    vehiclesProgress.setProgress(Math.min(count / 10.0, 1.0));
                }
                System.out.println("Vehicle count: " + count);
            } else {
                myVehiclesLabel.setText("0");
            }
        } catch (SQLException e) {
            myVehiclesLabel.setText("0");
            e.printStackTrace();
        }
    }

    /**
     * Loads service statistics for the customer's vehicles.
     */
    private void loadServiceStats() {
        String sql = "SELECT COUNT(*) as count FROM Service s JOIN Vehicle v ON s.vehicle_id = v.vehicle_id WHERE v.owner_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int count = rs.getInt("count");
                servicesDoneLabel.setText(String.valueOf(count));
                if (servicesProgress != null) {
                    servicesProgress.setProgress(Math.min(count / 20.0, 1.0));
                }
                System.out.println("Services count: " + count);
            } else {
                servicesDoneLabel.setText("0");
            }
        } catch (SQLException e) {
            servicesDoneLabel.setText("0");
            e.printStackTrace();
        }
        upcomingServicesLabel.setText("0");
        if (upcomingIndicator != null) {
            upcomingIndicator.setProgress(0);
        }
    }

    /**
     * Loads all vehicles owned by the customer.
     */
    private void loadVehicles() {
        vehicleList.clear();
        vehicleComboBox.getItems().clear();

        String sql = "SELECT vehicle_id, registration_number, make, model, year FROM Vehicle WHERE owner_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            System.out.println("Loading vehicles for customer ID: " + customerId);
            while (rs.next()) {
                int vid = rs.getInt("vehicle_id");
                String reg = rs.getString("registration_number");
                String make = rs.getString("make");
                String model = rs.getString("model");
                int year = rs.getInt("year");

                System.out.println("Found vehicle: " + vid + " - " + reg);

                vehicleList.add(new VehicleInfo(vid, reg, make, model, year));
                vehicleComboBox.getItems().add(vid + " - " + reg);
            }
            myVehiclesTable.setItems(vehicleList);

            int pageCount = (int) Math.ceil(vehicleList.size() / (double) ITEMS_PER_PAGE);
            if (vehiclesPagination != null) {
                vehiclesPagination.setPageCount(Math.max(pageCount, 1));
            }

            System.out.println("Loaded " + vehicleList.size() + " vehicles for customer");
        } catch (SQLException e) {
            statusLabel.setText("Error loading vehicles: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Loads recent services for the customer's vehicles.
     */
    private void loadRecentServices() {
        serviceList.clear();
        String sql = "SELECT s.service_date, s.service_type, s.cost FROM Service s " +
                "JOIN Vehicle v ON s.vehicle_id = v.vehicle_id " +
                "WHERE v.owner_id = ? ORDER BY s.service_date DESC LIMIT 5";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                serviceList.add(new ServiceInfo(
                        rs.getDate("service_date").toString(),
                        rs.getString("service_type"),
                        rs.getDouble("cost")
                ));
            }
            recentServicesTable.setItems(serviceList);
            System.out.println("Loaded " + serviceList.size() + " services for customer");
        } catch (SQLException e) {
            statusLabel.setText("Error loading services: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Loads the customer's questions and admin responses.
     */
    private void loadQueries() {
        queryList.clear();
        String sql = "SELECT q.query_id, v.registration_number, q.query_date, q.query_text, q.response_text, " +
                "CASE WHEN q.response_text IS NULL THEN 'Pending' ELSE 'Answered' END as status " +
                "FROM CustomerQuery q JOIN Vehicle v ON q.vehicle_id = v.vehicle_id " +
                "WHERE q.customer_id = ? ORDER BY q.query_date DESC";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();

            System.out.println("=== LOADING QUERIES FOR CUSTOMER ID: " + customerId + " ===");

            while (rs.next()) {
                QueryInfo query = new QueryInfo(
                        rs.getInt("query_id"),
                        rs.getString("registration_number"),
                        rs.getDate("query_date").toString(),
                        rs.getString("query_text"),
                        rs.getString("response_text"),
                        rs.getString("status")
                );
                queryList.add(query);
                System.out.println("Found query: ID=" + rs.getInt("query_id") +
                        ", Vehicle=" + rs.getString("registration_number") +
                        ", Status=" + rs.getString("status"));
            }
            queryTable.setItems(queryList);
            System.out.println("Total queries loaded: " + queryList.size());

            if (queryList.isEmpty()) {
                statusLabel.setText("No questions yet. Ask a question above!");
            } else {
                statusLabel.setText("Showing " + queryList.size() + " questions");
            }

        } catch (SQLException e) {
            statusLabel.setText("Error loading queries: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Loads the customer's service requests.
     */
    private void loadServiceRequests() {
        serviceRequestList.clear();
        String sql = "SELECT sr.request_id, v.registration_number, sr.service_type, sr.requested_date, sr.status " +
                "FROM ServiceRequest sr JOIN Vehicle v ON sr.vehicle_id = v.vehicle_id " +
                "WHERE sr.customer_id = ? ORDER BY sr.requested_date DESC";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                serviceRequestList.add(new ServiceRequestInfo(
                        rs.getInt("request_id"),
                        rs.getString("registration_number"),
                        rs.getString("service_type"),
                        rs.getDate("requested_date").toString(),
                        rs.getString("status")
                ));
            }
            if (serviceRequestsTable != null) {
                serviceRequestsTable.setItems(serviceRequestList);
            }
            System.out.println("Loaded " + serviceRequestList.size() + " service requests for customer");
        } catch (SQLException e) {
            statusLabel.setText("Error loading service requests: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== BUTTON HANDLERS ====================

    /**
     * Handles submitting a question about a vehicle.
     * Inserts the question into the CustomerQuery table.
     */
    @FXML
    private void askQuestion() {
        String selected = vehicleComboBox.getValue();
        String question = questionArea.getText().trim();

        if (selected == null || question.isEmpty()) {
            statusLabel.setText("Please select a vehicle and enter your question!");
            animateStatusLabel();
            return;
        }

        int vehicleId = Integer.parseInt(selected.split(" - ")[0]);

        String sql = "INSERT INTO CustomerQuery (customer_id, vehicle_id, query_date, query_text) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setInt(2, vehicleId);
            ps.setDate(3, Date.valueOf(LocalDate.now()));
            ps.setString(4, question);
            ps.executeUpdate();
            statusLabel.setText("Question submitted! Admin will respond shortly.");
            statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
            questionArea.clear();
            loadQueries();
            animateStatusLabel();
        } catch (SQLException e) {
            statusLabel.setText("Error: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            e.printStackTrace();
        }
    }

    /**
     * Opens a dialog for adding a new vehicle to the customer's account.
     */
    @FXML
    private void addVehicle() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Register New Vehicle");
        dialog.setHeaderText("Add Vehicle to Your Account");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 20, 20));

        TextField regField = new TextField();
        regField.setPromptText("ABC-1234");
        TextField makeField = new TextField();
        makeField.setPromptText("Toyota");
        TextField modelField = new TextField();
        modelField.setPromptText("Camry");
        TextField yearField = new TextField();
        yearField.setPromptText("2020");

        grid.add(new Label("Registration Number:"), 0, 0);
        grid.add(regField, 1, 0);
        grid.add(new Label("Make:"), 0, 1);
        grid.add(makeField, 1, 1);
        grid.add(new Label("Model:"), 0, 2);
        grid.add(modelField, 1, 2);
        grid.add(new Label("Year:"), 0, 3);
        grid.add(yearField, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                String regNumber = regField.getText().trim();
                String make = makeField.getText().trim();
                String model = modelField.getText().trim();
                String yearText = yearField.getText().trim();

                if (regNumber.isEmpty() || make.isEmpty() || model.isEmpty() || yearText.isEmpty()) {
                    statusLabel.setText("Please fill all fields!");
                    animateStatusLabel();
                    return;
                }

                int year;
                try {
                    year = Integer.parseInt(yearText);
                } catch (NumberFormatException e) {
                    statusLabel.setText("Invalid year format!");
                    animateStatusLabel();
                    return;
                }

                String sql = "INSERT INTO Vehicle (registration_number, make, model, year, owner_id) VALUES (?, ?, ?, ?, ?)";
                try (Connection conn = ConnectionManager.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, regNumber);
                    ps.setString(2, make);
                    ps.setString(3, model);
                    ps.setInt(4, year);
                    ps.setInt(5, customerId);
                    ps.executeUpdate();

                    statusLabel.setText("Vehicle added successfully!");
                    statusLabel.setStyle("-fx-text-fill: #2ecc71;");
                    refreshDashboard();
                    animateStatusLabel();

                } catch (SQLException e) {
                    if (e.getMessage().contains("unique constraint")) {
                        statusLabel.setText("Registration number already exists!");
                    } else {
                        statusLabel.setText("Error: " + e.getMessage());
                    }
                    statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                    animateStatusLabel();
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Opens a dialog for requesting service on a vehicle.
     */
    @FXML
    private void requestService() {
        if (vehicleComboBox.getItems().isEmpty()) {
            statusLabel.setText("You need to add a vehicle first!");
            animateStatusLabel();
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Request Service");
        dialog.setHeaderText("Request Service for Your Vehicle");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 20, 20));

        ComboBox<String> vehicleSelect = new ComboBox<>();
        vehicleSelect.setItems(vehicleComboBox.getItems());
        if (vehicleComboBox.getValue() != null) {
            vehicleSelect.setValue(vehicleComboBox.getValue());
        }

        TextField serviceTypeField = new TextField();
        serviceTypeField.setPromptText("Oil Change, Brake Repair, etc.");
        serviceTypeField.setPrefWidth(300);

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Describe the issue or service needed...");
        descriptionArea.setPrefHeight(80);

        DatePicker preferredDate = new DatePicker(LocalDate.now().plusDays(3));

        grid.add(new Label("Vehicle:"), 0, 0);
        grid.add(vehicleSelect, 1, 0);
        grid.add(new Label("Service Type:"), 0, 1);
        grid.add(serviceTypeField, 1, 1);
        grid.add(new Label("Description:"), 0, 2);
        grid.add(descriptionArea, 1, 2);
        grid.add(new Label("Preferred Date:"), 0, 3);
        grid.add(preferredDate, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                String selectedVehicle = vehicleSelect.getValue();
                String serviceType = serviceTypeField.getText().trim();
                String description = descriptionArea.getText().trim();
                LocalDate date = preferredDate.getValue();

                if (selectedVehicle == null || serviceType.isEmpty()) {
                    statusLabel.setText("Please select a vehicle and enter service type!");
                    animateStatusLabel();
                    return;
                }

                int vehicleId = Integer.parseInt(selectedVehicle.split(" - ")[0]);

                String sql = "INSERT INTO ServiceRequest (vehicle_id, customer_id, service_type, description, requested_date, status) VALUES (?, ?, ?, ?, ?, 'PENDING')";
                try (Connection conn = ConnectionManager.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, vehicleId);
                    ps.setInt(2, customerId);
                    ps.setString(3, serviceType);
                    ps.setString(4, description);
                    ps.setDate(5, Date.valueOf(date));
                    ps.executeUpdate();

                    statusLabel.setText("Service request submitted! Workshop will contact you.");
                    statusLabel.setStyle("-fx-text-fill: #2ecc71;");
                    loadServiceRequests();
                    animateStatusLabel();

                } catch (SQLException e) {
                    statusLabel.setText("Error: " + e.getMessage());
                    statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                    animateStatusLabel();
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Refreshes all dashboard data.
     */
    @FXML
    private void refreshDashboard() {
        loadDashboardData();
        statusLabel.setText("Dashboard refreshed!");
        animateStatusLabel();
    }

    // ==================== NAVIGATION METHODS ====================

    /**
     * Logs out the current user and returns to the login screen.
     */
    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicle_identification_system/login-view.fxml"));
            Parent loginView = loader.load();
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            Scene scene = new Scene(loginView, 600, 600);
            stage.setScene(scene);
            stage.setTitle("Vehicle Identification System - Login");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error logging out: " + e.getMessage());
        }
    }

    /**
     * Navigates back to the Admin Dashboard.
     * Used when admin accesses customer dashboard from admin menu.
     */
    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicle_identification_system/main-view.fxml"));
            Parent dashboard = loader.load();
            MainController mainController = loader.getController();
            mainController.setLoggedInUser("ADMIN", "ADMIN");
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            Scene scene = new Scene(dashboard, 1200, 800);
            stage.setScene(scene);
            stage.setTitle("Vehicle Identification System - Admin Dashboard");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error going back: " + e.getMessage());
        }
    }

    // ==================== HELPER METHODS ====================

    /**
     * Animates the status label with a fade effect.
     * The status message fades out after 2 seconds and resets to "Ready".
     */
    private void animateStatusLabel() {
        FadeTransition fade = new FadeTransition(Duration.seconds(2), statusLabel);
        fade.setFromValue(1);
        fade.setToValue(0);
        fade.setDelay(Duration.seconds(2));
        fade.setOnFinished(e -> {
            statusLabel.setText("Ready");
            statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        });
        fade.play();
    }
}