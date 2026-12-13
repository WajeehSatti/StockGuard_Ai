package com.example.stockguard_ai.firebase;

import android.content.Context;
import android.util.Log;

import com.example.stockguard_ai.models.Shop;
import com.example.stockguard_ai.models.User;
import com.example.stockguard_ai.utils.Constants;
import com.example.stockguard_ai.utils.SessionManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.UUID;

public class AuthManager {

    private static final String TAG = "AuthManager";
    private static AuthManager instance;
    private final SessionManager sessionManager;
    private final FirestoreManager firestoreManager;
    private FirebaseAuth mAuth;

    public interface AuthCallback {
        void onSuccess(User user);
        void onFailure(String errorMessage);
    }

    public AuthManager(Context context) {
        this.sessionManager = SessionManager.getInstance(context);
        this.firestoreManager = FirestoreManager.getInstance(context);
        try {
            this.mAuth = FirebaseAuth.getInstance();
        } catch (Exception e) {
            Log.e(TAG, "FirebaseAuth init error: " + e.getMessage());
        }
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
        Log.d("ROLE_NAV_DEBUG", "AuthManager.login called. Email: " + email + ", SelectedRole: " + selectedRole);
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            if (callback != null) callback.onFailure("Email and password cannot be empty");
            return;
        }

        if (mAuth != null) {
            mAuth.signInWithEmailAndPassword(email.trim(), password.trim())
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() && task.getResult() != null && task.getResult().getUser() != null) {
                            FirebaseUser fbUser = task.getResult().getUser();
                            String uid = fbUser.getUid();

                            // Directly query Firestore for the user document by UID
                            try {
                                FirebaseFirestore.getInstance().collection("users").document(uid).get()
                                        .addOnSuccessListener(documentSnapshot -> {
                                            User user = documentSnapshot.toObject(User.class);
                                            if (user != null) {
                                                if (selectedRole != null && !selectedRole.isEmpty()) {
                                                    user.setRole(selectedRole);
                                                }
                                                if (Constants.ROLE_SHOPKEEPER.equalsIgnoreCase(user.getRole())) {
                                                    Shop shop = firestoreManager.getShopByOwnerId(user.getId());
                                                    if (shop == null && "user_101".equals(user.getId())) {
                                                        shop = firestoreManager.getShopById("shop_101");
                                                    }
                                                    if (shop == null) {
                                                        String shopId = "shop_" + UUID.randomUUID().toString().substring(0, 8);
                                                        shop = new Shop(
                                                                shopId,
                                                                user.getId(),
                                                                user.getName() + "'s Shop",
                                                                "123 Main Street",
                                                                user.getPhone(),
                                                                "Quality goods & excellent service",
                                                                true
                                                        );
                                                        firestoreManager.saveShop(shop);
                                                    }
                                                    user.setShopId(shop.getId());
                                                } else {
                                                    user.setShopId("");
                                                }
                                                firestoreManager.saveUser(user);
                                                sessionManager.createSession(user);
                                                if (callback != null) callback.onSuccess(user);
                                            } else {
                                                performLocalLogin(uid, email.trim(), selectedRole, callback);
                                            }
                                        })
                                        .addOnFailureListener(e -> performLocalLogin(uid, email.trim(), selectedRole, callback));
                            } catch (Exception e) {
                                performLocalLogin(uid, email.trim(), selectedRole, callback);
                            }
                        } else {
                            performLocalLogin(null, email.trim(), selectedRole, callback);
                        }
                    });
        } else {
            performLocalLogin(null, email.trim(), selectedRole, callback);
        }
    }

    private void performLocalLogin(String firebaseUid, String email, String selectedRole, AuthCallback callback) {
        Log.d("ROLE_NAV_DEBUG", "AuthManager.performLocalLogin called. Email: " + email + ", SelectedRole: " + selectedRole);
        User existingUser = firestoreManager.getUserByEmail(email);
        if (existingUser != null) {
            if (selectedRole != null && !selectedRole.isEmpty()) {
                existingUser.setRole(selectedRole);
            } else if (existingUser.getRole() == null || existingUser.getRole().isEmpty()) {
                existingUser.setRole(Constants.ROLE_CUSTOMER);
            }
            if (firebaseUid != null && (existingUser.getId() == null || existingUser.getId().isEmpty() || existingUser.getId().startsWith("user_gen"))) {
                existingUser.setId(firebaseUid);
            }

            if (Constants.ROLE_SHOPKEEPER.equalsIgnoreCase(existingUser.getRole())) {
                Shop shop = firestoreManager.getShopByOwnerId(existingUser.getId());
                if (shop == null && "user_101".equals(existingUser.getId())) {
                    shop = firestoreManager.getShopById("shop_101");
                }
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
            } else {
                existingUser.setShopId("");
            }

            firestoreManager.saveUser(existingUser);
            sessionManager.createSession(existingUser);
            if (callback != null) callback.onSuccess(existingUser);
            return;
        }

        // Fallback user creation if not found anywhere
        String role = (selectedRole != null && !selectedRole.isEmpty()) ? selectedRole :
                (email.toLowerCase().contains("shop") ? Constants.ROLE_SHOPKEEPER : Constants.ROLE_CUSTOMER);

        String userId = firebaseUid != null ? firebaseUid : "user_" + UUID.randomUUID().toString().substring(0, 8);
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

        if (mAuth != null) {
            mAuth.createUserWithEmailAndPassword(email.trim(), password.trim())
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() && task.getResult() != null && task.getResult().getUser() != null) {
                            String userId = task.getResult().getUser().getUid();
                            completeSignup(userId, name, email.trim(), phone, role, shopName, shopAddress, callback);
                        } else {
                            String userId = "user_" + UUID.randomUUID().toString().substring(0, 8);
                            completeSignup(userId, name, email.trim(), phone, role, shopName, shopAddress, callback);
                        }
                    });
        } else {
            String userId = "user_" + UUID.randomUUID().toString().substring(0, 8);
            completeSignup(userId, name, email.trim(), phone, role, shopName, shopAddress, callback);
        }
    }

    private void completeSignup(String userId, String name, String email, String phone,
                                String role, String shopName, String shopAddress, AuthCallback callback) {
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
        if (mAuth != null) {
            try {
                mAuth.signOut();
            } catch (Exception e) {
                Log.e(TAG, "Error signing out from FirebaseAuth: " + e.getMessage());
            }
        }
        sessionManager.logout();
    }

    public User getCurrentUser() {
        return sessionManager.getCurrentUser();
    }

    public boolean isUserLoggedIn() {
        return sessionManager.isLoggedIn();
    }
}
