package com.example.stockguard_ai.activities.customer;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.stockguard_ai.adapters.OrderAdapter;
import com.example.stockguard_ai.databinding.ActivityMyOrdersBinding;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Order;
import com.example.stockguard_ai.utils.SessionManager;

import java.util.List;

public class MyOrdersActivity extends AppCompatActivity {

    private ActivityMyOrdersBinding binding;
    private FirestoreManager firestoreManager;
    private SessionManager sessionManager;
    private OrderAdapter orderAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyOrdersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firestoreManager = FirestoreManager.getInstance(this);
        sessionManager = new SessionManager(this);

        setupToolbar();
        setupRecyclerView();
        loadOrders();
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
            // Customer order tracking / detail
            Intent intent = new Intent(this, OrderTrackingActivity.class);
            intent.putExtra("order_id", order.getId());
            startActivity(intent);
        });

        orderAdapter.setOnOrderStatusActionListener(order -> {
            if ("PENDING".equalsIgnoreCase(order.getStatus())) {
                firestoreManager.updateOrderStatus(order.getId(), "CANCELLED");
                loadOrders();
            }
        });

        binding.rvOrders.setLayoutManager(new LinearLayoutManager(this));
        binding.rvOrders.setAdapter(orderAdapter);
    }

    private void loadOrders() {
        String customerId = sessionManager.getUserId();
        List<Order> orders = firestoreManager.getOrdersByCustomer(customerId);
        orderAdapter.setOrders(orders);
    }
}
