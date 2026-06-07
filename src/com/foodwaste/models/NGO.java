package com.foodwaste.models;

/**
 * Class representing an NGO / Charity user.
 * Demonstrates Inheritance and Polymorphism.
 */
public class NGO extends User {
    private String registrationNumber; // NGO Registration Certificate ID
    private int capacity;              // Estimated meals served capacity

    public NGO(int id, String username, String password, String name, String contact, String address, String registrationNumber, int capacity) {
        super(id, username, password, name, contact, address, "NGO");
        this.registrationNumber = registrationNumber;
        this.capacity = capacity;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public String getWelcomeMessage() {
        return "Welcome NGO Partner: " + getName() + " (Reg No: " + registrationNumber + ")";
    }
}
