
package org.example.smesterproject002;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import static org.example.smesterproject002.MainApp.products;

public class Farmer extends User implements Serializable {
    private static final long serialVersionUID = 1L;

    // Earnings variable
    private double totalEarnings = 0.0;

    public Farmer(String name, String id, String contact, String username, String password) {
        super(name, id, contact, username, password);
    }
    public void addProduct(Product p) {
        products.add(p);
    }
    public void addEarnings(double amount) {
        this.totalEarnings += amount;
    }

    public double getTotalEarnings() {
        return totalEarnings;
    }
    public void viewEarnings() {
        System.out.println("   $$ Farmer " + this.name + " Total Revenue: " + String.format("%.2f", totalEarnings) + " PKR");
    }
    // --- UPDATED WASTE ALERT LOGIC ---
    public void checkInventoryForWaste(List<Product> globalProducts) {
        for (Product p : globalProducts) {
            if (p.getFarmerUsername().equals(this.username)) {

                // : Low Stock (Less than 5)
                if (p.getQuantity() < 5 && p.getQuantity() > 0) {
                    String msg = "URGENT: " + p.getName() + " is running low (" + p.getQuantity() + " left). Restock soon!";
                    // Duplicate check
                    if(!this.notificationLog.contains(msg)) {
                        NotificationSystem.sendAlert(this, msg);
                    }
                }

                // : High Stock but Low Sales (Waste Risk)
                else if (p.getQuantity() > 50 && p.getTotalUnitsSold() < 5) {
                    String msg = "WASTE ALERT: " + p.getName() + " has high stock but low sales. Consider lowering price.";
                    if(!this.notificationLog.contains(msg)) {
                        NotificationSystem.sendAlert(this, msg);
                    }
                }
            }
        }
    }
}