package com.example.vehicle_identification_system.controllers;

import com.example.vehicle_identification_system.dao.CustomerDAO;
import com.example.vehicle_identification_system.database.ConnectionManager;
import com.example.vehicle_identification_system.model.Customer;
import javafx.animation.FadeTransition;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CustomersController {

    // Header Elements
    @FXML private ProgressIndicator headerProgress;
    @FXML private Button refreshBtn;

    // Stats Cards
    @FXML private Label totalCustomersLabel;
    @FXML private Label verifiedEmailsLabel;
    @FXML private Label activePhonesLabel;
    @FXML private ProgressBar customersProgress;
    @FXML private ProgressBar emailsProgress;
    @FXML private ProgressIndicator phonesIndicator;

    // Form Elements
    @FXML private TextField nameField;
    @FXML private TextField addressField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label formStatusLabel;
    @FXML private Button addBtn;

    // Table Elements
    @FXML private TableView<Customer> customerTable;
    @FXML private TableColumn<Customer, Integer> colCustomerId;
    @FXML private TableColumn<Customer, String> colName;
    @FXML private TableColumn<Customer, String> colAddress;
    @FXML private TableColumn<Customer, String> colPhone;
    @FXML private TableColumn<Customer, String> colEmail;
    @FXML private TableColumn<Customer, String> colDateAdded;
    @FXML private TableColumn<Customer, Void> colActions;

    // Search and Pagination
    @FXML private TextField searchField;
    @FXML private Pagination customerPagination;
    @FXML private Label pageInfoLabel;
    @FXML private Label rowCountLabel;

    // Status
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator progressIndicator;

    private CustomerDAO customerDAO = new CustomerDAO();
    private ObservableList<Customer> customerList = FXCollections.observableArrayList();
    private ObservableList<Customer> filteredList = FXCollections.observableArrayList();
    private int currentPage = 0;
    private final int ITEMS_PER_PAGE = 10;

    @FXML
    public void initialize() {
        System.out.println("CustomersController initialized");

        colCustomerId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        colDateAdded.setCellValueFactory(cellData -> {
            return new javafx.beans.property.SimpleStringProperty(
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            );
        });

        customerPagination.setPageFactory(this::createPage);

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                filterCustomers(newVal);
            });
        }

        animateEntrance();
        loadCustomers();
    }

    private void animateEntrance() {
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.6), statusLabel);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    private javafx.scene.Node createPage(int pageIndex) {
        currentPage = pageIndex;
        updateTablePage();
        return new javafx.scene.layout.AnchorPane();
    }

    private void updateTablePage() {
        int fromIndex = currentPage * ITEMS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ITEMS_PER_PAGE, filteredList.size());

        if (fromIndex <= toIndex) {
            customerTable.setItems(FXCollections.observableArrayList(
                    filteredList.subList(fromIndex, toIndex)
            ));
        }

        int totalPages = (int) Math.ceil(filteredList.size() / (double) ITEMS_PER_PAGE);
        pageInfoLabel.setText((currentPage + 1) + " of " + Math.max(totalPages, 1));
        rowCountLabel.setText(String.valueOf(filteredList.size()));
    }

    private void filterCustomers(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            filteredList.setAll(customerList);
        } else {
            String lowerSearch = searchText.toLowerCase().trim();
            filteredList.clear();
            for (Customer c : customerList) {
                if (c.getName().toLowerCase().contains(lowerSearch) ||
                        c.getEmail().toLowerCase().contains(lowerSearch) ||
                        c.getPhone().contains(lowerSearch)) {
                    filteredList.add(c);
                }
            }
        }
        customerPagination.setCurrentPageIndex(0);
        updateTablePage();
        int pageCount = (int) Math.ceil(filteredList.size() / (double) ITEMS_PER_PAGE);
        customerPagination.setPageCount(Math.max(pageCount, 1));
    }

    @FXML
    private void handleAddCustomer() {
        String name = nameField.getText().trim();
        String address = addressField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            updateStatus("Please fill required fields (Name, Phone, Email)!", "error");
            return;
        }

        if (password.isEmpty()) {
            updateStatus("Please enter a password for the customer!", "error");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            updateStatus("Invalid email address!", "error");
            return;
        }

        try {
            showProgress(true);

            customerDAO.addCustomer(name, address, phone, email);

            String sql = "INSERT INTO SystemUser (username, password, full_name, role, is_active, created_date) VALUES (?, ?, ?, 'CUSTOMER', TRUE, ?)";
            try (Connection conn = ConnectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email);
                ps.setString(2, password);
                ps.setString(3, name);
                ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                ps.executeUpdate();
            }

            updateStatus("Customer added successfully! They can login with: " + email, "success");
            clearFields();
            loadCustomers();
            showProgress(false);
            animateStatus();

        } catch (SQLException e) {
            if (e.getMessage().contains("unique constraint")) {
                updateStatus("Customer with this email already exists!", "error");
            } else {
                updateStatus("Error: " + e.getMessage(), "error");
            }
            showProgress(false);
            e.printStackTrace();
        }
    }

    @FXML
    private void handleClearForm() {
        clearFields();
        updateStatus("Form cleared.", "info");
    }

    @FXML
    private void handleRefresh() {
        loadCustomers();
        updateStatus("Data refreshed!", "success");
        animateStatus();
    }

    @FXML
    private void handleSearch() {
        // Handled by search listener
    }

    @FXML
    private void handleExport() {
        updateStatus("Export feature - Would export customer data to CSV", "info");
    }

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
                // If no dashboard FXML found, show error
                updateStatus("Dashboard view not found. Please check FXML files.", "error");
                showAlert("Navigation Error",
                        "Could not find admin dashboard FXML file.\n\n" +
                                "Expected locations:\n" +
                                "• /com/example/vehicle_identification_system/admin-dashboard-view.fxml\n" +
                                "• /com/example/vehicle_identification_system/main-view.fxml",
                        Alert.AlertType.ERROR);
            }
        } catch (IOException e) {
            e.printStackTrace();
            updateStatus("Error going back: " + e.getMessage(), "error");
            showAlert("Navigation Error", "Failed to load admin dashboard: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Alternative simple goBack method - just closes the current window
     * Use this if the above doesn't work
     */
    @FXML
    private void goBackSimple() {
        Stage stage = (Stage) statusLabel.getScene().getWindow();
        stage.close();
        updateStatus("Customer management closed.", "info");
    }

    private void loadCustomers() {
        if (headerProgress != null) headerProgress.setVisible(true);

        try {
            customerList.clear();
            java.util.List<Customer> customers = customerDAO.getAllCustomers();
            System.out.println("Found " + customers.size() + " customers");

            customerList.addAll(customers);
            filteredList.setAll(customerList);

            updateStatistics();

            int pageCount = (int) Math.ceil(customerList.size() / (double) ITEMS_PER_PAGE);
            customerPagination.setPageCount(Math.max(pageCount, 1));

            filterCustomers("");
            updateStatus("Loaded " + customerList.size() + " customers", "success");

        } catch (SQLException e) {
            updateStatus("Error loading customers: " + e.getMessage(), "error");
            e.printStackTrace();
        } finally {
            if (headerProgress != null) headerProgress.setVisible(false);
        }
    }

    private void updateStatistics() {
        int total = customerList.size();
        totalCustomersLabel.setText(String.valueOf(total));
        customersProgress.setProgress(Math.min(total / 50.0, 1.0));

        long verifiedEmails = customerList.stream()
                .filter(c -> c.getEmail() != null && c.getEmail().contains("@"))
                .count();
        verifiedEmailsLabel.setText(String.valueOf(verifiedEmails));
        emailsProgress.setProgress(Math.min(verifiedEmails / 50.0, 1.0));

        long activePhones = customerList.stream()
                .filter(c -> c.getPhone() != null && c.getPhone().length() >= 8)
                .count();
        activePhonesLabel.setText(String.valueOf(activePhones));
        if (phonesIndicator != null) {
            phonesIndicator.setProgress(Math.min(activePhones / 50.0, 1.0));
        }
    }

    private void clearFields() {
        nameField.clear();
        addressField.clear();
        phoneField.clear();
        emailField.clear();
        if (passwordField != null) passwordField.clear();
        if (formStatusLabel != null) formStatusLabel.setText("");
    }

    private void showProgress(boolean show) {
        if (progressIndicator != null) progressIndicator.setVisible(show);
        if (headerProgress != null) headerProgress.setVisible(show);
    }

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
        if (formStatusLabel != null && type.equals("error")) {
            formStatusLabel.setText(message);
            formStatusLabel.setStyle("-fx-text-fill: #e74c3c;");
        }
    }

    private void animateStatus() {
        if (statusLabel == null) return;
        FadeTransition fade = new FadeTransition(Duration.seconds(3), statusLabel);
        fade.setFromValue(1);
        fade.setToValue(0.3);
        fade.setCycleCount(2);
        fade.setAutoReverse(true);
        fade.play();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}