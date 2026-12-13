package com.example.stockguard_ai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.stockguard_ai.activities.customer.CustomerHomeActivity;
import com.example.stockguard_ai.activities.shopkeeper.ShopkeeperDashboardActivity;
import com.example.stockguard_ai.databinding.ActivitySignupBinding;
import com.example.stockguard_ai.firebase.AuthManager;
import com.example.stockguard_ai.models.User;
import com.example.stockguard_ai.utils.Constants;
import com.example.stockguard_ai.utils.Validator;

public class SignupActivity extends AppCompatActivity {

    private ActivitySignupBinding binding;
    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authManager = AuthManager.getInstance(this);

        // Check if role extra was passed
        String roleExtra = getIntent().getStringExtra(Constants.EXTRA_USER_ROLE);
        if (Constants.ROLE_SHOPKEEPER.equals(roleExtra)) {
            binding.rbShopkeeper.setChecked(true);
            binding.layoutShopFields.setVisibility(View.VISIBLE);
        } else {
            binding.rbCustomer.setChecked(true);
            binding.layoutShopFields.setVisibility(View.GONE);
        }

        // Handle role toggle
        binding.rgRole.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == binding.rbShopkeeper.getId()) {
                binding.layoutShopFields.setVisibility(View.VISIBLE);
            } else {
                binding.layoutShopFields.setVisibility(View.GONE);
            }
        });

        binding.btnRegister.setOnClickListener(v -> handleSignup());
        binding.tvLogin.setOnClickListener(v -> openLogin());
    }

    private String getSelectedRole() {
        return binding.rbShopkeeper.isChecked() ? Constants.ROLE_SHOPKEEPER : Constants.ROLE_CUSTOMER;
    }

    private void handleSignup() {
        clearErrors();

        String name = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String phone = binding.etPhone.getText() != null ? binding.etPhone.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";
        String role = getSelectedRole();
        boolean isShopkeeper = Constants.ROLE_SHOPKEEPER.equals(role);

        String shopName = binding.etShopName.getText() != null ? binding.etShopName.getText().toString().trim() : "";
        String shopAddress = binding.etShopAddress.getText() != null ? binding.etShopAddress.getText().toString().trim() : "";

        boolean isValid = true;

        if (!Validator.isNotEmpty(name)) {
            binding.tilName.setError("Full name is required");
            isValid = false;
        }

        if (!Validator.isValidEmail(email)) {
            binding.tilEmail.setError("Please enter a valid email address");
            isValid = false;
        }

        if (!Validator.isValidPhone(phone)) {
            binding.tilPhone.setError("Please enter a valid phone number");
            isValid = false;
        }

        if (!Validator.isValidPassword(password)) {
            binding.tilPassword.setError("Password must be at least 6 characters");
            isValid = false;
        }

        if (isShopkeeper) {
            if (!Validator.isNotEmpty(shopName)) {
                binding.tilShopName.setError("Shop name is required");
                isValid = false;
            }
            if (!Validator.isNotEmpty(shopAddress)) {
                binding.tilShopAddress.setError("Shop address is required");
                isValid = false;
            }
        }

        if (!isValid) return;

        setLoading(true);

        authManager.signup(name, email, phone, password, role, shopName, shopAddress, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                setLoading(false);
                Toast.makeText(SignupActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                navigateToDashboard(user);
            }

            @Override
            public void onFailure(String errorMessage) {
                setLoading(false);
                Toast.makeText(SignupActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void clearErrors() {
        binding.tilName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPhone.setError(null);
        binding.tilPassword.setError(null);
        binding.tilShopName.setError(null);
        binding.tilShopAddress.setError(null);
    }

    private void navigateToDashboard(User user) {
        Intent intent;
        String role = (user != null && user.getRole() != null) ? user.getRole() : getSelectedRole();
        if (Constants.ROLE_SHOPKEEPER.equalsIgnoreCase(role)) {
            intent = new Intent(SignupActivity.this, ShopkeeperDashboardActivity.class);
        } else {
            intent = new Intent(SignupActivity.this, CustomerHomeActivity.class);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra(Constants.EXTRA_USER_ROLE, getSelectedRole());
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnRegister.setEnabled(!isLoading);
    }
}
