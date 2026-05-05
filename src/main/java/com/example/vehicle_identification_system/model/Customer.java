package com.example.vehicle_identification_system.model;

import javafx.beans.property.SimpleStringProperty;

// INHERITANCE - Customer extends Person
public class Customer extends Person {

    private final SimpleStringProperty address;

    public Customer(int customerId, String name, String address, String phone, String email) {
        super(customerId, name, phone, email);  // Call parent constructor
        this.address = new SimpleStringProperty(address);
    }

    public SimpleStringProperty addressProperty() { return address; }
    public String getAddress() { return address.get(); }

    // IMPLEMENTING ABSTRACT METHOD (POLYMORPHISM)
    @Override
    public String getRole() {
        return "Customer";
    }

    // OVERRIDING PARENT METHOD (POLYMORPHISM)
    @Override
    public String getContactInfo() {
        return "Customer: " + getName() + ", Address: " + getAddress() + ", Phone: " + getPhone();
    }
}