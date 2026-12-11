package com.example.stockguard_ai.utils;

public class Constants {
    // User Roles
    public static final String ROLE_SHOPKEEPER = "SHOPKEEPER";
    public static final String ROLE_CUSTOMER = "CUSTOMER";

    // Order Statuses
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_ACCEPTED = "ACCEPTED";
    public static final String STATUS_READY = "READY";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    // Intent Extra Keys
    public static final String EXTRA_PRODUCT_ID = "extra_product_id";
    public static final String EXTRA_SHOP_ID = "extra_shop_id";
    public static final String EXTRA_ORDER_ID = "extra_order_id";
    public static final String EXTRA_USER_ROLE = "extra_user_role";
    public static final String EXTRA_CATEGORY_NAME = "extra_category_name";

    // SharedPreferences Keys
    public static final String PREF_NAME = "StockGuardPrefs";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USER_NAME = "user_name";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_USER_PHONE = "user_phone";
    public static final String KEY_USER_ROLE = "user_role";
    public static final String KEY_SHOP_ID = "shop_id";
}
