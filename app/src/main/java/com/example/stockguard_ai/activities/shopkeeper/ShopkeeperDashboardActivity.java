package com.example.stockguard_ai.activities.shopkeeper;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.stockguard_ai.adapters.OrderAdapter;
import com.example.stockguard_ai.databinding.ActivityShopkeeperDashboardBinding;
import com.example.stockguard_ai.firebase.AuthManager;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Order;
import com.example.stockguard_ai.models.Product;
import com.example.stockguard_ai.models.Shop;
import com.example.stockguard_ai.utils.SessionManager;
import com.example.stockguard_ai.activities.RoleSelectActivity;

import java.util.List;
import java.util.Locale;

public class ShopkeeperDashboardActivity extends AppCompatActivity {

    private ActivityShopkeeperDashboardBinding binding;
    private SessionManager sessionManager;
    private FirestoreManager firestoreManager;
    private AuthManager authManager;
    private OrderAdapter orderAdapter;
    private Shop currentShop;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityShopkeeperDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        firestoreManager = FirestoreManager.getInstance(this);
        authManager = new AuthManager(this);

        setupUI();
        loadDashboardData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void setupUI() {
        String ownerName = sessionManager.getUserName();
        if (ownerName == null || ownerName.isEmpty()) {
            ownerName = "Shopkeeper";
        }
        binding.tvOwnerName.setText(ownerName);
        
        binding.btnLogout.setOnClickListener(v -> {
            authManager.logout();
            Intent intent = new Intent(this, RoleSelectActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        binding.actionProducts.setOnClickListener(v -> {
            startActivity(new Intent(this, ManageProductsActivity.class));
        });

        binding.actionOrders.setOnClickListener(v -> {
            startActivity(new Intent(this, IncomingOrdersActivity.class));
        });

        binding.cardShopProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ShopProfileActivity.class));
        });

        binding.actionAi.setOnClickListener(v -> {
            startActivity(new Intent(this, AiInsightsActivity.class));
        });

        orderAdapter = new OrderAdapter();
        orderAdapter.setOnOrderClickListener(order -> {
            Intent intent = new Intent(this, OrderDetailActivity.class);
            intent.putExtra("order_id", order.getId());
            startActivity(intent);
        });
        orderAdapter.setOnOrderStatusActionListener(order -> {
            String nextStatus = getNextStatus(order.getStatus());
            if (nextStatus != null) {
                firestoreManager.updateOrderStatus(order.getId(), nextStatus);
                loadDashboardData();
            }
        });

        binding.rvRecentOrders.setLayoutManager(new LinearLayoutManager(this));
        binding.rvRecentOrders.setAdapter(orderAdapter);
    }

    private String getNextStatus(String currentStatus) {
        if (currentStatus == null) return "ACCEPTED";
        switch (currentStatus.toUpperCase()) {
            case "PENDING": return "ACCEPTED";
            case "ACCEPTED": return "READY";
            case "READY": return "COMPLETED";
            default: return null;
        }
    }

    private void loadDashboardData() {
        String shopId = sessionManager.getShopId();
        currentShop = firestoreManager.getShopById(shopId);
        if (currentShop == null) {
            currentShop = firestoreManager.getShopByOwnerId(sessionManager.getUserId());
        }

        if (currentShop != null) {
            sessionManager.setShopId(currentShop.getId());
            binding.tvShopName.setText(currentShop.getName());
            binding.switchShopStatus.setChecked(currentShop.isOpen());
            binding.switchShopStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
                currentShop.setOpen(isChecked);
                firestoreManager.updateShop(currentShop);
                Toast.makeText(this, isChecked ? "Shop is now Open" : "Shop is now Closed", Toast.LENGTH_SHORT).show();
            });
        } else {
            binding.tvShopName.setText("My Shop");
        }

        String targetShopId = currentShop != null ? currentShop.getId() : shopId;
        List<Product> products = firestoreManager.getProductsByShop(targetShopId);
        binding.tvStatProducts.setText(String.valueOf(products.size()));

        List<Order> orders = firestoreManager.getOrdersByShop(targetShopId);
        int activeOrders = 0;
        double totalSales = 0;
        for (Order o : orders) {
            if ("PENDING".equals(o.getStatus()) || "ACCEPTED".equals(o.getStatus()) || "READY".equals(o.getStatus())) {
                activeOrders++;
            }
            if ("COMPLETED".equals(o.getStatus())) {
                totalSales += o.getTotalAmount();
            }
        }

        binding.tvStatOrders.setText(String.valueOf(activeOrders));
        binding.tvStatSales.setText(String.format(Locale.US, "PKR %.2f", totalSales));

        orderAdapter.setOrders(orders);
    }
}
