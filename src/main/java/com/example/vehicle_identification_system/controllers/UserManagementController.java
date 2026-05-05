package com.example.vehicle_identification_system.controllers;

import com.example.vehicle_identification_system.database.ConnectionManager;
import javafx.beans.property.SimpleBooleanProperty;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class UserManagementController {

    @FXML private TextField userIdField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField fullNameField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private CheckBox activeCheckBox;
    @FXML private TableView<SystemUser> userTable;
    @FXML private TableColumn<SystemUser, Integer> colUserId;
    @FXML private TableColumn<SystemUser, String> colUsername;
    @FXML private TableColumn<SystemUser, String> colFullName;
    @FXML private TableColumn<SystemUser, String> colRole;
    @FXML private TableColumn<SystemUser, String> colStatus;
    @FXML private TableColumn<SystemUser, String> colCreatedDate;
    @FXML private Label statusLabel;

    private ObservableList<SystemUser> userList = FXCollections.observableArrayList();
    private SystemUser selectedUser = null;

    // SystemUser inner class
    public static class SystemUser {
        private final SimpleIntegerProperty userId;
        private final SimpleStringProperty username;
        private final SimpleStringProperty fullName;
        private final SimpleStringProperty role;
        private final SimpleBooleanProperty isActive;
        private final SimpleStringProperty createdDate;

        public SystemUser(int userId, String username, String fullName, String role, boolean isActive, String createdDate) {
            this.userId = new SimpleIntegerProperty(userId);
            this.username = new SimpleStringProperty(username);
            this.fullName = new SimpleStringProperty(fullName != null ? fullName : "");
            this.role = new SimpleStringProperty(role);
            this.isActive = new SimpleBooleanProperty(isActive);
            this.createdDate = new SimpleStringProperty(createdDate != null ? createdDate : "");
        }

        public int getUserId() { return userId.get(); }
        public String getUsername() { return username.get(); }
        public String getFullName() { return fullName.get(); }
        public String getRole() { return role.get(); }
        public boolean isActive() { return isActive.get(); }
        public String getCreatedDate() { return createdDate.get(); }
        public void setActive(boolean active) { isActive.set(active); }
    }

    @FXML
    public void initialize() {
        // Setup role combo box
        roleComboBox.getItems().addAll("ADMIN", "POLICE", "WORKSHOP", "INSURANCE", "CUSTOMER");
        roleComboBox.setValue("CUSTOMER");

        // Setup table columns
        colUserId.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getUserId()).asObject());
        colUsername.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getUsername()));
        colFullName.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFullName()));
        colRole.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getRole()));
        colStatus.setCellValueFactory(cellData -> {
            boolean isActive = cellData.getValue().isActive();
            String status = isActive ? "Active" : "Inactive";
            return new SimpleStringProperty(status);
        });
        colCreatedDate.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCreatedDate()));

        // Setup table click handler
        userTable.setOnMouseClicked(event -> {
            selectedUser = userTable.getSelectionModel().getSelectedItem();
            if (selectedUser != null) {
                userIdField.setText(String.valueOf(selectedUser.getUserId()));
                usernameField.setText(selectedUser.getUsername());
                fullNameField.setText(selectedUser.getFullName());
                roleComboBox.setValue(selectedUser.getRole());
                activeCheckBox.setSelected(selectedUser.isActive());
                passwordField.clear();
                statusLabel.setText("Selected user: " + selectedUser.getUsername());
            }
        });

        createTableIfNotExists();
        loadUsers();
    }

    @FXML
    private void handleAddUser() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String role = roleComboBox.getValue();
        boolean isActive = activeCheckBox.isSelected();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Please enter username and password!", Alert.AlertType.ERROR);
            return;
        }

        String sql = "INSERT INTO SystemUser (username, password, full_name, role, is_active, created_date) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, fullName);
            ps.setString(4, role);
            ps.setBoolean(5, isActive);
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();

            showAlert("Success", "User '" + username + "' added successfully!", Alert.AlertType.INFORMATION);
            clearForm();
            loadUsers();

        } catch (SQLException e) {
            if (e.getMessage().contains("unique constraint") || e.getMessage().contains("duplicate")) {
                showAlert("Error", "Username already exists!", Alert.AlertType.ERROR);
            } else {
                showAlert("Error", "Database error: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void handleUpdateUser() {
        if (selectedUser == null) {
            showAlert("Warning", "Please select a user to update from the table!", Alert.AlertType.WARNING);
            return;
        }

        String username = usernameField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String role = roleComboBox.getValue();
        boolean isActive = activeCheckBox.isSelected();

        if (username.isEmpty()) {
            showAlert("Error", "Username cannot be empty!", Alert.AlertType.ERROR);
            return;
        }

        try (Connection conn = ConnectionManager.getConnection()) {
            String sql;
            PreparedStatement ps;

            if (!passwordField.getText().trim().isEmpty()) {
                sql = "UPDATE SystemUser SET username = ?, password = ?, full_name = ?, role = ?, is_active = ? WHERE user_id = ?";
                ps = conn.prepareStatement(sql);
                ps.setString(1, username);
                ps.setString(2, passwordField.getText().trim());
                ps.setString(3, fullName);
                ps.setString(4, role);
                ps.setBoolean(5, isActive);
                ps.setInt(6, selectedUser.getUserId());
            } else {
                sql = "UPDATE SystemUser SET username = ?, full_name = ?, role = ?, is_active = ? WHERE user_id = ?";
                ps = conn.prepareStatement(sql);
                ps.setString(1, username);
                ps.setString(2, fullName);
                ps.setString(3, role);
                ps.setBoolean(4, isActive);
                ps.setInt(5, selectedUser.getUserId());
            }

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                showAlert("Success", "User '" + username + "' updated successfully!", Alert.AlertType.INFORMATION);
                clearForm();
                loadUsers();
                selectedUser = null;
            }
            ps.close();
        } catch (SQLException e) {
            showAlert("Error", "Error updating user: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleSaveStatus() {
        if (selectedUser == null) {
            showAlert("No Selection", "Please select a user from the table first!", Alert.AlertType.WARNING);
            return;
        }

        boolean newStatus = activeCheckBox.isSelected();
        String statusText = newStatus ? "ACTIVATED" : "DEACTIVATED";

        String sql = "UPDATE SystemUser SET is_active = ? WHERE user_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, newStatus);
            ps.setInt(2, selectedUser.getUserId());

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                showAlert("Status Saved",
                        "User '" + selectedUser.getUsername() + "' has been " + statusText + "!\n" +
                                (newStatus ? "They can now log in." : "They CANNOT log in anymore."),
                        Alert.AlertType.INFORMATION);
                loadUsers();
                statusLabel.setText("✓ Status saved: " + selectedUser.getUsername() + " is now " + (newStatus ? "Active" : "Inactive"));

                // Update the selected user reference
                for (SystemUser u : userList) {
                    if (u.getUserId() == selectedUser.getUserId()) {
                        selectedUser = u;
                        break;
                    }
                }
            }
        } catch (SQLException e) {
            showAlert("Database Error", "Error saving status: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleDeleteUser() {
        if (selectedUser == null) {
            showAlert("Warning", "Please select a user to delete from the table!", Alert.AlertType.WARNING);
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete User");
        alert.setContentText("Are you sure you want to delete user '" + selectedUser.getUsername() + "'?\n\nThis action cannot be undone!");

        if (alert.showAndWait().get() == ButtonType.OK) {
            String sql = "DELETE FROM SystemUser WHERE user_id = ?";
            try (Connection conn = ConnectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, selectedUser.getUserId());
                int rowsAffected = ps.executeUpdate();
                if (rowsAffected > 0) {
                    showAlert("Success", "User '" + selectedUser.getUsername() + "' deleted successfully!", Alert.AlertType.INFORMATION);
                    clearForm();
                    loadUsers();
                    selectedUser = null;
                }
            } catch (SQLException e) {
                showAlert("Error", "Error deleting user: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        selectedUser = null;
        statusLabel.setText("Form cleared.");
    }

    @FXML
    private void handleRefresh() {
        loadUsers();
        statusLabel.setText("Data refreshed!");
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
            statusLabel.setText("Error going back: " + e.getMessage());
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
            statusLabel.setText("Error logging out: " + e.getMessage());
        }
    }

    private void loadUsers() {
        userList.clear();
        String sql = "SELECT * FROM SystemUser ORDER BY user_id";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String createdDate = rs.getTimestamp("created_date") != null ?
                        rs.getTimestamp("created_date").toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "";
                userList.add(new SystemUser(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("role"),
                        rs.getBoolean("is_active"),
                        createdDate
                ));
            }
            userTable.setItems(userList);

            int activeCount = 0;
            for (SystemUser u : userList) {
                if (u.isActive()) activeCount++;
            }
            statusLabel.setText("Loaded " + userList.size() + " users (" + activeCount + " active, " +
                    (userList.size() - activeCount) + " inactive)");
        } catch (SQLException e) {
            statusLabel.setText("Error loading users: " + e.getMessage());
        }
    }

    private void createTableIfNotExists() {
        String sql = """
            CREATE TABLE IF NOT EXISTS SystemUser (
                user_id SERIAL PRIMARY KEY,
                username VARCHAR(50) UNIQUE NOT NULL,
                password VARCHAR(255) NOT NULL,
                full_name VARCHAR(100),
                role VARCHAR(30) NOT NULL,
                is_active BOOLEAN DEFAULT TRUE,
                created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            // NO DEFAULT USERS - Only reads from existing database
        } catch (SQLException e) {
            statusLabel.setText("Database error: " + e.getMessage());
        }
    }

    private void clearForm() {
        userIdField.clear();
        usernameField.clear();
        passwordField.clear();
        fullNameField.clear();
        roleComboBox.setValue("CUSTOMER");
        activeCheckBox.setSelected(true);
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        statusLabel.setText(message);
    }
}