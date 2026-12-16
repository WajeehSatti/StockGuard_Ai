package com.example.stockguard_ai.activities.customer;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.stockguard_ai.activities.RoleSelectActivity;
import com.example.stockguard_ai.adapters.ProductAdapter;
import com.example.stockguard_ai.adapters.ShopAdapter;
import com.example.stockguard_ai.databinding.ActivityCustomerHomeBinding;
import com.example.stockguard_ai.firebase.AuthManager;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.Product;
import com.example.stockguard_ai.models.Shop;
import com.example.stockguard_ai.utils.CartManager;
import com.example.stockguard_ai.utils.SessionManager;

import java.util.List;

public class CustomerHomeActivity extends AppCompatActivity {

    private ActivityCustomerHomeBinding binding;
    private SessionManager sessionManager;
    private FirestoreManager firestoreManager;
    private AuthManager authManager;
    private ShopAdapter shopAdapter;
    private ProductAdapter productAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("ROLE_NAV_DEBUG", "CustomerHomeActivity.onCreate. Session Role: " + SessionManager.getInstance(this).getUserRole() + ", User: " + SessionManager.getInstance(this).getUserName());
        binding = ActivityCustomerHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        firestoreManager = FirestoreManager.getInstance(this);
        authManager = new AuthManager(this);

        setupUI();
        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void setupUI() {
        binding.tvCustomerName.setText(sessionManager.getUserName());

        binding.btnLogout.setOnClickListener(v -> {
            authManager.logout();
            Intent intent = new Intent(this, RoleSelectActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        binding.actionCart.setOnClickListener(v -> {
            startActivity(new Intent(this, CartActivity.class));
        });

        binding.actionShops.setOnClickListener(v -> {
            startActivity(new Intent(this, ShopListActivity.class));
        });

        binding.actionOrders.setOnClickListener(v -> {
            startActivity(new Intent(this, MyOrdersActivity.class));
        });

        binding.btnAiAssistant.setOnClickListener(v -> {
            startActivity(new Intent(this, AiShoppingAssistantActivity.class));
        });

        binding.cardPromo.setOnClickListener(v -> {
            startActivity(new Intent(this, AiShoppingAssistantActivity.class));
        });

        shopAdapter = new ShopAdapter();
        shopAdapter.setOnShopClickListener(shop -> {
            Intent intent = new Intent(this, ProductListActivity.class);
            intent.putExtra("shop_id", shop.getId());
            intent.putExtra("shop_name", shop.getName());
            startActivity(intent);
        });

        binding.rvShops.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        binding.rvShops.setAdapter(shopAdapter);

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

        // 2-Column Grid Layout for Products (Rows & Columns)
        binding.rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvProducts.setAdapter(productAdapter);

        binding.btnViewMoreProducts.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProductListActivity.class);
            intent.putExtra("shop_name", "All Products");
            startActivity(intent);
        });
    }

    private void loadData() {
        List<Shop> shops = firestoreManager.getShops();
        shopAdapter.setShops(shops);

        List<Product> allProducts = firestoreManager.getProducts();
        productAdapter.setProducts(allProducts);
    }
}
