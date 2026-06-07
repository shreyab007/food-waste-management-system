package com.foodwaste.models;

/**
 * Abstract class representing a generic user in the system.
 * Demonstrates the concept of Inheritance (as base class) and Encapsulation.
 */
public abstract class User {
    private int id;
    private String username;
    private String password;
    private String name;
    private String contact;
    private String address;
    private String role; // "DONOR" or "NGO"

    // Constructor
    public User(int id, String username, String password, String name, String contact, String address, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.name = name;
        this.contact = contact;
        this.address = address;
        this.role = role;
    }

    // Getters and Setters (Encapsulation)
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    /**
     * Polymorphic method to display user type specific welcome message.
     */
    public abstract String getWelcomeMessage();
}
