package com.example.stockguard_ai.activities.customer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.stockguard_ai.adapters.CartAdapter;
import com.example.stockguard_ai.databinding.ActivityCartBinding;
import com.example.stockguard_ai.models.OrderItem;
import com.example.stockguard_ai.utils.CartManager;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class CartActivity extends AppCompatActivity {

    private ActivityCartBinding binding;
    private CartManager cartManager;
    private CartAdapter cartAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        cartManager = CartManager.getInstance();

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

            Intent intent = new Intent(this, CheckoutActivity.class);
            startActivity(intent);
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
