package com.example.stockguard_ai.firebase;

import android.content.Context;

import com.example.stockguard_ai.models.InventoryEvent;
import com.example.stockguard_ai.models.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StockTransactionManager {

    private static StockTransactionManager instance;
    private final FirestoreManager firestoreManager;

    public StockTransactionManager(Context context) {
        this.firestoreManager = FirestoreManager.getInstance(context);
    }

    public static synchronized StockTransactionManager getInstance(Context context) {
        if (instance == null) {
            instance = new StockTransactionManager(context.getApplicationContext());
        }
        return instance;
    }

    public synchronized boolean reserveStock(String productId, int quantity) {
        if (productId == null || quantity <= 0) return false;
        Product product = firestoreManager.getProductById(productId);
        if (product == null) return false;

        if (product.availableQuantity() >= quantity) {
            product.setReservedQuantity(product.getReservedQuantity() + quantity);
            firestoreManager.saveProduct(product);

            InventoryEvent event = new InventoryEvent(
                    "evt_" + UUID.randomUUID().toString().substring(0, 8),
                    productId,
                    product.getShopId(),
                    "RESERVATION",
                    quantity,
                    System.currentTimeMillis(),
                    "Reserved " + quantity + " units for order"
            );
            firestoreManager.addInventoryEvent(event);
            return true;
        }
        return false;
    }

    public synchronized boolean releaseStock(String productId, int quantity) {
        if (productId == null || quantity <= 0) return false;
        Product product = firestoreManager.getProductById(productId);
        if (product == null) return false;

        int newReserved = Math.max(0, product.getReservedQuantity() - quantity);
        product.setReservedQuantity(newReserved);
        firestoreManager.saveProduct(product);

        InventoryEvent event = new InventoryEvent(
                "evt_" + UUID.randomUUID().toString().substring(0, 8),
                productId,
                product.getShopId(),
                "CANCEL_RESERVATION",
                -quantity,
                System.currentTimeMillis(),
                "Released " + quantity + " reserved units"
        );
        firestoreManager.addInventoryEvent(event);
        return true;
    }

    public synchronized boolean completeSale(String productId, int quantity) {
        if (productId == null || quantity <= 0) return false;
        Product product = firestoreManager.getProductById(productId);
        if (product == null) return false;

        product.setStockQuantity(Math.max(0, product.getStockQuantity() - quantity));
        product.setReservedQuantity(Math.max(0, product.getReservedQuantity() - quantity));
        firestoreManager.saveProduct(product);

        InventoryEvent event = new InventoryEvent(
                "evt_" + UUID.randomUUID().toString().substring(0, 8),
                productId,
                product.getShopId(),
                "SALE",
                -quantity,
                System.currentTimeMillis(),
                "Completed sale of " + quantity + " units"
        );
        firestoreManager.addInventoryEvent(event);
        return true;
    }

    public synchronized boolean restockProduct(String productId, int quantity) {
        if (productId == null || quantity <= 0) return false;
        Product product = firestoreManager.getProductById(productId);
        if (product == null) return false;

        product.setStockQuantity(product.getStockQuantity() + quantity);
        firestoreManager.saveProduct(product);

        InventoryEvent event = new InventoryEvent(
                "evt_" + UUID.randomUUID().toString().substring(0, 8),
                productId,
                product.getShopId(),
                "RESTOCK",
                quantity,
                System.currentTimeMillis(),
                "Restocked " + quantity + " units"
        );
        firestoreManager.addInventoryEvent(event);
        return true;
    }

    public List<InventoryEvent> getInventoryEvents(String shopId) {
        return firestoreManager.getInventoryEventsByShop(shopId);
    }

    public List<InventoryEvent> getInventoryEventsForProduct(String productId) {
        List<InventoryEvent> result = new ArrayList<>();
        if (productId == null) return result;
        for (InventoryEvent evt : firestoreManager.getInventoryEvents()) {
            if (evt.getProductId() != null && evt.getProductId().equals(productId)) {
                result.add(evt);
            }
        }
        return result;
    }
}
