package com.example.stockguard_ai.activities.shopkeeper;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.stockguard_ai.databinding.ActivityShopProfileBinding;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Shop;
import com.example.stockguard_ai.models.User;
import com.example.stockguard_ai.utils.SessionManager;
import com.example.stockguard_ai.utils.Validator;

import java.util.UUID;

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
        String ownerName = sessionManager.getUserName();
        binding.etOwnerName.setText(ownerName != null ? ownerName : "");

        String shopId = sessionManager.getShopId();
        shop = firestoreManager.getShopById(shopId);
        if (shop == null) {
            shop = firestoreManager.getShopByOwnerId(sessionManager.getUserId());
        }
        if (shop == null) {
            String newShopId = "shop_" + UUID.randomUUID().toString().substring(0, 8);
            String shopName = (ownerName != null && !ownerName.isEmpty()) ? ownerName + "'s Store" : "My Store";
            shop = new Shop(
                    newShopId,
                    sessionManager.getUserId(),
                    shopName,
                    "Islamabad",
                    sessionManager.getUserPhone(),
                    "Best quality store",
                    true
            );
            firestoreManager.saveShop(shop);
            sessionManager.setShopId(newShopId);
        }

        if (shop != null) {
            sessionManager.setShopId(shop.getId());
            binding.etShopName.setText(shop.getName() != null ? shop.getName() : "");
            binding.etPhone.setText(shop.getPhone() != null ? shop.getPhone() : "");
            binding.etAddress.setText(shop.getAddress() != null ? shop.getAddress() : "");
            binding.etDescription.setText(shop.getDescription() != null ? shop.getDescription() : "");
            binding.switchOpen.setChecked(shop.isOpen());
        }
    }

    private void setupListeners() {
        binding.btnSaveProfile.setOnClickListener(v -> {
            String ownerName = binding.etOwnerName.getText() != null ? binding.etOwnerName.getText().toString().trim() : "";
            String name = binding.etShopName.getText() != null ? binding.etShopName.getText().toString().trim() : "";
            String phone = binding.etPhone.getText() != null ? binding.etPhone.getText().toString().trim() : "";
            String address = binding.etAddress.getText() != null ? binding.etAddress.getText().toString().trim() : "";
            String description = binding.etDescription.getText() != null ? binding.etDescription.getText().toString().trim() : "";
            boolean isOpen = binding.switchOpen.isChecked();

            if (!Validator.isNotEmpty(ownerName)) {
                binding.etOwnerName.setError("Owner name is required");
                return;
            }
            if (!Validator.isNotEmpty(name)) {
                binding.etShopName.setError("Shop name is required");
                return;
            }

            sessionManager.setUserName(ownerName);
            User currentUser = firestoreManager.getUserById(sessionManager.getUserId());
            if (currentUser != null) {
                currentUser.setName(ownerName);
                currentUser.setPhone(phone);
                firestoreManager.saveUser(currentUser);
            }

            if (shop == null) {
                String shopId = "shop_" + UUID.randomUUID().toString().substring(0, 8);
                shop = new Shop(
                        shopId,
                        sessionManager.getUserId(),
                        name,
                        address,
                        phone,
                        description,
                        isOpen
                );
                sessionManager.setShopId(shopId);
            } else {
                shop.setName(name);
                shop.setPhone(phone);
                shop.setAddress(address);
                shop.setDescription(description);
                shop.setOpen(isOpen);
            }

            firestoreManager.saveShop(shop);
            Toast.makeText(this, "Profile and Shop updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
