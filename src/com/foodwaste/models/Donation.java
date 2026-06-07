package com.foodwaste.models;

/**
 * Class representing a food donation entry.
 */
public class Donation {
    private int id;
    private int donorId;
    private String donorName; // Cache for UI display convenience
    private String foodItem;
    private double quantity; // in kg or servings
    private String expiryTime; // E.g., "YYYY-MM-DD HH:MM"
    private String pickupLocation;
    private String status; // "PENDING", "ACCEPTED", "DELIVERED"
    private String createdAt;

    // Constructor for creating new donations
    public Donation(int donorId, String foodItem, double quantity, String expiryTime, String pickupLocation) {
        this.donorId = donorId;
        this.foodItem = foodItem;
        this.quantity = quantity;
        this.expiryTime = expiryTime;
        this.pickupLocation = pickupLocation;
        this.status = "PENDING";
    }

    // Full constructor for database loads
    public Donation(int id, int donorId, String donorName, String foodItem, double quantity, String expiryTime, String pickupLocation, String status, String createdAt) {
        this.id = id;
        this.donorId = donorId;
        this.donorName = donorName;
        this.foodItem = foodItem;
        this.quantity = quantity;
        this.expiryTime = expiryTime;
        this.pickupLocation = pickupLocation;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDonorId() {
        return donorId;
    }

    public void setDonorId(int donorId) {
        this.donorId = donorId;
    }

    public String getDonorName() {
        return donorName;
    }

    public void setDonorName(String donorName) {
        this.donorName = donorName;
    }

    public String getFoodItem() {
        return foodItem;
    }

    public void setFoodItem(String foodItem) {
        this.foodItem = foodItem;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getExpiryTime() {
        return expiryTime;
    }

    public void setExpiryTime(String expiryTime) {
        this.expiryTime = expiryTime;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
