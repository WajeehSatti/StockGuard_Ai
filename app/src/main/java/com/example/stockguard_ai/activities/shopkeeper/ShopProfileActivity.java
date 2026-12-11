package com.example.stockguard_ai.activities.shopkeeper;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.stockguard_ai.databinding.ActivityShopProfileBinding;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Shop;
import com.example.stockguard_ai.utils.SessionManager;
import com.example.stockguard_ai.utils.Validator;

public class ShopProfileActivity extends AppCompatActivity {

    private ActivityShopProfileBinding binding;
    private FirestoreManager firestoreManager;
    private SessionManager sessionManager;
    private Shop shop;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityShopProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firestoreManager = FirestoreManager.getInstance(this);
        sessionManager = new SessionManager(this);

        setupToolbar();
        loadShopData();
        setupListeners();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadShopData() {
        String shopId = sessionManager.getShopId();
        shop = firestoreManager.getShopById(shopId);
        if (shop != null) {
            binding.etShopName.setText(shop.getName());
            binding.etPhone.setText(shop.getPhone());
            binding.etAddress.setText(shop.getAddress());
            binding.etDescription.setText(shop.getDescription());
            binding.switchOpen.setChecked(shop.isOpen());
        }
    }

    private void setupListeners() {
        binding.btnSaveProfile.setOnClickListener(v -> {
            String name = binding.etShopName.getText() != null ? binding.etShopName.getText().toString().trim() : "";
            String phone = binding.etPhone.getText() != null ? binding.etPhone.getText().toString().trim() : "";
            String address = binding.etAddress.getText() != null ? binding.etAddress.getText().toString().trim() : "";
            String description = binding.etDescription.getText() != null ? binding.etDescription.getText().toString().trim() : "";
            boolean isOpen = binding.switchOpen.isChecked();

            if (!Validator.isNotEmpty(name)) {
                binding.etShopName.setError("Shop name is required");
                return;
            }

            if (shop != null) {
                shop.setName(name);
                shop.setPhone(phone);
                shop.setAddress(address);
                shop.setDescription(description);
                shop.setOpen(isOpen);

                firestoreManager.updateShop(shop);
                Toast.makeText(this, "Shop profile updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
