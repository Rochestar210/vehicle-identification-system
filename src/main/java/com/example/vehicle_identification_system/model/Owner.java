package com.example.vehicle_identification_system.model;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleIntegerProperty;

// INHERITANCE - Owner also extends Person
public class Owner extends Person {

    private final SimpleStringProperty vehicleCount;

    public Owner(int ownerId, String name, String phone, String email, String vehicleCount) {
        super(ownerId, name, phone, email);
        this.vehicleCount = new SimpleStringProperty(vehicleCount);
    }

    public SimpleStringProperty vehicleCountProperty() { return vehicleCount; }
    public String getVehicleCount() { return vehicleCount.get(); }

    @Override
    public String getRole() {
        return "Vehicle Owner";
    }

    @Override
    public String getContactInfo() {
        return "Owner: " + getName() + ", Vehicles: " + getVehicleCount();
    }
}