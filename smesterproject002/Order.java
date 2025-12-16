
package org.example.smesterproject002;

import java.io.Serializable;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;

    public Buyer buyer;
    public Product product;
    public Farmer farmer;
    public int quantity;
    public Deliverable deliveryMethod;
    private double totalPrice;

    private int rating = 0;
    private String review = "";

    public Order(Buyer buyer, Product product, int quantity, Farmer farmer, Deliverable deliveryMethod) {
        this.buyer = buyer;
        this.product = product;
        this.quantity = quantity;
        this.farmer = farmer;
        this.deliveryMethod = deliveryMethod;
    }

    public void processOrder(String season, String festival) {
        // . Calculate Price
        double unitPrice = product.getDynamicPrice(season, festival);
        double total = unitPrice * quantity;

        // . Apply Discount
        if (buyer.getSubscriptionPlan() != null) {
            double discount = buyer.getSubscriptionPlan().calculateDiscount(total);
            total -= discount;
        }
        this.totalPrice = total;

        // . Update Inventory & Wallet
        product.reduceStock(quantity);
        product.addSales(quantity);
        farmer.addEarnings(total);

        // . Deliver & Notify
        if (deliveryMethod != null) deliveryMethod.deliverOrder(this);

        NotificationSystem.sendAlert(buyer, "Order Successful! Paid: " + String.format("%.2f", totalPrice));
    }

    public double getTotalPaid() {
        return totalPrice;
    }



    public void setRating(int value) {
        this.rating = value;
    }

    public int getRating() {
        return rating;
    }

    public void setReview(String text) {
        this.review = text;
    }

    public String getReview() {
        return review;
    }
}