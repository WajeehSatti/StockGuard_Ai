package com.example.stockguard_ai.firebase;

import android.content.Context;
import android.util.Log;

import com.example.stockguard_ai.models.InventoryEvent;
import com.example.stockguard_ai.models.Order;
import com.example.stockguard_ai.models.OrderItem;
import com.example.stockguard_ai.models.Product;
import com.example.stockguard_ai.models.Shop;
import com.example.stockguard_ai.models.User;
import com.example.stockguard_ai.utils.Constants;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class FirestoreManager {

    private static final String TAG = "FirestoreManager";
    private static FirestoreManager instance;
    private final List<Shop> shops;
    private final List<Product> products;
    private final List<Order> orders;
    private final List<User> users;
    private final List<InventoryEvent> inventoryEvents;
    private FirebaseFirestore db;
    private DatabaseReference rtdb;

    public FirestoreManager(Context context) {
        shops = new ArrayList<>();
        products = new ArrayList<>();
        orders = new ArrayList<>();
        users = new ArrayList<>();
        inventoryEvents = new ArrayList<>();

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

        seedSampleData();
    }

    public static synchronized FirestoreManager getInstance(Context context) {
        if (instance == null) {
            instance = new FirestoreManager(context.getApplicationContext());
        }
        return instance;
    }

    private void fetchInitialFirestoreData() {
        if (db == null) return;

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
            if (value != null) {
                shops.clear();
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
            if (value != null) {
                products.clear();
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
            if (value != null) {
                orders.clear();
                for (DocumentSnapshot doc : value) {
                    Order o = doc.toObject(Order.class);
                    if (o != null) saveOrderMemoryOnly(o);
                }
            }
        });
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

        // Note: Products list starts empty so that only products manually added by shopkeepers appear.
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
