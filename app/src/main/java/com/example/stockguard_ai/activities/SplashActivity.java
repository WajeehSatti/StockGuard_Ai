package com.example.stockguard_ai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.stockguard_ai.activities.customer.CustomerHomeActivity;
import com.example.stockguard_ai.activities.shopkeeper.ShopkeeperDashboardActivity;
import com.example.stockguard_ai.databinding.ActivitySplashBinding;
import com.example.stockguard_ai.utils.Constants;
import com.example.stockguard_ai.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;
    private static final long SPLASH_DELAY = 2000L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Force Light Mode app-wide so appearance doesn't depend on phone dark mode settings
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!isFinishing() && !isDestroyed()) {
                navigateToNextScreen();
            }
        }, SPLASH_DELAY);
    }

    private void navigateToNextScreen() {
        SessionManager sessionManager = SessionManager.getInstance(this);
        Log.d("ROLE_NAV_DEBUG", "SplashActivity.navigateToNextScreen. isLoggedIn: " + sessionManager.isLoggedIn() + ", Role: " + sessionManager.getUserRole());
        Intent intent;

        if (sessionManager.isLoggedIn()) {
            String userRole = sessionManager.getUserRole();
            if (Constants.ROLE_SHOPKEEPER.equalsIgnoreCase(userRole)) {
                intent = new Intent(SplashActivity.this, ShopkeeperDashboardActivity.class);
            } else {
                intent = new Intent(SplashActivity.this, CustomerHomeActivity.class);
            }
        } else {
            intent = new Intent(SplashActivity.this, RoleSelectActivity.class);
        }

        startActivity(intent);
        finish();
    }
}
