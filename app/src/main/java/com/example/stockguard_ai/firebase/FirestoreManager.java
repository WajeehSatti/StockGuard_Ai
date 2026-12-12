package com.example.stockguard_ai.firebase;

import android.content.Context;

import com.example.stockguard_ai.models.InventoryEvent;
import com.example.stockguard_ai.models.Order;
import com.example.stockguard_ai.models.OrderItem;
import com.example.stockguard_ai.models.Product;
import com.example.stockguard_ai.models.Shop;
import com.example.stockguard_ai.models.User;
import com.example.stockguard_ai.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class FirestoreManager {

    private static FirestoreManager instance;
    private final List<Shop> shops;
    private final List<Product> products;
    private final List<Order> orders;
    private final List<User> users;
    private final List<InventoryEvent> inventoryEvents;

    public FirestoreManager(Context context) {
        shops = new ArrayList<>();
        products = new ArrayList<>();
        orders = new ArrayList<>();
        users = new ArrayList<>();
        inventoryEvents = new ArrayList<>();

        seedSampleData();
    }

    public static synchronized FirestoreManager getInstance(Context context) {
        if (instance == null) {
            instance = new FirestoreManager(context.getApplicationContext());
        }
        return instance;
    }

    private void seedSampleData() {
        // Users
        User shopkeeper = new User("user_101", "Alex Smith", "shopkeeper@example.com", "555-0100", Constants.ROLE_SHOPKEEPER, "shop_101");
        User customer = new User("user_102", "Jane Doe", "customer@example.com", "555-0199", Constants.ROLE_CUSTOMER, "");
        users.add(shopkeeper);
        users.add(customer);

        // Shops
        Shop shop1 = new Shop("shop_101", "user_101", "TechGuard Electronics", "100 Innovation Way, Suite 4", "555-0100", "Top tier gadgets & smart devices", true);
        Shop shop2 = new Shop("shop_102", "user_103", "Fresh Grocery Hub", "45 Green Street", "555-0200", "Organic fruits, vegetables & daily essentials", true);
        shops.add(shop1);
        shops.add(shop2);

        // Products
        Product p1 = new Product("prod_1", "shop_101", "Wireless Noise-Canceling Headphones", "High fidelity audio with 30hr battery life", 149.99, 25, 3, "Electronics", "https://via.placeholder.com/150", true);
        Product p2 = new Product("prod_2", "shop_101", "Smart Watch Ultra", "Fitness tracking, heart rate monitor, GPS", 199.50, 15, 2, "Electronics", "https://via.placeholder.com/150", true);
        Product p3 = new Product("prod_3", "shop_101", "Ergonomic Mechanical Keyboard", "RGB backlit, tactile switches", 89.99, 8, 1, "Electronics", "https://via.placeholder.com/150", true);
        Product p4 = new Product("prod_4", "shop_101", "Portable Bluetooth Speaker", "Waterproof IPX7 rating with punchy bass", 49.99, 4, 0, "Electronics", "https://via.placeholder.com/150", true);

        Product p5 = new Product("prod_5", "shop_102", "Organic Apples (1kg)", "Crisp and juicy local farm apples", 4.99, 50, 5, "Groceries", "https://via.placeholder.com/150", true);
        Product p6 = new Product("prod_6", "shop_102", "Almond Milk (1L)", "Unsweetened plant-based milk", 3.49, 30, 2, "Groceries", "https://via.placeholder.com/150", true);

        products.add(p1);
        products.add(p2);
        products.add(p3);
        products.add(p4);
        products.add(p5);
        products.add(p6);

        // Sample Order
        List<OrderItem> orderItems = new ArrayList<>();
        orderItems.add(new OrderItem("prod_1", "Wireless Noise-Canceling Headphones", 1, 149.99));
        orderItems.add(new OrderItem("prod_3", "Ergonomic Mechanical Keyboard", 1, 89.99));

        Order sampleOrder = new Order(
                "order_1001",
                "user_102",
                "Jane Doe",
                "shop_101",
                "TechGuard Electronics",
                239.98,
                Constants.STATUS_PENDING,
                System.currentTimeMillis() - 3600000,
                orderItems
        );
        orders.add(sampleOrder);

        // Sample Inventory Event
        InventoryEvent event1 = new InventoryEvent("evt_1", "prod_1", "shop_101", "RESERVATION", 3, System.currentTimeMillis() - 7200000, "Online order reservation");
        inventoryEvents.add(event1);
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
        for (int i = 0; i < shops.size(); i++) {
            if (shops.get(i).getId().equals(shop.getId())) {
                shops.set(i, shop);
                return;
            }
        }
        shops.add(shop);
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
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equals(product.getId())) {
                products.set(i, product);
                return;
            }
        }
        products.add(product);
    }

    public void deleteProduct(String productId) {
        if (productId == null) return;
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equals(productId)) {
                products.remove(i);
                break;
            }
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
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getId().equals(order.getId())) {
                orders.set(i, order);
                return;
            }
        }
        orders.add(order);
    }

    public boolean updateOrderStatus(String orderId, String status) {
        Order o = getOrderById(orderId);
        if (o != null) {
            o.setStatus(status);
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
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(user.getId())) {
                users.set(i, user);
                return;
            }
        }
        users.add(user);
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
    }
}
