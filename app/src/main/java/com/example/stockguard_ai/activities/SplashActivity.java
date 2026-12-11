package com.example.stockguard_ai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.stockguard_ai.databinding.ActivitySplashBinding;
import com.example.stockguard_ai.utils.Constants;
import com.example.stockguard_ai.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;
    private static final long SPLASH_DELAY = 2000L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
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
