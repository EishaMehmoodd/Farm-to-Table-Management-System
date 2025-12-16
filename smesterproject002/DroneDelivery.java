package org.example.smesterproject002;


public class DroneDelivery implements Deliverable{
    @Override
    public void deliverOrder(Order order) {
        System.out.println("   [Drone] Status: UAV Launched. Delivering via Air.");
    }
}