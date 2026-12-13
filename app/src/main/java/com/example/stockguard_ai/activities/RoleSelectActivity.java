package com.example.stockguard_ai.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;

import androidx.appcompat.app.AppCompatActivity;

import com.example.stockguard_ai.databinding.ActivityRoleSelectBinding;
import com.example.stockguard_ai.utils.Constants;
import com.example.stockguard_ai.utils.SessionManager;

public class RoleSelectActivity extends AppCompatActivity {

    private ActivityRoleSelectBinding binding;
    private String selectedRole = Constants.ROLE_SHOPKEEPER;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("ROLE_NAV_DEBUG", "RoleSelectActivity.onCreate");
        SessionManager.getInstance(this).logout();
        binding = ActivityRoleSelectBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        updateRoleSelection(Constants.ROLE_SHOPKEEPER);

        binding.cardShopkeeper.setOnClickListener(v -> updateRoleSelection(Constants.ROLE_SHOPKEEPER));
        binding.cardCustomer.setOnClickListener(v -> updateRoleSelection(Constants.ROLE_CUSTOMER));

        binding.btnLogin.setOnClickListener(v -> openLogin());
        binding.btnSignup.setOnClickListener(v -> openSignup());
    }

    private void updateRoleSelection(String role) {
        this.selectedRole = role;
        boolean isShopkeeper = Constants.ROLE_SHOPKEEPER.equals(role);

        binding.rbRoleShopkeeper.setChecked(isShopkeeper);
        binding.rbRoleCustomer.setChecked(!isShopkeeper);

        int strokeWidthPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 2, getResources().getDisplayMetrics());

        binding.cardShopkeeper.setStrokeWidth(isShopkeeper ? strokeWidthPx : 0);
        binding.cardCustomer.setStrokeWidth(isShopkeeper ? 0 : strokeWidthPx);
    }

    private void openLogin() {
        Log.d("ROLE_NAV_DEBUG", "RoleSelectActivity.openLogin with selectedRole: " + selectedRole);
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra(Constants.EXTRA_USER_ROLE, selectedRole);
        startActivity(intent);
        finish();
    }

    private void openSignup() {
        Log.d("ROLE_NAV_DEBUG", "RoleSelectActivity.openSignup with selectedRole: " + selectedRole);
        Intent intent = new Intent(this, SignupActivity.class);
        intent.putExtra(Constants.EXTRA_USER_ROLE, selectedRole);
        startActivity(intent);
        finish();
    }
}
