package com.example.stockguard_ai.activities.shopkeeper;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.stockguard_ai.R;
import com.example.stockguard_ai.adapters.OrderAdapter;
import com.example.stockguard_ai.databinding.ActivityIncomingOrdersBinding;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Order;
import com.example.stockguard_ai.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class IncomingOrdersActivity extends AppCompatActivity {

    private ActivityIncomingOrdersBinding binding;
    private FirestoreManager firestoreManager;
    private SessionManager sessionManager;
    private OrderAdapter orderAdapter;
    private List<Order> allOrders;
    private String currentFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIncomingOrdersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firestoreManager = FirestoreManager.getInstance(this);
        sessionManager = new SessionManager(this);

        setupToolbar();
        setupRecyclerView();
        setupChipFilters();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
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
                loadOrders();
            }
        });

        binding.rvOrders.setLayoutManager(new LinearLayoutManager(this));
        binding.rvOrders.setAdapter(orderAdapter);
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

    private void setupChipFilters() {
        binding.chipGroupStatus.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipAll) currentFilter = "ALL";
            else if (checkedId == R.id.chipPending) currentFilter = "PENDING";
            else if (checkedId == R.id.chipAccepted) currentFilter = "ACCEPTED";
            else if (checkedId == R.id.chipReady) currentFilter = "READY";
            else if (checkedId == R.id.chipCompleted) currentFilter = "COMPLETED";
            else if (checkedId == R.id.chipCancelled) currentFilter = "CANCELLED";
            filterOrders();
        });
    }

    private void loadOrders() {
        String shopId = sessionManager.getShopId();
        allOrders = firestoreManager.getOrdersByShop(shopId);
        if (allOrders == null || allOrders.isEmpty()) {
            allOrders = firestoreManager.getOrders();
        }
        filterOrders();
    }

    private void filterOrders() {
        if (allOrders == null) return;
        if ("ALL".equals(currentFilter)) {
            orderAdapter.setOrders(allOrders);
            return;
        }

        List<Order> filtered = new ArrayList<>();
        for (Order o : allOrders) {
            if (currentFilter.equalsIgnoreCase(o.getStatus())) {
                filtered.add(o);
            }
        }
        orderAdapter.setOrders(filtered);
    }
}
