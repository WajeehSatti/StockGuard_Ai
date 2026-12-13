package com.example.stockguard_ai.firebase;

import android.content.Context;

import com.example.stockguard_ai.models.Order;
import com.example.stockguard_ai.models.Product;

import java.util.List;

public class FirestoreTools {
    private final FirestoreManager firestoreManager;

    public FirestoreTools(Context context) {
        this.firestoreManager = FirestoreManager.getInstance(context);
    }

    public String getProductsByCategoryAndPrice(String category, double maxPrice) {
        List<Product> products = firestoreManager.getProducts();
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (Product p : products) {
            boolean matchesCategory = category == null || category.isEmpty() || category.equalsIgnoreCase("all") || p.getCategory().equalsIgnoreCase(category);
            boolean matchesPrice = p.getPrice() <= maxPrice;
            if (matchesCategory && matchesPrice) {
                count++;
                sb.append("• ").append(p.getName())
                        .append(" - PKR ").append(String.format("%.2f", p.getPrice()))
                        .append(" (Category: ").append(p.getCategory())
                        .append(", In Stock: ").append(p.availableQuantity()).append(")\n");
            }
        }
        if (count == 0) {
            return "No products found matching category '" + category + "' under PKR " + maxPrice;
        }
        return sb.toString();
    }

    public String getLowStockProducts() {
        List<Product> products = firestoreManager.getProducts();
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (Product p : products) {
            if (p.availableQuantity() < 5) {
                count++;
                sb.append("• ").append(p.getName())
                        .append(" - Only ").append(p.availableQuantity()).append(" units left in stock.\n");
            }
        }
        if (count == 0) {
            return "All products have healthy stock levels (5+ units available).";
        }
        return sb.toString();
    }

    public String getOrderStatus(String orderId) {
        Order order = firestoreManager.getOrderById(orderId);
        if (order != null) {
            return "Order #" + order.getId() + " | Status: " + order.getStatus() + " | Total: PKR " + order.getTotalAmount() + " | Customer: " + order.getCustomerName();
        }
        return "Order not found with ID: " + orderId;
    }
}
