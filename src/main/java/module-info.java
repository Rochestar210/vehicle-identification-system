module com.example.vehicle_identification_system {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;
    requires javafx.base;

    opens com.example.vehicle_identification_system to javafx.fxml;
    opens com.example.vehicle_identification_system.controllers to javafx.fxml;
    opens com.example.vehicle_identification_system.model to javafx.base;

    exports com.example.vehicle_identification_system;
    exports com.example.vehicle_identification_system.controllers;
    exports com.example.vehicle_identification_system.model;
}