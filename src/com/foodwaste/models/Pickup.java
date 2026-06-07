package com.foodwaste.models;

/**
 * Class representing a pickup transaction between a donation and an NGO.
 */
public class Pickup {
    private int id;
    private int donationId;
    private int ngoId;
    private String ngoName;      // Cached for UI convenience
    private String donorName;    // Cached for UI convenience
    private String foodItem;     // Cached for UI convenience
    private String pickupStatus; // "ACCEPTED", "DELIVERED"
    private String actionDate;

    // Full constructor for database loads
    public Pickup(int id, int donationId, int ngoId, String ngoName, String donorName, String foodItem, String pickupStatus, String actionDate) {
        this.id = id;
        this.donationId = donationId;
        this.ngoId = ngoId;
        this.ngoName = ngoName;
        this.donorName = donorName;
        this.foodItem = foodItem;
        this.pickupStatus = pickupStatus;
        this.actionDate = actionDate;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDonationId() {
        return donationId;
    }

    public void setDonationId(int donationId) {
        this.donationId = donationId;
    }

    public int getNgoId() {
        return ngoId;
    }

    public void setNgoId(int ngoId) {
        this.ngoId = ngoId;
    }

    public String getNgoName() {
        return ngoName;
    }

    public void setNgoName(String ngoName) {
        this.ngoName = ngoName;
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

    public String getPickupStatus() {
        return pickupStatus;
    }

    public void setPickupStatus(String pickupStatus) {
        this.pickupStatus = pickupStatus;
    }

    public String getActionDate() {
        return actionDate;
    }

    public void setActionDate(String actionDate) {
        this.actionDate = actionDate;
    }
}
