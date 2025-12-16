
package org.example.smesterproject002;

import java.io.Serializable;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private double basePrice;
    private int quantity;
    private String preferredSeason;
    private String farmerUsername; // Link to owner
    private int totalUnitsSold = 0;

    public Product(String name, double basePrice, int quantity, String preferredSeason, String farmerUsername) {
        this.name = name;
        this.basePrice = basePrice;
        this.quantity = quantity;
        this.preferredSeason = preferredSeason;
        this.farmerUsername = farmerUsername;
    }

    // --- LOGIC ---
    public double getDynamicPrice(String currentSeason, String festival) {
        double price = basePrice;

        if (!currentSeason.equalsIgnoreCase(preferredSeason)) price *= 1.20; // Off-season

        // Demand Logic
        if (totalUnitsSold >= 100) price *= 1.30;
        else if (totalUnitsSold >= 50) price *= 1.20;

        // Festival Logic
        if (festival != null && (festival.equalsIgnoreCase("Eid") || festival.equalsIgnoreCase("Ramzan"))) {
            price *= 1.15;
        }
        return price;
    }

    public void reduceStock(int q) {
        this.quantity -= q;
    }

    public void addSales(int q) {
        this.totalUnitsSold += q;
    }

    // --- GETTERS  ---
    public String getName() { return name; }
    public double getBasePrice() { return basePrice; }
    public int getQuantity() { return quantity; }
    public int getTotalUnitsSold() { return totalUnitsSold; }
    public String getFarmerUsername() { return farmerUsername; }
    public void setQuantity(int q) { this.quantity = q; }

    public String getPreferredSeason() {
   return preferredSeason; }
}