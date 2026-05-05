package com.example.vehicle_identification_system.controllers;

import com.example.vehicle_identification_system.database.ConnectionManager;
import javafx.animation.FadeTransition;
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
import javafx.util.Duration;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Controller for Customer Query Management.
 * Handles customer questions and admin responses.
 *
 * <p>This controller manages the customer support interface of the Vehicle
 * Identification System. It allows customers to submit questions about their
 * vehicles and allows administrators to view and respond to those questions.</p>
 *
 * <p>Features include:</p>
 * <ul>
 *   <li>Customers can submit questions about their vehicles</li>
 *   <li>Admin can view all pending questions</li>
 *   <li>Admin can preview and send responses</li>
 *   <li>Search and filter functionality for questions</li>
 *   <li>Statistics dashboard showing total, pending, and answered queries</li>
 *   <li>Pagination for large lists of questions</li>
 * </ul>
 *
 * @author Your Name
 * @version 1.0
 * @since 2024
 * @see com.example.vehicle_identification_system.database.ConnectionManager
 */
public class CustomerQueryController {

    // ==================== FXML UI COMPONENTS ====================

    // Header Components
    @FXML private Label userRoleLabel;
    @FXML private Label lastUpdatedLabel;
    @FXML private Label footerStatusLabel;
    @FXML private Button refreshBtn;

    // Statistics Labels
    @FXML private Label totalQueriesLabel;
    @FXML private Label pendingQueriesLabel;
    @FXML private Label answeredQueriesLabel;
    @FXML private Label formStatus;
    @FXML private Label queryCountLabel;

    // Search Component
    @FXML private TextField searchField;

    // Admin Response Section
    @FXML private ComboBox<String> pendingQueryComboBox;
    @FXML private TextArea responseArea;

    // Tables
    @FXML private TableView<CustomerQuery> queryTable;
    @FXML private TableColumn<CustomerQuery, Integer> colQueryId;
    @FXML private TableColumn<CustomerQuery, String> colCustomer;
    @FXML private TableColumn<CustomerQuery, String> colVehicle;
    @FXML private TableColumn<CustomerQuery, String> colQueryDate;
    @FXML private TableColumn<CustomerQuery, String> colQueryText;
    @FXML private TableColumn<CustomerQuery, String> colResponseText;
    @FXML private TableColumn<CustomerQuery, String> colStatus;

    @FXML private TableView<PendingQuery> pendingQueryTable;
    @FXML private TableColumn<PendingQuery, Integer> colPendingId;
    @FXML private TableColumn<PendingQuery, String> colPendingCustomer;
    @FXML private TableColumn<PendingQuery, String> colPendingVehicle;
    @FXML private TableColumn<PendingQuery, String> colPendingQuestion;
    @FXML private TableColumn<PendingQuery, String> colPendingDate;

    // Pagination
    @FXML private Pagination queryPagination;

    @FXML private Label statusLabel;

    // ==================== DATA MODELS ====================

    private ObservableList<CustomerQuery> queryList = FXCollections.observableArrayList();
    private ObservableList<PendingQuery> pendingList = FXCollections.observableArrayList();
    private String loggedInUser;
    private String loggedInRole;
    private int customerId = -1;

    /**
     * Inner class representing a customer query.
     * Stores all information about a customer's question and its response.
     */
    public static class CustomerQuery {
        private final SimpleIntegerProperty queryId;
        private final SimpleStringProperty customerName;
        private final SimpleStringProperty vehicleInfo;
        private final SimpleStringProperty queryDate;
        private final SimpleStringProperty queryText;
        private final SimpleStringProperty responseText;
        private final SimpleStringProperty status;

        public CustomerQuery(int id, String customer, String vehicle, String date, String text, String response, String status) {
            this.queryId = new SimpleIntegerProperty(id);
            this.customerName = new SimpleStringProperty(customer);
            this.vehicleInfo = new SimpleStringProperty(vehicle);
            this.queryDate = new SimpleStringProperty(date);
            this.queryText = new SimpleStringProperty(text);
            this.responseText = new SimpleStringProperty(response != null ? response : "Pending...");
            this.status = new SimpleStringProperty(status);
        }

        public SimpleIntegerProperty queryIdProperty() { return queryId; }
        public SimpleStringProperty customerNameProperty() { return customerName; }
        public SimpleStringProperty vehicleInfoProperty() { return vehicleInfo; }
        public SimpleStringProperty queryDateProperty() { return queryDate; }
        public SimpleStringProperty queryTextProperty() { return queryText; }
        public SimpleStringProperty responseTextProperty() { return responseText; }
        public SimpleStringProperty statusProperty() { return status; }
    }

    /**
     * Inner class representing a pending query for admin view.
     * Contains only unanswered questions for admin response.
     */
    public static class PendingQuery {
        private final SimpleIntegerProperty queryId;
        private final SimpleStringProperty customerName;
        private final SimpleStringProperty vehicleReg;
        private final SimpleStringProperty question;
        private final SimpleStringProperty queryDate;

        public PendingQuery(int id, String customerName, String vehicleReg, String question, String date) {
            this.queryId = new SimpleIntegerProperty(id);
            this.customerName = new SimpleStringProperty(customerName);
            this.vehicleReg = new SimpleStringProperty(vehicleReg);
            this.question = new SimpleStringProperty(question);
            this.queryDate = new SimpleStringProperty(date);
        }

        public SimpleIntegerProperty queryIdProperty() { return queryId; }
        public SimpleStringProperty customerNameProperty() { return customerName; }
        public SimpleStringProperty vehicleRegProperty() { return vehicleReg; }
        public SimpleStringProperty questionProperty() { return question; }
        public SimpleStringProperty queryDateProperty() { return queryDate; }
    }

    // ==================== INITIALIZATION ====================

    @FXML
    public void initialize() {
        // Setup table columns
        colQueryId.setCellValueFactory(new PropertyValueFactory<>("queryId"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleInfo"));
        colQueryDate.setCellValueFactory(new PropertyValueFactory<>("queryDate"));
        colQueryText.setCellValueFactory(new PropertyValueFactory<>("queryText"));
        colResponseText.setCellValueFactory(new PropertyValueFactory<>("responseText"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Setup pending query table columns
        if (colPendingId != null) {
            colPendingId.setCellValueFactory(new PropertyValueFactory<>("queryId"));
            colPendingCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
            colPendingVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicleReg"));
            colPendingQuestion.setCellValueFactory(new PropertyValueFactory<>("question"));
            colPendingDate.setCellValueFactory(new PropertyValueFactory<>("queryDate"));
        }

        // Setup search listener
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> filterQueries(newVal));
        }

        // Setup pagination
        if (queryPagination != null) {
            queryPagination.setPageFactory(this::createPage);
        }

        // Set last updated timestamp
        if (lastUpdatedLabel != null) {
            lastUpdatedLabel.setText("Last updated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }

        animateEntrance();
        loadAllData();
    }

    private void filterQueries(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            loadAllQueries();
        } else {
            String lowerSearch = searchText.toLowerCase().trim();
            ObservableList<CustomerQuery> filtered = FXCollections.observableArrayList();
            for (CustomerQuery q : queryList) {
                if (q.customerNameProperty().get().toLowerCase().contains(lowerSearch) ||
                        q.queryTextProperty().get().toLowerCase().contains(lowerSearch) ||
                        q.vehicleInfoProperty().get().toLowerCase().contains(lowerSearch)) {
                    filtered.add(q);
                }
            }
            queryTable.setItems(filtered);
            queryCountLabel.setText(filtered.size() + " records");
        }
    }

    private javafx.scene.Node createPage(int pageIndex) {
        loadAllQueries();
        return new javafx.scene.layout.AnchorPane();
    }

    private void animateEntrance() {
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.6), statusLabel);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    public void setUserInfo(String username, String role, int userId) {
        this.loggedInUser = username;
        this.loggedInRole = role;
        if (userRoleLabel != null) {
            userRoleLabel.setText(role.equals("CUSTOMER") ? "Customer View" : "Admin View");
        }
        loadAllData();
    }

    private void loadAllData() {
        loadStats();
        loadAllQueries();
        loadPendingQueries();
    }

    private void loadStats() {
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM CustomerQuery");
            if (rs.next()) totalQueriesLabel.setText(String.valueOf(rs.getInt("count")));
            rs = stmt.executeQuery("SELECT COUNT(*) as count FROM CustomerQuery WHERE response_text IS NULL");
            if (rs.next()) pendingQueriesLabel.setText(String.valueOf(rs.getInt("count")));
            rs = stmt.executeQuery("SELECT COUNT(*) as count FROM CustomerQuery WHERE response_text IS NOT NULL");
            if (rs.next()) answeredQueriesLabel.setText(String.valueOf(rs.getInt("count")));
        } catch (SQLException e) {
            updateStatus("Error loading stats: " + e.getMessage(), "error");
        }
    }

    private void loadAllQueries() {
        if (queryList == null) return;
        queryList.clear();
        String sql = "SELECT q.query_id, c.name, v.registration_number, q.query_date, q.query_text, q.response_text, " +
                "CASE WHEN q.response_text IS NULL THEN 'Pending' ELSE 'Answered' END as status " +
                "FROM CustomerQuery q JOIN Customer c ON q.customer_id = c.customer_id " +
                "JOIN Vehicle v ON q.vehicle_id = v.vehicle_id ORDER BY q.query_date DESC";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                queryList.add(new CustomerQuery(
                        rs.getInt("query_id"), rs.getString("name"), rs.getString("registration_number"),
                        rs.getDate("query_date").toString(), rs.getString("query_text"),
                        rs.getString("response_text"), rs.getString("status")
                ));
            }
            if (queryTable != null) queryTable.setItems(queryList);
            if (queryCountLabel != null) queryCountLabel.setText(queryList.size() + " records");
        } catch (SQLException e) {
            updateStatus("Error loading queries: " + e.getMessage(), "error");
        }
    }

    private void loadPendingQueries() {
        if (pendingList == null) return;
        pendingList.clear();
        if (pendingQueryComboBox != null) pendingQueryComboBox.getItems().clear();
        String sql = "SELECT q.query_id, c.name, v.registration_number, q.query_text, q.query_date " +
                "FROM CustomerQuery q JOIN Customer c ON q.customer_id = c.customer_id " +
                "JOIN Vehicle v ON q.vehicle_id = v.vehicle_id WHERE q.response_text IS NULL ORDER BY q.query_date";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String display = rs.getInt("query_id") + " - " + rs.getString("name") + " - " + rs.getString("registration_number");
                if (pendingQueryComboBox != null) pendingQueryComboBox.getItems().add(display);
                pendingList.add(new PendingQuery(
                        rs.getInt("query_id"), rs.getString("name"), rs.getString("registration_number"),
                        rs.getString("query_text"), rs.getDate("query_date").toString()
                ));
            }
            if (pendingQueryTable != null) pendingQueryTable.setItems(pendingList);
        } catch (SQLException e) {
            updateStatus("Error loading pending queries: " + e.getMessage(), "error");
        }
    }

    // ==================== BUTTON HANDLERS ====================

    @FXML
    private void handlePreviewQuery() {
        String selected = pendingQueryComboBox != null ? pendingQueryComboBox.getValue() : null;
        if (selected == null) {
            updateStatus("Please select a query to preview!", "error");
            return;
        }
        int queryId = Integer.parseInt(selected.split(" - ")[0]);
        for (PendingQuery pq : pendingList) {
            if (pq.queryIdProperty().get() == queryId && responseArea != null) {
                responseArea.setText("Dear Customer,\n\nThank you for your inquiry.\n\nResponse: " + pq.questionProperty().get() + "\n\nBest regards,\nSupport Team");
                break;
            }
        }
        updateStatus("Preview loaded.", "info");
    }

    @FXML
    private void handleSendResponse() {
        String selected = pendingQueryComboBox != null ? pendingQueryComboBox.getValue() : null;
        String response = responseArea != null ? responseArea.getText().trim() : "";
        if (selected == null || response.isEmpty()) {
            updateStatus("Please select a query and enter a response!", "error");
            return;
        }
        int queryId = Integer.parseInt(selected.split(" - ")[0]);
        String sql = "UPDATE CustomerQuery SET response_text = ? WHERE query_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, response);
            ps.setInt(2, queryId);
            ps.executeUpdate();
            updateStatus("Response sent successfully!", "success");
            if (responseArea != null) responseArea.clear();
            loadPendingQueries();
            loadAllQueries();
            animateStatus();
        } catch (SQLException e) {
            updateStatus("Error: " + e.getMessage(), "error");
        }
    }

    @FXML
    private void handleCancelResponse() {
        if (responseArea != null) responseArea.clear();
        if (pendingQueryComboBox != null) pendingQueryComboBox.setValue(null);
        updateStatus("Response cancelled.", "info");
    }

    @FXML
    private void handleRefresh() {
        loadAllData();
        updateStatus("Data refreshed!", "success");
        if (lastUpdatedLabel != null) {
            lastUpdatedLabel.setText("Last updated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        animateStatus();
    }

    @FXML
    private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Customer Query Module");
        alert.setContentText("View and respond to customer questions.\n\nVersion 1.0\nFaculty of ICT");
        alert.showAndWait();
    }

    @FXML
    private void handleExit() {
        javafx.application.Platform.exit();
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
                updateStatus("Returning to admin dashboard...", "success");
            } else {
                // If no dashboard FXML found, show error and close
                updateStatus("Dashboard view not found. Please check FXML files.", "error");
                showAlert("Navigation Error", "Could not find admin dashboard FXML file.\n\nExpected location: /com/example/vehicle_identification_system/admin-dashboard-view.fxml", Alert.AlertType.ERROR);
            }
        } catch (IOException e) {
            e.printStackTrace();
            updateStatus("Error going back: " + e.getMessage(), "error");
            showAlert("Navigation Error", "Failed to load admin dashboard: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Logs out the current user and returns to the login screen.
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
                updateStatus("Logged out successfully.", "success");
            } else {
                updateStatus("Login view not found.", "error");
            }
        } catch (IOException e) {
            e.printStackTrace();
            updateStatus("Error logging out: " + e.getMessage(), "error");
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ==================== HELPER METHODS ====================

    private void updateStatus(String message, String type) {
        if (statusLabel != null) {
            statusLabel.setText(message);
            switch (type) {
                case "success":
                    statusLabel.setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold;");
                    break;
                case "error":
                    statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    break;
                default:
                    statusLabel.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
                    break;
            }
        }
    }

    private void animateStatus() {
        if (statusLabel == null) return;
        FadeTransition fade = new FadeTransition(Duration.seconds(3), statusLabel);
        fade.setFromValue(1);
        fade.setToValue(0);
        fade.setDelay(Duration.seconds(2));
        fade.setOnFinished(e -> {
            statusLabel.setText("Ready");
            statusLabel.setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold;");
        });
        fade.play();
    }
}