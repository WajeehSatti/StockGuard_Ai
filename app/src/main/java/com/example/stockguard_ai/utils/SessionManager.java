package com.example.stockguard_ai.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.stockguard_ai.models.User;

public class SessionManager {

    private static SessionManager instance;
    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getApplicationContext().getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context.getApplicationContext());
        }
        return instance;
    }

    public void createSession(User user) {
        if (user == null) return;
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, true);
        editor.putString(Constants.KEY_USER_ID, user.getId());
        editor.putString(Constants.KEY_USER_NAME, user.getName());
        editor.putString(Constants.KEY_USER_EMAIL, user.getEmail());
        editor.putString(Constants.KEY_USER_PHONE, user.getPhone());
        editor.putString(Constants.KEY_USER_ROLE, user.getRole());
        editor.putString(Constants.KEY_SHOP_ID, user.getShopId());
        editor.commit();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(Constants.KEY_IS_LOGGED_IN, false);
    }

    public void setLoggedIn(boolean isLoggedIn) {
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, isLoggedIn);
        editor.commit();
    }

    public String getUserId() {
        return pref.getString(Constants.KEY_USER_ID, "");
    }

    public void setUserId(String userId) {
        editor.putString(Constants.KEY_USER_ID, userId);
        editor.commit();
    }

    public String getUserName() {
        return pref.getString(Constants.KEY_USER_NAME, "");
    }

    public void setUserName(String name) {
        editor.putString(Constants.KEY_USER_NAME, name);
        editor.commit();
    }

    public String getUserEmail() {
        return pref.getString(Constants.KEY_USER_EMAIL, "");
    }

    public void setUserEmail(String email) {
        editor.putString(Constants.KEY_USER_EMAIL, email);
        editor.commit();
    }

    public String getUserPhone() {
        return pref.getString(Constants.KEY_USER_PHONE, "");
    }

    public void setUserPhone(String phone) {
        editor.putString(Constants.KEY_USER_PHONE, phone);
        editor.commit();
    }

    public String getUserRole() {
        return pref.getString(Constants.KEY_USER_ROLE, Constants.ROLE_CUSTOMER);
    }

    public void setUserRole(String role) {
        editor.putString(Constants.KEY_USER_ROLE, role);
        editor.commit();
    }

    public String getShopId() {
        return pref.getString(Constants.KEY_SHOP_ID, "");
    }

    public void setShopId(String shopId) {
        editor.putString(Constants.KEY_SHOP_ID, shopId);
        editor.commit();
    }

    public User getCurrentUser() {
        if (!isLoggedIn()) {
            return null;
        }
        return new User(
                getUserId(),
                getUserName(),
                getUserEmail(),
                getUserPhone(),
                getUserRole(),
                getShopId()
        );
    }

    public void clearSession() {
        editor.clear();
        editor.commit();
    }

    public void logout() {
        clearSession();
    }
}
