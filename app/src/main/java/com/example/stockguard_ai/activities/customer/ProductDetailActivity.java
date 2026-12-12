package com.example.stockguard_ai.activities.customer;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.stockguard_ai.R;
import com.example.stockguard_ai.databinding.ActivityProductDetailBinding;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Product;
import com.example.stockguard_ai.utils.CartManager;

import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    private ActivityProductDetailBinding binding;
    private FirestoreManager firestoreManager;
    private String productId;
    private Product product;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firestoreManager = FirestoreManager.getInstance(this);
        productId = getIntent().getStringExtra("product_id");

        setupToolbar();
        loadProductDetails();
        setupListeners();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadProductDetails() {
        if (productId == null) return;
        product = firestoreManager.getProductById(productId);
        if (product != null) {
            binding.tvProductName.setText(product.getName());
            binding.tvPrice.setText(String.format(Locale.US, "PKR %.2f", product.getPrice()));
            binding.tvDescription.setText(product.getDescription());

            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                if (product.getImageUrl().startsWith("content://") || product.getImageUrl().startsWith("file://")) {
                    try {
                        binding.ivHero.setImageURI(Uri.parse(product.getImageUrl()));
                    } catch (Exception e) {
                        binding.ivHero.setImageResource(R.drawable.ic_inventory);
                    }
                } else {
                    binding.ivHero.setImageResource(getDrawableResId(product.getImageUrl()));
                }
            } else {
                binding.ivHero.setImageResource(R.drawable.ic_inventory);
            }

            if (product.getCategory() != null && !product.getCategory().isEmpty()) {
                binding.chipCategory.setText(product.getCategory());
                binding.chipCategory.setVisibility(View.VISIBLE);
            } else {
                binding.chipCategory.setVisibility(View.GONE);
            }

            int available = product.availableQuantity();
            if (available > 0) {
                binding.tvStockStatus.setText(String.format(Locale.US, "In Stock (%d available)", available));
                binding.btnAddToCart.setEnabled(true);
            } else {
                binding.tvStockStatus.setText("Out of Stock");
                binding.btnAddToCart.setEnabled(false);
            }
        }
    }

    private void setupListeners() {
        binding.btnAddToCart.setOnClickListener(v -> {
            if (product != null) {
                CartManager.getInstance().addItem(product, 1);
                Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private int getDrawableResId(String imageName) {
        if (imageName == null) return R.drawable.ic_inventory;
        switch (imageName) {
            case "wireless_headphones_with_anc": return R.drawable.wireless_headphones_with_anc;
            case "smartfitnsswatch": return R.drawable.smartfitnsswatch;
            case "organicfrshmilk": return R.drawable.organicfrshmilk;
            case "whole_wheat_bread": return R.drawable.whole_wheat_bread;
            case "basmati_rice": return R.drawable.basmati_rice;
            case "led_smart_tv_32_inch": return R.drawable.led_smart_tv_32_inch;
            case "stainless_steel_water_bottle": return R.drawable.stainless_steel_water_bottle;
            case "casualcottontshirt": return R.drawable.casualcottontshirt;
            case "wireless_gaming_mouse": return R.drawable.wireless_gaming_mouse;
            case "portable_bluetooth_speaker": return R.drawable.portable_bluetooth_speaker;
            case "extra_virgin_olive_oil": return R.drawable.extra_virgin_olive_oil;
            case "organic_honey": return R.drawable.organic_honey;
            case "nonstickfrypan": return R.drawable.nonstickfrypan;
            case "running_sports_shoes": return R.drawable.running_sports_shoes;
            default: return R.drawable.ic_inventory;
        }
    }
}
