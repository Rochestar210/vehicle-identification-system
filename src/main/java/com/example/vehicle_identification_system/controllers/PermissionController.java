package com.example.vehicle_identification_system.controllers;

import com.example.vehicle_identification_system.database.ConnectionManager;
import javafx.beans.property.SimpleBooleanProperty;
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

public class PermissionController {

    @FXML private ComboBox<String> userComboBox;
    @FXML private TableView<ModulePermission> permissionTable;
    @FXML private TableColumn<ModulePermission, String> colModule;
    @FXML private TableColumn<ModulePermission, Boolean> colCanRead;
    @FXML private TableColumn<ModulePermission, Boolean> colCanWrite;
    @FXML private TableColumn<ModulePermission, Boolean> colCanDelete;
    @FXML private Label statusLabel;

    private ObservableList<ModulePermission> permissionList = FXCollections.observableArrayList();
    private int selectedUserId = -1;

    public static class ModulePermission {
        private final SimpleStringProperty moduleName;
        private final SimpleBooleanProperty canRead;
        private final SimpleBooleanProperty canWrite;
        private final SimpleBooleanProperty canDelete;

        public ModulePermission(String moduleName, boolean canRead, boolean canWrite, boolean canDelete) {
            this.moduleName = new SimpleStringProperty(moduleName);
            this.canRead = new SimpleBooleanProperty(canRead);
            this.canWrite = new SimpleBooleanProperty(canWrite);
            this.canDelete = new SimpleBooleanProperty(canDelete);
        }

        public SimpleStringProperty moduleNameProperty() { return moduleName; }
        public SimpleBooleanProperty canReadProperty() { return canRead; }
        public SimpleBooleanProperty canWriteProperty() { return canWrite; }
        public SimpleBooleanProperty canDeleteProperty() { return canDelete; }

        public String getModuleName() { return moduleName.get(); }
        public boolean isCanRead() { return canRead.get(); }
        public boolean isCanWrite() { return canWrite.get(); }
        public boolean isCanDelete() { return canDelete.get(); }

        public void setCanRead(boolean value) { canRead.set(value); }
        public void setCanWrite(boolean value) { canWrite.set(value); }
        public void setCanDelete(boolean value) { canDelete.set(value); }
    }

    @FXML
    public void initialize() {
        colModule.setCellValueFactory(new PropertyValueFactory<>("moduleName"));
        colCanRead.setCellValueFactory(cellData -> cellData.getValue().canReadProperty().asObject());
        colCanWrite.setCellValueFactory(cellData -> cellData.getValue().canWriteProperty().asObject());
        colCanDelete.setCellValueFactory(cellData -> cellData.getValue().canDeleteProperty().asObject());

        loadUsers();
    }

    private void loadUsers() {
        userComboBox.getItems().clear();
        String sql = "SELECT user_id, username, role FROM SystemUser WHERE is_active = TRUE ORDER BY user_id";

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                userComboBox.getItems().add(rs.getInt("user_id") + " - " + rs.getString("username") + " (" + rs.getString("role") + ")");
            }
        } catch (SQLException e) {
            statusLabel.setText("Error loading users: " + e.getMessage());
        }
    }

    @FXML
    private void handleUserSelected() {
        String selected = userComboBox.getValue();
        if (selected != null) {
            selectedUserId = Integer.parseInt(selected.split(" - ")[0]);
            loadPermissions();
        }
    }

    @FXML
    private void handleLoadPermissions() {
        if (selectedUserId == -1) {
            statusLabel.setText("Please select a user first!");
            return;
        }
        loadPermissions();
    }

    private void loadPermissions() {
        permissionList.clear();
        String[] modules = {"CUSTOMERS", "VEHICLES", "POLICE", "SERVICE", "INSURANCE", "USERS"};

        String sql = "SELECT module_name, can_read, can_write, can_delete FROM ModulePermission WHERE user_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedUserId);
            ResultSet rs = ps.executeQuery();

            java.util.Map<String, ModulePermission> existingPerms = new java.util.HashMap<>();
            while (rs.next()) {
                String module = rs.getString("module_name");
                existingPerms.put(module, new ModulePermission(
                        module,
                        rs.getBoolean("can_read"),
                        rs.getBoolean("can_write"),
                        rs.getBoolean("can_delete")
                ));
            }

            for (String module : modules) {
                if (existingPerms.containsKey(module)) {
                    permissionList.add(existingPerms.get(module));
                } else {
                    permissionList.add(new ModulePermission(module, true, false, false));
                }
            }

            permissionTable.setItems(permissionList);
            statusLabel.setText("Loaded permissions for user ID: " + selectedUserId);

        } catch (SQLException e) {
            statusLabel.setText("Error loading permissions: " + e.getMessage());
        }
    }

    @FXML
    private void handleSavePermissions() {
        if (selectedUserId == -1) {
            statusLabel.setText("Please select a user first!");
            return;
        }

        String deleteSql = "DELETE FROM ModulePermission WHERE user_id = ?";
        String insertSql = "INSERT INTO ModulePermission (user_id, module_name, can_read, can_write, can_delete) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                ps.setInt(1, selectedUserId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                for (ModulePermission perm : permissionList) {
                    ps.setInt(1, selectedUserId);
                    ps.setString(2, perm.getModuleName());
                    ps.setBoolean(3, perm.isCanRead());
                    ps.setBoolean(4, perm.isCanWrite());
                    ps.setBoolean(5, perm.isCanDelete());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn.commit();
            statusLabel.setText("Permissions saved successfully!");

        } catch (SQLException e) {
            statusLabel.setText("Error saving permissions: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadUsers();
        if (selectedUserId != -1) {
            loadPermissions();
        }
        statusLabel.setText("Refreshed!");
    }

    // ===== BACK TO DASHBOARD =====
    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vehicle_identification_system/main-view.fxml"));
            Parent dashboard = loader.load();

            MainController mainController = loader.getController();
            mainController.setLoggedInUser("ADMIN", "ADMIN");

            Stage stage = (Stage) statusLabel.getScene().getWindow();
            Scene scene = new Scene(dashboard, 1200, 800);
            stage.setScene(scene);
            stage.setTitle("Vehicle Identification System - Admin Dashboard");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Error going back: " + e.getMessage());
        }
    }

    // ===== LOGOUT =====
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
            e.printStackTrace();
            statusLabel.setText("Error logging out: " + e.getMessage());
        }
    }
}