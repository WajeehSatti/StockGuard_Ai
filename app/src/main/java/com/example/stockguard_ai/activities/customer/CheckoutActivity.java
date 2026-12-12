package com.example.stockguard_ai.activities.customer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.stockguard_ai.databinding.ActivityCheckoutBinding;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Order;
import com.example.stockguard_ai.models.OrderItem;
import com.example.stockguard_ai.models.Shop;
import com.example.stockguard_ai.utils.CartManager;
import com.example.stockguard_ai.utils.Constants;
import com.example.stockguard_ai.utils.SessionManager;
import com.example.stockguard_ai.utils.Validator;

import java.util.List;
import java.util.UUID;

public class CheckoutActivity extends AppCompatActivity {

    private ActivityCheckoutBinding binding;
    private CartManager cartManager;
    private FirestoreManager firestoreManager;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCheckoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        cartManager = CartManager.getInstance();
        firestoreManager = FirestoreManager.getInstance(this);
        sessionManager = new SessionManager(this);

        setupToolbar();
        prefillUserData();
        setupListeners();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void prefillUserData() {
        binding.etName.setText(sessionManager.getUserName());
        binding.etEmail.setText(sessionManager.getUserEmail());
        binding.etPhone.setText(sessionManager.getUserPhone());
        binding.etCity.setText("Lahore");
        binding.etAddress.setText("123 Main Street");
    }

    private void setupListeners() {
        binding.btnConfirmOrder.setOnClickListener(v -> {
            String name = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
            String city = binding.etCity.getText() != null ? binding.etCity.getText().toString().trim() : "";
            String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
            String address = binding.etAddress.getText() != null ? binding.etAddress.getText().toString().trim() : "";
            String phone = binding.etPhone.getText() != null ? binding.etPhone.getText().toString().trim() : "";

            if (!Validator.isNotEmpty(name)) {
                binding.etName.setError("Name is required");
                return;
            }
            if (!Validator.isNotEmpty(city)) {
                binding.etCity.setError("City is required");
                return;
            }
            if (!Validator.isNotEmpty(address)) {
                binding.etAddress.setError("Address is required");
                return;
            }
            if (!Validator.isValidPhone(phone)) {
                binding.etPhone.setError("Valid phone number is required");
                return;
            }

            List<OrderItem> items = cartManager.getCartItems();
            if (items.isEmpty()) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            String shopId = cartManager.getShopId();
            Shop shop = firestoreManager.getShopById(shopId);
            String shopName = shop != null ? shop.getName() : "Local Shop";

            String fullDeliveryAddress = address + ", City: " + city + " | Phone: " + phone + " | Email: " + email;

            String orderId = "ord_" + UUID.randomUUID().toString().substring(0, 6);
            Order newOrder = new Order(
                    orderId,
                    sessionManager.getUserId(),
                    name,
                    shopId,
                    shopName,
                    cartManager.getTotalAmount(),
                    Constants.STATUS_PENDING,
                    System.currentTimeMillis(),
                    items
            );
            newOrder.setDeliveryAddress(fullDeliveryAddress);

            firestoreManager.saveOrder(newOrder);
            cartManager.clearCart();
            Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_LONG).show();

            Intent intent = new Intent(this, MyOrdersActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}
