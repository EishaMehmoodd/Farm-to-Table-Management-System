
package org.example.smesterproject002;

import java.io.Serializable;

public class Buyer extends User implements Serializable {
    private static final long serialVersionUID = 1L;

    private SubscriptionPlan subscription;

    public Buyer(String name, String id, String contact, String username, String password, SubscriptionPlan subscription) {
        super(name, id, contact, username, password);
        this.subscription = subscription;
    }

    public SubscriptionPlan getSubscriptionPlan() {
        return subscription;
    }
}