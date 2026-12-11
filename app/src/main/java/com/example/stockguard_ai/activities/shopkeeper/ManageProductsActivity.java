package com.example.stockguard_ai.activities.shopkeeper;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.stockguard_ai.adapters.ProductAdapter;
import com.example.stockguard_ai.databinding.ActivityManageProductsBinding;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Product;
import com.example.stockguard_ai.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class ManageProductsActivity extends AppCompatActivity {

    private ActivityManageProductsBinding binding;
    private FirestoreManager firestoreManager;
    private SessionManager sessionManager;
    private ProductAdapter productAdapter;
    private List<Product> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityManageProductsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firestoreManager = FirestoreManager.getInstance(this);
        sessionManager = new SessionManager(this);

        setupToolbar();
        setupRecyclerView();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        productAdapter = new ProductAdapter();
        productAdapter.setOnProductClickListener(product -> {
            Intent intent = new Intent(this, AddEditProductActivity.class);
            intent.putExtra("product_id", product.getId());
            startActivity(intent);
        });

        productAdapter.setOnProductEditListener(product -> {
            Intent intent = new Intent(this, AddEditProductActivity.class);
            intent.putExtra("product_id", product.getId());
            startActivity(intent);
        });

        productAdapter.setOnProductDeleteListener(product -> {
            firestoreManager.deleteProduct(product.getId());
            loadProducts();
        });

        binding.rvProducts.setLayoutManager(new LinearLayoutManager(this));
        binding.rvProducts.setAdapter(productAdapter);
    }

    private void setupListeners() {
        binding.fabAddProduct.setOnClickListener(v -> {
            startActivity(new Intent(this, AddEditProductActivity.class));
        });

        binding.etSearchProduct.addTextChangedListener(new TextWatcher() {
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
        String shopId = sessionManager.getShopId();
        productList = firestoreManager.getProductsByShop(shopId);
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
