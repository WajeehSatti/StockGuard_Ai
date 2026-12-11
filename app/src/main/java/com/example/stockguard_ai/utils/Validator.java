package com.example.stockguard_ai.utils;

import android.text.TextUtils;
import android.util.Patterns;

public class Validator {

    public static boolean isValidEmail(String email) {
        if (TextUtils.isEmpty(email)) {
            return false;
        }
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.trim().length() >= 6;
    }

    public static boolean isNotEmpty(String input) {
        return input != null && !input.trim().isEmpty();
    }

    public static boolean isValidPhone(String phone) {
        if (TextUtils.isEmpty(phone)) {
            return false;
        }
        return phone.matches("^[0-9+() -]{7,15}$");
    }

    public static boolean isValidPrice(double price) {
        return price >= 0;
    }

    public static boolean isValidPrice(String priceStr) {
        if (TextUtils.isEmpty(priceStr)) {
            return false;
        }
        try {
            double price = Double.parseDouble(priceStr.trim());
            return price >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidQuantity(int quantity) {
        return quantity >= 0;
    }

    public static boolean isValidQuantity(String qtyStr) {
        if (TextUtils.isEmpty(qtyStr)) {
            return false;
        }
        try {
            int qty = Integer.parseInt(qtyStr.trim());
            return qty >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
