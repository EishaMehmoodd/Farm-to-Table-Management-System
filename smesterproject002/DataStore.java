
package org.example.smesterproject002;

import java.io.*;
import java.util.List;

public class DataStore {
    private static final String FILE_NAME = "farm_full_data.ser";

    public static void saveData(List<User> users, List<Product> products, List<Order> orders) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(users);
            oos.writeObject(products);
            oos.writeObject(orders);
        } catch (IOException e) {
            System.out.println("Error Saving: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static void loadData(List<User> users, List<Product> products, List<Order> orders) {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        // Try-with-resources
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<User> u = (List<User>) ois.readObject();
            List<Product> p = (List<Product>) ois.readObject();
            List<Order> o = (List<Order>) ois.readObject();

            users.clear(); users.addAll(u);
            products.clear(); products.addAll(p);
            orders.clear(); orders.addAll(o);

            System.out.println("Data Loaded Successfully!");

        } catch (Exception e) {
            // ERROR HANDLING:
            //
            System.out.println("Data Corrupted or Old Version. Resetting...");

            // Direct File Delete Karein
            if(file.exists()) {
                file.delete();
            }

            // Lists clear karein
            users.clear();
            products.clear();
            orders.clear();
            System.out.println("System Reset. Please Create New Account.");
        }
    }
}