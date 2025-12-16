
package org.example.smesterproject002;


public class Logistics implements Deliverable{
    @Override
    public void deliverOrder(Order order) {
        System.out.println("   [Logistics] Status: Driver picked up package. Delivering via Truck.");
    }

}