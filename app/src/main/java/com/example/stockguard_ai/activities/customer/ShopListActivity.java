package com.example.stockguard_ai.activities.customer;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.stockguard_ai.adapters.ShopAdapter;
import com.example.stockguard_ai.databinding.ActivityShopListBinding;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Shop;

import java.util.List;

public class ShopListActivity extends AppCompatActivity {

    private ActivityShopListBinding binding;
    private FirestoreManager firestoreManager;
    private ShopAdapter shopAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityShopListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firestoreManager = FirestoreManager.getInstance(this);

        setupToolbar();
        setupRecyclerView();
        loadShops();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        shopAdapter = new ShopAdapter();
        shopAdapter.setOnShopClickListener(shop -> {
            Intent intent = new Intent(this, ProductListActivity.class);
            intent.putExtra("shop_id", shop.getId());
            intent.putExtra("shop_name", shop.getName());
            startActivity(intent);
        });

        binding.rvShops.setLayoutManager(new LinearLayoutManager(this));
        binding.rvShops.setAdapter(shopAdapter);
    }

    private void loadShops() {
        List<Shop> shops = firestoreManager.getShops();
        shopAdapter.setShops(shops);
    }
}
