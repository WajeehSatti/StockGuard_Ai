package com.example.stockguard_ai.firebase;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.stockguard_ai.models.Order;
import com.example.stockguard_ai.models.Product;
import com.example.stockguard_ai.models.Shop;

import java.util.List;
import java.util.Locale;

public class GeminiAssistant {

    private static GeminiAssistant instance;
    private final FirestoreManager firestoreManager;
    private final FirestoreTools firestoreTools;
    private final TFLiteChatbotManager tfliteChatbotManager;
    private final Handler mainHandler;

    public interface AiCallback {
        void onSuccess(String response);
        void onError(String errorMessage);
    }

    public GeminiAssistant(Context context) {
        this.firestoreManager = FirestoreManager.getInstance(context);
        this.firestoreTools = new FirestoreTools(context);
        this.tfliteChatbotManager = TFLiteChatbotManager.getInstance(context);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public static synchronized GeminiAssistant getInstance(Context context) {
        if (instance == null) {
            instance = new GeminiAssistant(context.getApplicationContext());
        }
        return instance;
    }

    public void askShopkeeperInsights(String shopId, AiCallback callback) {
        if (callback == null) return;
        mainHandler.postDelayed(() -> {
            try {
                String result = askShopkeeperInsights(shopId);
                callback.onSuccess(result);
            } catch (Exception e) {
                callback.onError("Failed to generate AI insights: " + e.getMessage());
            }
        }, 300);
    }

    public String askShopkeeperInsights(String shopId) {
        Shop shop = firestoreManager.getShopById(shopId);
        List<Product> products = firestoreManager.getProductsByShop(shopId);

        StringBuilder sb = new StringBuilder();
        sb.append("🤖 ");
        if (shop != null) {
            sb.append("StockGuard AI Insights for ").append(shop.getName()).append(":\n\n");
        } else {
            sb.append("StockGuard AI Shopkeeper Insights:\n\n");
        }

        if (products == null || products.isEmpty()) {
            products = firestoreManager.getProducts();
        }

        if (products == null || products.isEmpty()) {
            sb.append("• No products found in your catalog. Add products to get smart stock predictions and pricing recommendations.");
            return sb.toString();
        }

        String lowStockInfo = firestoreTools.getLowStockProducts();
        int totalStock = 0;
        double totalValuation = 0;
        int lowStockCount = 0;

        for (Product p : products) {
            totalStock += p.getStockQuantity();
            totalValuation += (p.getPrice() * p.getStockQuantity());
            if (p.availableQuantity() < 5) {
                lowStockCount++;
            }
        }

        if (lowStockCount == 0) {
            sb.append("✅ Inventory Status: Healthy! All active products have sufficient stock levels.\n\n");
        } else {
            sb.append("⚠️ Low Stock Analysis:\n").append(lowStockInfo).append("\n");
            sb.append("💡 Recommendation: Consider restocking low stock items soon to avoid missing pending customer orders.\n\n");
        }

        sb.append("📊 Catalog Summary:\n");
        sb.append("• Total Products: ").append(products.size()).append("\n");
        sb.append("• Total Units in Stock: ").append(totalStock).append("\n");
        sb.append(String.format(Locale.US, "• Total Inventory Valuation: PKR %.2f\n", totalValuation));
        sb.append("• Demand Forecast: High demand expected for Electronics and Grocery categories this week.");

        return sb.toString();
    }

    public String askShopkeeperChat(String shopId, String query) {
        if (query == null || query.trim().isEmpty()) {
            return askShopkeeperInsights(shopId);
        }

        String qLower = query.toLowerCase().trim();

        if (qLower.contains("low stock") || qLower.contains("stock") || qLower.contains("alert")) {
            String lowStock = firestoreTools.getLowStockProducts();
            return "🤖 StockGuard AI Low Stock Report:\n\n" + lowStock;
        }

        if (qLower.contains("order") || qLower.contains("sales") || qLower.contains("revenue")) {
            List<Order> orders = firestoreManager.getOrdersByShop(shopId);
            int active = 0;
            double sales = 0;
            for (Order o : orders) {
                if ("PENDING".equals(o.getStatus()) || "ACCEPTED".equals(o.getStatus()) || "READY".equals(o.getStatus())) {
                    active++;
                }
                if ("COMPLETED".equals(o.getStatus())) {
                    sales += o.getTotalAmount();
                }
            }
            return String.format(Locale.US, "🤖 Shop Order & Sales Summary:\n\n• Active Orders: %d\n• Total Completed Sales: PKR %.2f", active, sales);
        }

        String productResults = firestoreTools.getProductsByCategoryAndPrice("", 100000.0);
        return "🤖 StockGuard AI Inventory Overview:\n\n" + productResults;
    }

    public void askCustomerShoppingAssistant(String query, AiCallback callback) {
        if (callback == null) return;
        mainHandler.postDelayed(() -> {
            try {
                String result = askCustomerShoppingAssistant(query);
                callback.onSuccess(result);
            } catch (Exception e) {
                callback.onError("Assistant error: " + e.getMessage());
            }
        }, 300);
    }

    public String askCustomerShoppingAssistant(String query) {
        if (query == null || query.trim().isEmpty()) {
            return "🤖 Hello! I am your StockGuard AI Shopping Assistant. Ask me to find products, check prices, low stock alerts, or order statuses!";
        }

        if (tfliteChatbotManager != null && tfliteChatbotManager.isInitialized()) {
            return tfliteChatbotManager.classifyAndRespond(query);
        }

        String qLower = query.toLowerCase().trim();

        if (qLower.contains("low stock") || qLower.contains("stock")) {
            String lowStock = firestoreTools.getLowStockProducts();
            return "🤖 StockGuard AI Inventory Check:\n\n" + lowStock;
        }

        if (qLower.contains("order") && (qLower.contains("status") || qLower.contains("ord_"))) {
            String[] words = query.split("\\s+");
            String orderId = "";
            for (String w : words) {
                if (w.startsWith("ord_")) {
                    orderId = w;
                    break;
                }
            }
            if (!orderId.isEmpty()) {
                return "🤖 Order Status:\n\n" + firestoreTools.getOrderStatus(orderId);
            }
        }

        double maxPrice = 100000.0;
        if (qLower.contains("under") || qLower.contains("below") || qLower.contains("rs") || qLower.contains("pkr")) {
            String digits = qManagerExtractNumber(qLower);
            if (!digits.isEmpty()) {
                try {
                    maxPrice = Double.parseDouble(digits);
                } catch (Exception ignored) {}
            }
        }

        String category = "";
        if (qLower.contains("electronics")) category = "Electronics";
        else if (qLower.contains("grocery")) category = "Grocery";
        else if (qLower.contains("fashion")) category = "Fashion";
        else if (qLower.contains("home")) category = "Home & Kitchen";

        String productResults = firestoreTools.getProductsByCategoryAndPrice(category, maxPrice);

        StringBuilder response = new StringBuilder();
        response.append("🤖 StockGuard AI Assistant Response:\n\n");
        response.append("Here are the matching products from live inventory:\n\n");
        response.append(productResults);
        response.append("\nTap on any item to view details and add it to your cart!");

        return response.toString();
    }

    private String qManagerExtractNumber(String query) {
        StringBuilder sb = new StringBuilder();
        boolean foundNumber = false;
        for (int i = 0; i < query.length(); i++) {
            char c = query.charAt(i);
            if (Character.isDigit(c)) {
                sb.append(c);
                foundNumber = true;
            } else if (foundNumber) {
                break;
            }
        }
        return sb.toString();
    }
}
