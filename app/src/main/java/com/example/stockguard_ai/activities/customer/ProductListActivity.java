package com.example.stockguard_ai.activities.customer;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.stockguard_ai.adapters.ProductAdapter;
import com.example.stockguard_ai.databinding.ActivityProductListBinding;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Product;
import com.example.stockguard_ai.utils.CartManager;

import java.util.ArrayList;
import java.util.List;

public class ProductListActivity extends AppCompatActivity {

    private ActivityProductListBinding binding;
    private FirestoreManager firestoreManager;
    private ProductAdapter productAdapter;
    private String shopId;
    private String shopName;
    private List<Product> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firestoreManager = FirestoreManager.getInstance(this);
        shopId = getIntent().getStringExtra("shop_id");
        shopName = getIntent().getStringExtra("shop_name");

        setupToolbar();
        setupRecyclerView();
        setupListeners();
        loadProducts();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void setupToolbar() {
        if (shopName != null && !shopName.isEmpty()) {
            binding.toolbar.setTitle(shopName);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        productAdapter = new ProductAdapter();
        productAdapter.setOnProductClickListener(product -> {
            Intent intent = new Intent(this, ProductDetailActivity.class);
            intent.putExtra("product_id", product.getId());
            startActivity(intent);
        });

        productAdapter.setOnAddToCartListener(product -> {
            CartManager.getInstance().addItem(product, 1);
            Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show();
        });

        binding.rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvProducts.setAdapter(productAdapter);
    }

    private void setupListeners() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadProducts() {
        List<Product> rawList;
        if (shopId != null) {
            rawList = firestoreManager.getProductsByShop(shopId);
        } else {
            rawList = firestoreManager.getProducts();
        }

        productList = new ArrayList<>();
        for (Product p : rawList) {
            if (p.isPublished()) {
                productList.add(p);
            }
        }
        productAdapter.setProducts(productList);
    }

    private void filterProducts(String query) {
        if (productList == null) return;
        List<Product> filtered = new ArrayList<>();
        for (Product p : productList) {
            if (p.getName().toLowerCase().contains(query.toLowerCase()) ||
                    p.getCategory().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(p);
            }
        }
        productAdapter.setProducts(filtered);
    }
}
