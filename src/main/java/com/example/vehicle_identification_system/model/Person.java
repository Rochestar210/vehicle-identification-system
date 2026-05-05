package com.example.vehicle_identification_system.model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 * Abstract base class representing a Person in the Vehicle Identification System.
 * This class provides common attributes and methods for all person types.
 *
 * @author Your Name
 * @version 1.0
 * @since 2024
 */
public abstract class Person {

    protected final SimpleIntegerProperty id;
    protected final SimpleStringProperty name;
    protected final SimpleStringProperty phone;
    protected final SimpleStringProperty email;

    /**
     * Constructor for Person class.
     *
     * @param id    Unique identifier for the person
     * @param name  Full name of the person
     * @param phone Contact phone number
     * @param email Email address of the person
     */
    public Person(int id, String name, String phone, String email) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.phone = new SimpleStringProperty(phone);
        this.email = new SimpleStringProperty(email);
    }

    /**
     * Returns the ID property for JavaFX binding.
     *
     * @return SimpleIntegerProperty containing the ID
     */
    public SimpleIntegerProperty idProperty() { return id; }

    /**
     * Returns the name property for JavaFX binding.
     *
     * @return SimpleStringProperty containing the name
     */
    public SimpleStringProperty nameProperty() { return name; }

    /**
     * Returns the phone property for JavaFX binding.
     *
     * @return SimpleStringProperty containing the phone number
     */
    public SimpleStringProperty phoneProperty() { return phone; }

    /**
     * Returns the email property for JavaFX binding.
     *
     * @return SimpleStringProperty containing the email address
     */
    public SimpleStringProperty emailProperty() { return email; }

    /**
     * Gets the person's ID.
     *
     * @return int representing the person's ID
     */
    public int getId() { return id.get(); }

    /**
     * Gets the person's name.
     *
     * @return String containing the person's name
     */
    public String getName() { return name.get(); }

    /**
     * Gets the person's phone number.
     *
     * @return String containing the phone number
     */
    public String getPhone() { return phone.get(); }

    /**
     * Gets the person's email address.
     *
     * @return String containing the email address
     */
    public String getEmail() { return email.get(); }

    /**
     * Abstract method to get the role of the person.
     * Must be implemented by all subclasses.
     *
     * @return String representing the person's role
     */
    public abstract String getRole();

    /**
     * Returns contact information for the person.
     * Can be overridden by subclasses for specific formatting.
     *
     * @return String containing formatted contact information
     */
    public String getContactInfo() {
        return "Name: " + getName() + ", Phone: " + getPhone();
    }
}