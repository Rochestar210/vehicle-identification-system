package com.example.vehicle_identification_system.model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class Vehicle {
    private final SimpleIntegerProperty vehicleId;
    private final SimpleStringProperty registrationNumber;
    private final SimpleStringProperty make;
    private final SimpleStringProperty model;
    private final SimpleIntegerProperty year;
    private final SimpleIntegerProperty ownerId;

    public Vehicle(int vehicleId, String registrationNumber, String make, String model, int year, int ownerId) {
        this.vehicleId = new SimpleIntegerProperty(vehicleId);
        this.registrationNumber = new SimpleStringProperty(registrationNumber);
        this.make = new SimpleStringProperty(make);
        this.model = new SimpleStringProperty(model);
        this.year = new SimpleIntegerProperty(year);
        this.ownerId = new SimpleIntegerProperty(ownerId);
    }

    public SimpleIntegerProperty vehicleIdProperty() { return vehicleId; }
    public SimpleStringProperty registrationNumberProperty() { return registrationNumber; }
    public SimpleStringProperty makeProperty() { return make; }
    public SimpleStringProperty modelProperty() { return model; }
    public SimpleIntegerProperty yearProperty() { return year; }
    public SimpleIntegerProperty ownerIdProperty() { return ownerId; }
}