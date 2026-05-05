package com.example.vehicle_identification_system.dao;

import com.example.vehicle_identification_system.database.ConnectionManager;
import com.example.vehicle_identification_system.model.Vehicle;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {

    public List<Vehicle> getAllVehicles() throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM Vehicle ORDER BY vehicle_id";

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                vehicles.add(new Vehicle(
                        rs.getInt("vehicle_id"),
                        rs.getString("registration_number"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getInt("year"),
                        rs.getInt("owner_id")
                ));
            }
        }
        return vehicles;
    }

    public void addVehicle(String registrationNumber, String make, String model, int year, int ownerId) throws SQLException {
        String sql = "INSERT INTO Vehicle (registration_number, make, model, year, owner_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, registrationNumber);
            ps.setString(2, make);
            ps.setString(3, model);
            ps.setInt(4, year);
            ps.setInt(5, ownerId);
            ps.executeUpdate();
        }
    }
}