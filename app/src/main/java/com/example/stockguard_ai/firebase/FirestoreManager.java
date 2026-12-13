package com.example.stockguard_ai.firebase;

import androidx.annotation.NonNull;
import android.content.Context;
import android.util.Log;

import com.example.stockguard_ai.models.InventoryEvent;
import com.example.stockguard_ai.models.Order;
import com.example.stockguard_ai.models.OrderItem;
import com.example.stockguard_ai.models.Product;
import com.example.stockguard_ai.models.Shop;
import com.example.stockguard_ai.models.User;
import com.example.stockguard_ai.utils.Constants;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

public class FirestoreManager {

    private static final String TAG = "FirestoreManager";
    private static FirestoreManager instance;
    private final Context appContext;
    private final List<Shop> shops;
    private final List<Product> products;
    private final List<Order> orders;
    private final List<User> users;
    private final List<InventoryEvent> inventoryEvents;
    private FirebaseFirestore db;
    private DatabaseReference rtdb;

    public FirestoreManager(Context context) {
        this.appContext = context.getApplicationContext();
        shops = new ArrayList<>();
        products = new ArrayList<>();
        orders = new ArrayList<>();
        users = new ArrayList<>();
        inventoryEvents = new ArrayList<>();

        loadLocalShops();
        loadLocalProducts();
        loadLocalOrders();
        seedSampleData();

        try {
            db = FirebaseFirestore.getInstance();
            fetchInitialFirestoreData();
        } catch (Exception e) {
            Log.e(TAG, "Firestore initialization error: " + e.getMessage());
        }

        try {
            rtdb = FirebaseDatabase.getInstance().getReference();
        } catch (Exception e) {
            Log.e(TAG, "Realtime Database initialization error: " + e.getMessage());
        }
    }

    public static synchronized FirestoreManager getInstance(Context context) {
        if (instance == null) {
            instance = new FirestoreManager(context.getApplicationContext());
        }
        return instance;
    }

    private void fetchInitialFirestoreData() {
        if (db != null) {
            // Sync Users in real-time
            db.collection("users").addSnapshotListener((value, error) -> {
                if (error != null) {
                    Log.e(TAG, "Users listen failed: ", error);
                    return;
                }
                if (value != null) {
                    for (DocumentSnapshot doc : value) {
                        User u = doc.toObject(User.class);
                        if (u != null) saveUserMemoryOnly(u);
                    }
                }
            });

            // Sync Shops in real-time
            db.collection("shops").addSnapshotListener((value, error) -> {
                if (error != null) {
                    Log.e(TAG, "Shops listen failed: ", error);
                    return;
                }
                if (value != null && !value.isEmpty()) {
                    for (DocumentSnapshot doc : value) {
                        Shop s = doc.toObject(Shop.class);
                        if (s != null) saveShopMemoryOnly(s);
                    }
                }
            });

            // Sync Products in real-time
            db.collection("products").addSnapshotListener((value, error) -> {
                if (error != null) {
                    Log.e(TAG, "Products listen failed: ", error);
                    return;
                }
                if (value != null && !value.isEmpty()) {
                    for (DocumentSnapshot doc : value) {
                        Product p = doc.toObject(Product.class);
                        if (p != null) saveProductMemoryOnly(p);
                    }
                }
            });

            // Sync Orders in real-time
            db.collection("orders").addSnapshotListener((value, error) -> {
                if (error != null) {
                    Log.e(TAG, "Orders listen failed: ", error);
                    return;
                }
                if (value != null && !value.isEmpty()) {
                    for (DocumentSnapshot doc : value) {
                        Order o = doc.toObject(Order.class);
                        if (o != null) saveOrderMemoryOnly(o);
                    }
                }
            });
        }

        if (rtdb != null) {
            rtdb.child("products").addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        Product p = child.getValue(Product.class);
                        if (p != null) {
                            saveProductMemoryOnly(p);
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "RTDB products load failed: " + error.getMessage());
                }
            });

            rtdb.child("shops").addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        Shop s = child.getValue(Shop.class);
                        if (s != null) {
                            saveShopMemoryOnly(s);
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "RTDB shops load failed: " + error.getMessage());
                }
            });
        }
    }

    private void seedSampleData() {
        // Sample Users
        User shopkeeper = new User("user_101", "Alex Smith", "shopkeeper@example.com", "555-0100", Constants.ROLE_SHOPKEEPER, "shop_101");
        User customer = new User("user_102", "Jane Doe", "customer@example.com", "555-0199", Constants.ROLE_CUSTOMER, "");
        saveUserMemoryOnly(shopkeeper);
        saveUserMemoryOnly(customer);

        // Sample Shops
        Shop shop1 = new Shop("shop_101", "user_101", "TechGuard Electronics", "100 Innovation Way, Suite 4", "555-0100", "Top tier gadgets & smart devices", true);
        Shop shop2 = new Shop("shop_102", "user_103", "Fresh Grocery Hub", "45 Green Street", "555-0200", "Organic fruits, vegetables & daily essentials", true);
        saveShopMemoryOnly(shop1);
        saveShopMemoryOnly(shop2);

        // Sample Products (Upsert/Merge all sample products 1 to 14 with correct image drawables)
        Product[] sampleProducts = new Product[] {
                new Product("prod_1", "shop_101", "Wireless Bluetooth Earbuds", "High quality wireless earbuds with active noise cancellation", 4500.0, 25, 0, "Electronics", "wireless_headphones_with_anc", true),
                new Product("prod_2", "shop_101", "Smart Fitness Watch", "Track your health, heart rate, and steps", 8999.0, 15, 0, "Electronics", "smartfitnsswatch", true),
                new Product("prod_3", "shop_102", "Organic Fresh Milk (1L)", "Pure farm fresh organic milk", 250.0, 50, 0, "Grocery", "organicfrshmilk", true),
                new Product("prod_4", "shop_102", "Whole Wheat Bread", "Freshly baked whole wheat healthy bread", 180.0, 30, 0, "Grocery", "whole_wheat_bread", true),
                new Product("prod_5", "shop_102", "Premium Basmati Rice 5kg", "Aged long-grain aromatic basmati rice", 1650.0, 40, 0, "Grocery", "basmati_rice", true),
                new Product("prod_6", "shop_101", "LED Smart TV 32-inch", "HD Ready Smart TV with built-in streaming apps", 32000.0, 8, 0, "Electronics", "led_smart_tv_32_inch", true),
                new Product("prod_7", "shop_102", "Stainless Steel Water Bottle", "Insulated double-wall leakproof water bottle 750ml", 1200.0, 45, 0, "Home & Kitchen", "stainless_steel_water_bottle", true),
                new Product("prod_8", "shop_101", "Casual Cotton T-Shirt", "100% breathable cotton comfortable casual t-shirt", 999.0, 60, 0, "Fashion", "casualcottontshirt", true),
                new Product("prod_9", "shop_101", "Wireless Gaming Mouse", "Ergonomic RGB backlit optical gaming mouse", 2200.0, 35, 0, "Electronics", "wireless_gaming_mouse", true),
                new Product("prod_10", "shop_101", "Portable Bluetooth Speaker", "Waterproof heavy bass outdoor bluetooth speaker", 3500.0, 20, 0, "Electronics", "portable_bluetooth_speaker", true),
                new Product("prod_11", "shop_102", "Extra Virgin Olive Oil 500ml", "Cold-pressed pure extra virgin olive oil for cooking", 1450.0, 25, 0, "Grocery", "extra_virgin_olive_oil", true),
                new Product("prod_12", "shop_102", "Organic Honey 500g", "100% pure natural raw flower honey", 850.0, 40, 0, "Grocery", "organic_honey", true),
                new Product("prod_13", "shop_102", "Non-Stick Fry Pan 24cm", "Scratch-resistant durable coating frying pan", 2400.0, 18, 0, "Home & Kitchen", "nonstickfrypan", true),
                new Product("prod_14", "shop_101", "Running Sports Shoes", "Lightweight breathable shock-absorbing athletic sneakers", 4999.0, 12, 0, "Fashion", "running_sports_shoes", true)
        };

        boolean updatedOrAdded = false;
        for (Product sp : sampleProducts) {
            boolean found = false;
            for (int i = 0; i < products.size(); i++) {
                Product p = products.get(i);
                if (p.getId().equals(sp.getId())) {
                    found = true;
                    if ((p.getImageUrl() == null || p.getImageUrl().isEmpty() || !p.getImageUrl().equals(sp.getImageUrl())) && (sp.getImageUrl() != null && !sp.getImageUrl().isEmpty())) {
                        p.setImageUrl(sp.getImageUrl());
                        updatedOrAdded = true;
                    }
                    break;
                }
            }
            if (!found) {
                saveProductMemoryOnly(sp);
                updatedOrAdded = true;
            }
        }
        if (updatedOrAdded) {
            saveLocalProducts();
        }
    }

    // --- Memory Helpers ---
    private void saveUserMemoryOnly(User user) {
        if (user == null) return;
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(user.getId())) {
                users.set(i, user);
                return;
            }
        }
        users.add(user);
    }

    private void saveShopMemoryOnly(Shop shop) {
        if (shop == null) return;
        for (int i = 0; i < shops.size(); i++) {
            if (shops.get(i).getId().equals(shop.getId())) {
                shops.set(i, shop);
                return;
            }
        }
        shops.add(shop);
    }

    private void saveProductMemoryOnly(Product product) {
        if (product == null) return;
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equals(product.getId())) {
                products.set(i, product);
                return;
            }
        }
        products.add(product);
    }

    private void saveOrderMemoryOnly(Order order) {
        if (order == null) return;
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getId().equals(order.getId())) {
                orders.set(i, order);
                return;
            }
        }
        orders.add(order);
    }

    private void saveLocalShops() {
        try {
            JSONArray arr = new JSONArray();
            for (Shop s : shops) {
                JSONObject obj = new JSONObject();
                obj.put("id", s.getId());
                obj.put("ownerId", s.getOwnerId());
                obj.put("name", s.getName());
                obj.put("address", s.getAddress());
                obj.put("phone", s.getPhone());
                obj.put("description", s.getDescription());
                obj.put("isOpen", s.isOpen());
                arr.put(obj);
            }
            appContext.getSharedPreferences("StockGuardLocal", Context.MODE_PRIVATE)
                    .edit().putString("shops_json", arr.toString()).apply();
        } catch (Exception e) {
            Log.e(TAG, "Error saving local shops: " + e.getMessage());
        }
    }

    private void loadLocalShops() {
        try {
            String jsonStr = appContext.getSharedPreferences("StockGuardLocal", Context.MODE_PRIVATE)
                    .getString("shops_json", null);
            if (jsonStr != null) {
                JSONArray arr = new JSONArray(jsonStr);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    Shop s = new Shop(
                            obj.optString("id"),
                            obj.optString("ownerId"),
                            obj.optString("name"),
                            obj.optString("address"),
                            obj.optString("phone"),
                            obj.optString("description"),
                            obj.optBoolean("isOpen", true)
                    );
                    saveShopMemoryOnly(s);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading local shops: " + e.getMessage());
        }
    }

    private void saveLocalProducts() {
        try {
            JSONArray arr = new JSONArray();
            for (Product p : products) {
                JSONObject obj = new JSONObject();
                obj.put("id", p.getId());
                obj.put("shopId", p.getShopId());
                obj.put("name", p.getName());
                obj.put("description", p.getDescription());
                obj.put("price", p.getPrice());
                obj.put("stockQuantity", p.getStockQuantity());
                obj.put("reservedQuantity", p.getReservedQuantity());
                obj.put("category", p.getCategory());
                obj.put("imageUrl", p.getImageUrl());
                obj.put("isPublished", p.isPublished());
                arr.put(obj);
            }
            appContext.getSharedPreferences("StockGuardLocal", Context.MODE_PRIVATE)
                    .edit().putString("products_json", arr.toString()).apply();
        } catch (Exception e) {
            Log.e(TAG, "Error saving local products: " + e.getMessage());
        }
    }

    private void loadLocalProducts() {
        try {
            String jsonStr = appContext.getSharedPreferences("StockGuardLocal", Context.MODE_PRIVATE)
                    .getString("products_json", null);
            if (jsonStr != null) {
                JSONArray arr = new JSONArray(jsonStr);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    Product p = new Product(
                            obj.optString("id"),
                            obj.optString("shopId"),
                            obj.optString("name"),
                            obj.optString("description"),
                            obj.optDouble("price"),
                            obj.optInt("stockQuantity"),
                            obj.optInt("reservedQuantity"),
                            obj.optString("category"),
                            obj.optString("imageUrl"),
                            obj.optBoolean("isPublished", true)
                    );
                    saveProductMemoryOnly(p);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading local products: " + e.getMessage());
        }
    }

    private void saveLocalOrders() {
        try {
            JSONArray arr = new JSONArray();
            for (Order o : orders) {
                JSONObject obj = new JSONObject();
                obj.put("id", o.getId());
                obj.put("customerId", o.getCustomerId());
                obj.put("customerName", o.getCustomerName());
                obj.put("shopId", o.getShopId());
                obj.put("shopName", o.getShopName());
                obj.put("totalAmount", o.getTotalAmount());
                obj.put("status", o.getStatus());
                obj.put("timestamp", o.getTimestamp());
                obj.put("deliveryAddress", o.getDeliveryAddress());

                JSONArray itemsArr = new JSONArray();
                if (o.getItems() != null) {
                    for (OrderItem item : o.getItems()) {
                        JSONObject itemObj = new JSONObject();
                        itemObj.put("productId", item.getProductId());
                        itemObj.put("productName", item.getProductName());
                        itemObj.put("quantity", item.getQuantity());
                        itemObj.put("pricePerUnit", item.getPricePerUnit());
                        itemsArr.put(itemObj);
                    }
                }
                obj.put("items", itemsArr);
                arr.put(obj);
            }
            appContext.getSharedPreferences("StockGuardLocal", Context.MODE_PRIVATE)
                    .edit().putString("orders_json", arr.toString()).apply();
        } catch (Exception e) {
            Log.e(TAG, "Error saving local orders: " + e.getMessage());
        }
    }

    private void loadLocalOrders() {
        try {
            String jsonStr = appContext.getSharedPreferences("StockGuardLocal", Context.MODE_PRIVATE)
                    .getString("orders_json", null);
            if (jsonStr != null) {
                JSONArray arr = new JSONArray(jsonStr);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    List<OrderItem> items = new ArrayList<>();
                    JSONArray itemsArr = obj.optJSONArray("items");
                    if (itemsArr != null) {
                        for (int j = 0; j < itemsArr.length(); j++) {
                            JSONObject itemObj = itemsArr.getJSONObject(j);
                            items.add(new OrderItem(
                                    itemObj.optString("productId"),
                                    itemObj.optString("productName"),
                                    itemObj.optInt("quantity"),
                                    itemObj.optDouble("pricePerUnit")
                            ));
                        }
                    }
                    Order o = new Order(
                            obj.optString("id"),
                            obj.optString("customerId"),
                            obj.optString("customerName"),
                            obj.optString("shopId"),
                            obj.optString("shopName"),
                            obj.optDouble("totalAmount"),
                            obj.optString("status", "PENDING"),
                            obj.optLong("timestamp", System.currentTimeMillis()),
                            items
                    );
                    o.setDeliveryAddress(obj.optString("deliveryAddress"));
                    saveOrderMemoryOnly(o);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading local orders: " + e.getMessage());
        }
    }

    // --- Shops ---
    public List<Shop> getShops() {
        return new ArrayList<>(shops);
    }

    public Shop getShopById(String shopId) {
        if (shopId == null) return null;
        for (Shop s : shops) {
            if (s.getId().equals(shopId)) return s;
        }
        return null;
    }

    public Shop getShopByOwnerId(String ownerId) {
        if (ownerId == null) return null;
        for (Shop s : shops) {
            if (s.getOwnerId().equals(ownerId)) return s;
        }
        return null;
    }

    public void saveShop(Shop shop) {
        if (shop == null) return;
        saveShopMemoryOnly(shop);
        saveLocalShops();
        if (db != null) {
            db.collection("shops").document(shop.getId()).set(shop)
                    .addOnFailureListener(e -> Log.e(TAG, "Error saving shop to Firestore: " + e.getMessage()));
        }
        if (rtdb != null) {
            rtdb.child("shops").child(shop.getId()).setValue(shop);
        }
    }

    public void updateShop(Shop shop) {
        saveShop(shop);
    }

    // --- Products ---
    public List<Product> getProducts() {
        return new ArrayList<>(products);
    }

    public List<Product> getProductsByShop(String shopId) {
        List<Product> result = new ArrayList<>();
        if (shopId == null) return result;
        for (Product p : products) {
            if (p.getShopId().equals(shopId)) {
                result.add(p);
            }
        }
        return result;
    }

    public Product getProductById(String productId) {
        if (productId == null) return null;
        for (Product p : products) {
            if (p.getId().equals(productId)) return p;
        }
        return null;
    }

    public void saveProduct(Product product) {
        if (product == null) return;
        saveProductMemoryOnly(product);
        saveLocalProducts();
        if (db != null) {
            db.collection("products").document(product.getId()).set(product)
                    .addOnFailureListener(e -> Log.e(TAG, "Error saving product to Firestore: " + e.getMessage()));
        }
        if (rtdb != null) {
            rtdb.child("products").child(product.getId()).setValue(product);
        }
    }

    public void deleteProduct(String productId) {
        if (productId == null) return;
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equals(productId)) {
                products.remove(i);
                break;
            }
        }
        saveLocalProducts();
        if (db != null) {
            db.collection("products").document(productId).delete()
                    .addOnFailureListener(e -> Log.e(TAG, "Error deleting product from Firestore: " + e.getMessage()));
        }
        if (rtdb != null) {
            rtdb.child("products").child(productId).removeValue();
        }
    }

    // --- Orders ---
    public List<Order> getOrders() {
        return new ArrayList<>(orders);
    }

    public List<Order> getOrdersByCustomer(String customerId) {
        List<Order> result = new ArrayList<>();
        if (customerId == null) return result;
        for (Order o : orders) {
            if (o.getCustomerId().equals(customerId)) {
                result.add(o);
            }
        }
        return result;
    }

    public List<Order> getOrdersByShop(String shopId) {
        List<Order> result = new ArrayList<>();
        if (shopId == null) return result;
        for (Order o : orders) {
            if (o.getShopId().equals(shopId)) {
                result.add(o);
            }
        }
        return result;
    }

    public Order getOrderById(String orderId) {
        if (orderId == null) return null;
        for (Order o : orders) {
            if (o.getId().equals(orderId)) return o;
        }
        return null;
    }

    public void saveOrder(Order order) {
        if (order == null) return;
        saveOrderMemoryOnly(order);
        saveLocalOrders();
        if (db != null) {
            db.collection("orders").document(order.getId()).set(order)
                    .addOnFailureListener(e -> Log.e(TAG, "Error saving order to Firestore: " + e.getMessage()));
        }
        if (rtdb != null) {
            rtdb.child("orders").child(order.getId()).setValue(order);
        }
    }

    public boolean updateOrderStatus(String orderId, String status) {
        Order o = getOrderById(orderId);
        if (o != null) {
            o.setStatus(status);
            saveLocalOrders();
            if (db != null) {
                db.collection("orders").document(orderId).update("status", status)
                        .addOnFailureListener(e -> Log.e(TAG, "Error updating order status in Firestore: " + e.getMessage()));
            }
            if (rtdb != null) {
                rtdb.child("orders").child(orderId).child("status").setValue(status);
            }
            return true;
        }
        return false;
    }

    // --- Users ---
    public List<User> getUsers() {
        return new ArrayList<>(users);
    }

    public User getUserById(String userId) {
        if (userId == null) return null;
        for (User u : users) {
            if (u.getId().equals(userId)) return u;
        }
        return null;
    }

    public User getUserByEmail(String email) {
        if (email == null) return null;
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) return u;
        }
        return null;
    }

    public void saveUser(User user) {
        if (user == null) return;
        saveUserMemoryOnly(user);
        if (db != null) {
            db.collection("users").document(user.getId()).set(user)
                    .addOnFailureListener(e -> Log.e(TAG, "Error saving user to Firestore: " + e.getMessage()));
        }
        if (rtdb != null) {
            rtdb.child("users").child(user.getId()).setValue(user);
        }
    }

    // --- Inventory Events ---
    public List<InventoryEvent> getInventoryEvents() {
        return new ArrayList<>(inventoryEvents);
    }

    public List<InventoryEvent> getInventoryEventsByShop(String shopId) {
        List<InventoryEvent> result = new ArrayList<>();
        if (shopId == null) return result;
        for (InventoryEvent evt : inventoryEvents) {
            if (evt.getShopId().equals(shopId)) {
                result.add(evt);
            }
        }
        return result;
    }

    public void addInventoryEvent(InventoryEvent event) {
        if (event == null) return;
        inventoryEvents.add(event);
        if (db != null) {
            db.collection("inventoryEvents").document(event.getId()).set(event)
                    .addOnFailureListener(e -> Log.e(TAG, "Error saving inventory event to Firestore: " + e.getMessage()));
        }
        if (rtdb != null) {
            rtdb.child("inventoryEvents").child(event.getId()).setValue(event);
        }
    }
}
