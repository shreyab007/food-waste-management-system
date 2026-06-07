package com.foodwaste.models;

/**
 * Class representing a Donor (Restaurant, Hotel, Wedding Hall, Individual).
 * Demonstrates Inheritance and Polymorphism.
 */
public class Donor extends User {
    private String businessType; // e.g., "Restaurant", "Hotel", "Wedding Hall", "Individual"

    public Donor(int id, String username, String password, String name, String contact, String address, String businessType) {
        super(id, username, password, name, contact, address, "DONOR");
        this.businessType = businessType;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    @Override
    public String getWelcomeMessage() {
        return "Welcome Donor: " + getName() + " (" + businessType + ")";
    }
}
