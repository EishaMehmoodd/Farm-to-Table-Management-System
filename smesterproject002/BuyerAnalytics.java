
package org.example.smesterproject002;

import java.io.Serializable;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class BuyerAnalytics implements Serializable {

    public static void showTopSalesProductsForBuyer(List<Product> marketCatalog) {

        Collections.sort(marketCatalog, Comparator.comparingInt(Product::getTotalUnitsSold).reversed());

        System.out.println("\n########## TOP SELLING PRODUCTS ##########");
        int rank = 1;
        for (Product p : marketCatalog) {
            System.out.println(rank + ". " + p.getName() + " | Sold: " + p.getTotalUnitsSold() + " units");
            rank++;
        }
        System.out.println("######################################################\n");
    }
}