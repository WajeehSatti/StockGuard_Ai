package com.example.stockguard_ai.utils;

import android.content.Context;

import com.example.stockguard_ai.models.OrderItem;
import com.example.stockguard_ai.models.Product;

import java.util.ArrayList;
import java.util.List;

public class CartManager {

    private static CartManager instance;
    private final List<OrderItem> items;
    private String shopId;

    public CartManager() {
        items = new ArrayList<>();
        shopId = "";
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public static synchronized CartManager getInstance(Context context) {
        return getInstance();
    }

    public List<OrderItem> getCartItems() {
        return new ArrayList<>(items);
    }

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        if (this.shopId != null && !this.shopId.isEmpty() && !this.shopId.equals(shopId)) {
            // New shop cart: reset current cart items
            items.clear();
        }
        this.shopId = shopId;
    }

    public void addItem(OrderItem newItem) {
        if (newItem == null) return;
        for (OrderItem item : items) {
            if (item.getProductId().equals(newItem.getProductId())) {
                item.setQuantity(item.getQuantity() + newItem.getQuantity());
                return;
            }
        }
        items.add(newItem);
    }

    public void addItem(Product product, int quantity) {
        if (product == null || quantity <= 0) return;
        setShopId(product.getShopId());
        addItem(new OrderItem(
                product.getId(),
                product.getName(),
                quantity,
                product.getPrice()
        ));
    }

    public void removeItem(String productId) {
        if (productId == null) return;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProductId().equals(productId)) {
                items.remove(i);
                break;
            }
        }
        if (items.isEmpty()) {
            shopId = "";
        }
    }

    public void updateQuantity(String productId, int newQuantity) {
        if (productId == null) return;
        if (newQuantity <= 0) {
            removeItem(productId);
            return;
        }
        for (OrderItem item : items) {
            if (item.getProductId().equals(productId)) {
                item.setQuantity(newQuantity);
                return;
            }
        }
    }

    public void clearCart() {
        items.clear();
        shopId = "";
    }

    public double getTotalAmount() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getTotalPrice();
        }
        return total;
    }

    public int getItemCount() {
        int count = 0;
        for (OrderItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }
}
