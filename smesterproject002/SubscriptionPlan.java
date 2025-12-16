
package org.example.smesterproject002;

public enum SubscriptionPlan {
    GOLD("Gold", 0.10),   // 10% Discount
    SILVER("Silver", 0.05), // 5% Discount
    FREE("Free", 0.0);

    public final String planName;
    public final double discountRate;

    SubscriptionPlan(String planName, double discountRate) {
        this.planName = planName;
        this.discountRate = discountRate;
    }

    public double calculateDiscount(double amount) {
        return amount * discountRate;
    }
}