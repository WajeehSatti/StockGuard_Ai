package com.example.stockguard_ai.activities.customer;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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
}
