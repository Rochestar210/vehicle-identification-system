package com.example.vehicle_identification_system.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages database connections for the Vehicle Identification System.
 * Uses PostgreSQL JDBC driver to establish connections to the database.
 *
 * @author Your Name
 * @version 1.0
 */
public class ConnectionManager {

    /** PostgreSQL database connection URL */
    private static final String URL = "jdbc:postgresql://localhost:5432/vehicle_system";

    /** Database username */
    private static final String USER = "postgres";

    /** Database password */
    private static final String PASSWORD = "00000000";

    /**
     * Private constructor to prevent instantiation.
     * This is a utility class.
     */
    private ConnectionManager() {}

    /**
     * Establishes and returns a connection to the PostgreSQL database.
     *
     * @return Connection object to the database
     * @throws SQLException if a database access error occurs or driver not found
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL Driver not found!", e);
        }
    }
}