package com.example.stockguard_ai.activities.shopkeeper;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.stockguard_ai.databinding.ActivityAddEditProductBinding;
import com.example.stockguard_ai.firebase.FirestoreManager;
import com.example.stockguard_ai.models.InventoryEvent;
import com.example.stockguard_ai.models.Product;
import com.example.stockguard_ai.utils.SessionManager;
import com.example.stockguard_ai.utils.Validator;

import java.util.UUID;

public class AddEditProductActivity extends AppCompatActivity {

    private ActivityAddEditProductBinding binding;
    private FirestoreManager firestoreManager;
    private SessionManager sessionManager;
    private String productId;
    private Product existingProduct;
    private String selectedImageUrl = "https://via.placeholder.com/150";

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        selectedImageUrl = imageUri.toString();
                        binding.ivProductImage.setImageURI(imageUri);
                        binding.ivProductImage.setVisibility(View.VISIBLE);
                        binding.layoutUploadPlaceholder.setVisibility(View.GONE);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditProductBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firestoreManager = FirestoreManager.getInstance(this);
        sessionManager = new SessionManager(this);

        productId = getIntent().getStringExtra("product_id");

        setupToolbar();
        loadProductData();
        setupListeners();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        if (productId != null) {
            binding.toolbar.setTitle("Edit Product");
        } else {
            binding.toolbar.setTitle("Add Product");
        }
    }

    private void loadProductData() {
        if (productId != null) {
            existingProduct = firestoreManager.getProductById(productId);
            if (existingProduct != null) {
                binding.etProductName.setText(existingProduct.getName());
                binding.etCategory.setText(existingProduct.getCategory());
                binding.etPrice.setText(String.valueOf(existingProduct.getPrice()));
                binding.etStock.setText(String.valueOf(existingProduct.getStockQuantity()));
                binding.etDescription.setText(existingProduct.getDescription());
                binding.switchPublished.setChecked(existingProduct.isPublished());

                if (existingProduct.getImageUrl() != null && !existingProduct.getImageUrl().isEmpty() && !existingProduct.getImageUrl().startsWith("http")) {
                    selectedImageUrl = existingProduct.getImageUrl();
                    try {
                        binding.ivProductImage.setImageURI(Uri.parse(selectedImageUrl));
                        binding.ivProductImage.setVisibility(View.VISIBLE);
                        binding.layoutUploadPlaceholder.setVisibility(View.GONE);
                    } catch (Exception e) {
                        // Fallback if URI parse fails
                    }
                }
            }
        }
    }

    private void setupListeners() {
        binding.cardImageUpload.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*");
            imagePickerLauncher.launch(intent);
        });

        binding.btnSaveProduct.setOnClickListener(v -> {
            String name = binding.etProductName.getText() != null ? binding.etProductName.getText().toString().trim() : "";
            String category = binding.etCategory.getText() != null ? binding.etCategory.getText().toString().trim() : "";
            String priceStr = binding.etPrice.getText() != null ? binding.etPrice.getText().toString().trim() : "";
            String stockStr = binding.etStock.getText() != null ? binding.etStock.getText().toString().trim() : "";
            String description = binding.etDescription.getText() != null ? binding.etDescription.getText().toString().trim() : "";
            boolean isPublished = binding.switchPublished.isChecked();

            if (!Validator.isNotEmpty(name)) {
                binding.etProductName.setError("Product name is required");
                return;
            }
            if (!Validator.isNotEmpty(priceStr) || !Validator.isValidPrice(priceStr)) {
                binding.etPrice.setError("Valid price is required");
                return;
            }
            if (!Validator.isNotEmpty(stockStr) || !Validator.isValidQuantity(stockStr)) {
                binding.etStock.setError("Valid quantity is required");
                return;
            }

            double price = Double.parseDouble(priceStr);
            int stock = Integer.parseInt(stockStr);
            String shopId = sessionManager.getShopId();

            if (existingProduct != null) {
                int stockDiff = stock - existingProduct.getStockQuantity();
                existingProduct.setName(name);
                existingProduct.setCategory(category);
                existingProduct.setPrice(price);
                existingProduct.setStockQuantity(stock);
                existingProduct.setDescription(description);
                existingProduct.setPublished(isPublished);
                existingProduct.setImageUrl(selectedImageUrl);

                firestoreManager.saveProduct(existingProduct);
                if (stockDiff != 0) {
                    firestoreManager.addInventoryEvent(new InventoryEvent(
                            UUID.randomUUID().toString(),
                            existingProduct.getId(),
                            shopId,
                            stockDiff > 0 ? "RESTOCK" : "ADJUSTMENT",
                            stockDiff,
                            System.currentTimeMillis(),
                            "Manual stock update"
                    ));
                }
                Toast.makeText(this, "Product updated successfully", Toast.LENGTH_SHORT).show();
            } else {
                String newId = "prod_" + UUID.randomUUID().toString().substring(0, 6);
                Product newProduct = new Product(
                        newId,
                        shopId,
                        name,
                        description,
                        price,
                        stock,
                        0,
                        category,
                        selectedImageUrl,
                        isPublished
                );
                firestoreManager.saveProduct(newProduct);
                firestoreManager.addInventoryEvent(new InventoryEvent(
                        UUID.randomUUID().toString(),
                        newId,
                        shopId,
                        "CREATE",
                        stock,
                        System.currentTimeMillis(),
                        "Initial product creation"
                ));
                Toast.makeText(this, "Product added successfully", Toast.LENGTH_SHORT).show();
            }
            finish();
        });
    }
}
