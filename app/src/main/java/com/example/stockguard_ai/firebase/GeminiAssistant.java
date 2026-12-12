package com.example.stockguard_ai.firebase;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.stockguard_ai.models.Product;
import com.example.stockguard_ai.models.Shop;

import java.util.List;
import java.util.Locale;

public class GeminiAssistant {

    private static GeminiAssistant instance;
    private final FirestoreManager firestoreManager;
    private final Handler mainHandler;

    public interface AiCallback {
        void onSuccess(String response);
        void onError(String errorMessage);
    }

    public GeminiAssistant(Context context) {
        this.firestoreManager = FirestoreManager.getInstance(context);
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
        }, 500); // Simulate network latency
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
            sb.append("• No products found in your catalog. Add products to get smart stock predictions and pricing recommendations.");
            return sb.toString();
        }

        int lowStockCount = 0;
        int totalStock = 0;
        double totalValuation = 0;

        for (Product p : products) {
            totalStock += p.getStockQuantity();
            totalValuation += (p.getPrice() * p.getStockQuantity());
            if (p.availableQuantity() < 5) {
                lowStockCount++;
                sb.append("⚠️ Low Stock Alert: ").append(p.getName())
                        .append(" has only ").append(p.availableQuantity())
                        .append(" units left available.\n");
            }
        }

        if (lowStockCount == 0) {
            sb.append("✅ Inventory Status: Healthy! All active products have sufficient stock levels.\n");
        } else {
            sb.append("\n💡 Recommendation: Consider restocking low stock items soon to avoid missing out on pending customer orders.\n");
        }

        sb.append("\n📊 Catalog Summary:\n");
        sb.append("• Total Products: ").append(products.size()).append("\n");
        sb.append("• Total Units in Stock: ").append(totalStock).append("\n");
        sb.append(String.format(Locale.US, "• Total Inventory Valuation: PKR %.2f\n", totalValuation));
        sb.append("• Demand Forecast: High demand expected for Electronics and Grocery categories this week.");

        return sb.toString();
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
        }, 500);
    }

    public String askCustomerShoppingAssistant(String query) {
        if (query == null || query.trim().isEmpty()) {
            return "🤖 Hello! I am your StockGuard AI Shopping Assistant. Ask me to find products, compare prices, or recommend top items!";
        }

        String qLower = query.toLowerCase().trim();
        List<Product> allProducts = firestoreManager.getProducts();
        StringBuilder matches = new StringBuilder();
        int count = 0;

        for (Product p : allProducts) {
            if (p.getName().toLowerCase().contains(qLower) ||
                p.getCategory().toLowerCase().contains(qLower) ||
                p.getDescription().toLowerCase().contains(qLower)) {

                count++;
                matches.append("• ").append(p.getName())
                        .append(" - PKR ").append(String.format("%.2f", p.getPrice()))
                        .append(" (In Stock: ").append(p.availableQuantity()).append(")\n");
            }
        }

        StringBuilder response = new StringBuilder();
        response.append("🤖 StockGuard Assistant Response:\n\n");

        if (count > 0) {
            response.append("I found ").append(count).append(" matching product(s) for \"").append(query).append("\":\n\n");
            response.append(matches.toString());
            response.append("\nTap on any item to view details and add it to your cart!");
        } else {
            response.append("I couldn't find any direct matches for \"").append(query).append("\".\n\n");
            response.append("Top Recommendations Available Now:\n");
            int limit = 0;
            for (Product p : allProducts) {
                if (limit >= 3) break;
                response.append("• ").append(p.getName()).append(" (PKR ").append(String.format("%.2f", p.getPrice())).append(")\n");
                limit++;
            }
        }

        return response.toString();
    }
}
