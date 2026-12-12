package com.example.stockguard_ai.firebase;

import android.content.Context;

import com.example.stockguard_ai.models.Shop;
import com.example.stockguard_ai.models.User;
import com.example.stockguard_ai.utils.Constants;
import com.example.stockguard_ai.utils.SessionManager;

import java.util.UUID;

public class AuthManager {

    private static AuthManager instance;
    private final SessionManager sessionManager;
    private final FirestoreManager firestoreManager;

    public interface AuthCallback {
        void onSuccess(User user);
        void onFailure(String errorMessage);
    }

    public AuthManager(Context context) {
        this.sessionManager = SessionManager.getInstance(context);
        this.firestoreManager = FirestoreManager.getInstance(context);
    }

    public static synchronized AuthManager getInstance(Context context) {
        if (instance == null) {
            instance = new AuthManager(context.getApplicationContext());
        }
        return instance;
    }

    public void login(String email, String password, AuthCallback callback) {
        login(email, password, null, callback);
    }

    public void login(String email, String password, String selectedRole, AuthCallback callback) {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            if (callback != null) callback.onFailure("Email and password cannot be empty");
            return;
        }

        User existingUser = firestoreManager.getUserByEmail(email.trim());
        if (existingUser != null) {
            if (selectedRole != null && !selectedRole.isEmpty()) {
                existingUser.setRole(selectedRole);
                firestoreManager.saveUser(existingUser);
            }

            if (Constants.ROLE_SHOPKEEPER.equalsIgnoreCase(existingUser.getRole())) {
                Shop shop = firestoreManager.getShopByOwnerId(existingUser.getId());
                if (shop == null) {
                    String shopId = "shop_" + UUID.randomUUID().toString().substring(0, 8);
                    shop = new Shop(
                            shopId,
                            existingUser.getId(),
                            existingUser.getName() + "'s Shop",
                            "123 Main Street",
                            existingUser.getPhone(),
                            "Quality goods & excellent service",
                            true
                    );
                    firestoreManager.saveShop(shop);
                }
                existingUser.setShopId(shop.getId());
                firestoreManager.saveUser(existingUser);
            }

            sessionManager.createSession(existingUser);
            if (callback != null) callback.onSuccess(existingUser);
            return;
        }

        // Mock auto-creation if user doesn't exist yet
        String role = (selectedRole != null && !selectedRole.isEmpty()) ? selectedRole :
                (email.toLowerCase().contains("shop") ? Constants.ROLE_SHOPKEEPER : Constants.ROLE_CUSTOMER);
        
        String userId = "user_" + UUID.randomUUID().toString().substring(0, 8);
        String name = email.contains("@") ? email.substring(0, email.indexOf("@")) : "User";
        String shopId = "";

        if (Constants.ROLE_SHOPKEEPER.equalsIgnoreCase(role)) {
            shopId = "shop_" + UUID.randomUUID().toString().substring(0, 8);
            Shop newShop = new Shop(
                    shopId,
                    userId,
                    name + "'s Shop",
                    "123 Main Street",
                    "1234567890",
                    "Quality goods & excellent service",
                    true
            );
            firestoreManager.saveShop(newShop);
        }

        User newUser = new User(userId, name, email, "1234567890", role, shopId);
        firestoreManager.saveUser(newUser);
        sessionManager.createSession(newUser);

        if (callback != null) {
            callback.onSuccess(newUser);
        }
    }

    public void signup(String name, String email, String phone, String password,
                       String role, String shopName, AuthCallback callback) {
        signup(name, email, phone, password, role, shopName, null, callback);
    }

    public void signup(String name, String email, String phone, String password,
                       String role, String shopName, String shopAddress, AuthCallback callback) {
        if (email == null || email.trim().isEmpty()) {
            if (callback != null) callback.onFailure("Email cannot be empty");
            return;
        }

        User existingUser = firestoreManager.getUserByEmail(email.trim());
        if (existingUser != null) {
            if (callback != null) callback.onFailure("User with this email already exists");
            return;
        }

        String userId = "user_" + UUID.randomUUID().toString().substring(0, 8);
        String shopId = "";

        if (Constants.ROLE_SHOPKEEPER.equals(role)) {
            shopId = "shop_" + UUID.randomUUID().toString().substring(0, 8);
            Shop newShop = new Shop(
                    shopId,
                    userId,
                    (shopName != null && !shopName.isEmpty()) ? shopName : name + "'s Shop",
                    (shopAddress != null && !shopAddress.isEmpty()) ? shopAddress : "123 Main Street",
                    phone,
                    "Quality goods & excellent service",
                    true
            );
            firestoreManager.saveShop(newShop);
        }

        User newUser = new User(userId, name, email, phone, role, shopId);
        firestoreManager.saveUser(newUser);
        sessionManager.createSession(newUser);

        if (callback != null) {
            callback.onSuccess(newUser);
        }
    }

    public void logout() {
        sessionManager.logout();
    }

    public User getCurrentUser() {
        return sessionManager.getCurrentUser();
    }

    public boolean isUserLoggedIn() {
        return sessionManager.isLoggedIn();
    }
}
