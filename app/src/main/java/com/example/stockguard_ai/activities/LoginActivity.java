package com.example.stockguard_ai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.stockguard_ai.activities.customer.CustomerHomeActivity;
import com.example.stockguard_ai.activities.shopkeeper.ShopkeeperDashboardActivity;
import com.example.stockguard_ai.databinding.ActivityLoginBinding;
import com.example.stockguard_ai.firebase.AuthManager;
import com.example.stockguard_ai.models.User;
import com.example.stockguard_ai.utils.Constants;
import com.example.stockguard_ai.utils.SessionManager;
import com.example.stockguard_ai.utils.Validator;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthManager authManager;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("ROLE_NAV_DEBUG", "LoginActivity.onCreate. roleExtra: " + getIntent().getStringExtra(Constants.EXTRA_USER_ROLE));
        SessionManager.getInstance(this).logout();
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authManager = AuthManager.getInstance(this);
        sessionManager = SessionManager.getInstance(this);

        // Pre-select role if passed from intent extra
        String roleExtra = getIntent().getStringExtra(Constants.EXTRA_USER_ROLE);
        if (Constants.ROLE_SHOPKEEPER.equals(roleExtra)) {
            binding.rbShopkeeper.setChecked(true);
        } else {
            binding.rbCustomer.setChecked(true);
        }

        binding.btnLogin.setOnClickListener(v -> handleLogin());
        binding.tvSignup.setOnClickListener(v -> openSignup());
    }

    private String getSelectedRole() {
        return binding.rbShopkeeper.isChecked() ? Constants.ROLE_SHOPKEEPER : Constants.ROLE_CUSTOMER;
    }

    private void handleLogin() {
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);

        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";
        String role = getSelectedRole();
        Log.d("ROLE_NAV_DEBUG", "LoginActivity.handleLogin clicked. Email: " + email + ", Selected Role: " + role);

        boolean isValid = true;

        if (!Validator.isValidEmail(email)) {
            binding.tilEmail.setError("Please enter a valid email address");
            isValid = false;
        }

        if (!Validator.isValidPassword(password)) {
            binding.tilPassword.setError("Password must be at least 6 characters");
            isValid = false;
        }

        if (!isValid) return;

        setLoading(true);

        authManager.login(email, password, role, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                Log.d("ROLE_NAV_DEBUG", "LoginActivity.AuthCallback.onSuccess. User: " + (user != null ? user.getEmail() : "null") + ", Role: " + (user != null ? user.getRole() : "null"));
                setLoading(false);
                Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                navigateToDashboard(user);
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.d("ROLE_NAV_DEBUG", "LoginActivity.AuthCallback.onFailure: " + errorMessage);
                setLoading(false);
                Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void navigateToDashboard(User user) {
        String role = getSelectedRole();
        Log.d("ROLE_NAV_DEBUG", "LoginActivity.navigateToDashboard. Selected Role: " + role + ", User Role: " + (user != null ? user.getRole() : "null"));
        Intent intent;
        if (user != null) {
            user.setRole(role);
            sessionManager.createSession(user);
        }
        if (Constants.ROLE_SHOPKEEPER.equalsIgnoreCase(role)) {
            intent = new Intent(LoginActivity.this, ShopkeeperDashboardActivity.class);
        } else {
            intent = new Intent(LoginActivity.this, CustomerHomeActivity.class);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        Log.d("ROLE_NAV_DEBUG", "LoginActivity launching intent to: " + (intent.getComponent() != null ? intent.getComponent().getClassName() : "unknown"));
        startActivity(intent);
        finish();
    }

    private void openSignup() {
        Intent intent = new Intent(this, SignupActivity.class);
        intent.putExtra(Constants.EXTRA_USER_ROLE, getSelectedRole());
        startActivity(intent);
    }

    private void setLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!isLoading);
    }
}
