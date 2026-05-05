package com.example.vehicle_identification_system.model;
import javafx.beans.property.SimpleStringProperty;


// INHERITANCE - PoliceOfficer extends Person
public class PoliceOfficer extends Person {

    private final SimpleStringProperty badgeNumber;
    private final SimpleStringProperty department;

    public PoliceOfficer(int officerId, String name, String phone, String email,
                         String badgeNumber, String department) {
        super(officerId, name, phone, email);
        this.badgeNumber = new SimpleStringProperty(badgeNumber);
        this.department = new SimpleStringProperty(department);
    }

    public SimpleStringProperty badgeNumberProperty() { return badgeNumber; }
    public SimpleStringProperty departmentProperty() { return department; }

    public String getBadgeNumber() { return badgeNumber.get(); }
    public String getDepartment() { return department.get(); }

    @Override
    public String getRole() {
        return "Police Officer";
    }

    @Override
    public String getContactInfo() {
        return "Officer: " + getName() + ", Badge: " + getBadgeNumber() + ", Dept: " + getDepartment();
    }
}