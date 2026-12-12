package com.example.stockguard_ai.activities.customer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.stockguard_ai.adapters.CartAdapter;
import com.example.stockguard_ai.databinding.ActivityCartBinding;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Order;
import com.example.stockguard_ai.models.OrderItem;
import com.example.stockguard_ai.models.Shop;
import com.example.stockguard_ai.utils.CartManager;
import com.example.stockguard_ai.utils.Constants;
import com.example.stockguard_ai.utils.SessionManager;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class CartActivity extends AppCompatActivity {

    private ActivityCartBinding binding;
    private CartManager cartManager;
    private FirestoreManager firestoreManager;
    private SessionManager sessionManager;
    private CartAdapter cartAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        cartManager = CartManager.getInstance();
        firestoreManager = FirestoreManager.getInstance(this);
        sessionManager = new SessionManager(this);

        setupToolbar();
        setupRecyclerView();
        setupListeners();
        updateCartSummary();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        cartAdapter = new CartAdapter();
        cartAdapter.setOnCartChangeListener(new CartAdapter.OnCartChangeListener() {
            @Override
            public void onQuantityIncrease(OrderItem item, int position) {
                cartManager.updateQuantity(item.getProductId(), item.getQuantity() + 1);
                refreshCart();
            }

            @Override
            public void onQuantityDecrease(OrderItem item, int position) {
                cartManager.updateQuantity(item.getProductId(), item.getQuantity() - 1);
                refreshCart();
            }

            @Override
            public void onItemRemove(OrderItem item, int position) {
                cartManager.removeItem(item.getProductId());
                refreshCart();
            }
        });

        binding.rvCartItems.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCartItems.setAdapter(cartAdapter);
    }

    private void setupListeners() {
        binding.btnPlaceOrder.setOnClickListener(v -> {
            List<OrderItem> items = cartManager.getCartItems();
            if (items.isEmpty()) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            String shopId = cartManager.getShopId();
            Shop shop = firestoreManager.getShopById(shopId);
            String shopName = shop != null ? shop.getName() : "Local Shop";

            String orderId = "ord_" + UUID.randomUUID().toString().substring(0, 6);
            Order newOrder = new Order(
                    orderId,
                    sessionManager.getUserId(),
                    sessionManager.getUserName(),
                    shopId,
                    shopName,
                    cartManager.getTotalAmount(),
                    Constants.STATUS_PENDING,
                    System.currentTimeMillis(),
                    items
            );

            firestoreManager.saveOrder(newOrder);
            cartManager.clearCart();
            Toast.makeText(this, "Pickup order placed successfully!", Toast.LENGTH_LONG).show();

            Intent intent = new Intent(this, MyOrdersActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void refreshCart() {
        cartAdapter.setCartItems(cartManager.getCartItems());
        updateCartSummary();
    }

    private void updateCartSummary() {
        double total = cartManager.getTotalAmount();
        binding.tvCartTotal.setText(String.format(Locale.US, "PKR %.2f", total));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCart();
    }
}
