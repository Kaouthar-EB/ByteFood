package com.warmth.restaurant.utils;

public class Constants {
    // Change this to your computer's IP address when testing on real device
    // Use 10.0.2.2 for Android Emulator
    // Use your local IP (e.g., 192.168.1.100) for real device
    public static final String BASE_URL = "http://10.40.64.136/restaurant_api/";
    // Si Apache utilise le port 8080, utilisez: "http://192.168.1.76:8080/restaurant_api/"

    // Note: Les endpoints sont gérés directement dans ApiService.java
    // Ces constantes peuvent être supprimées si non utilisées

    // SharedPreferences Keys
    public static final String PREF_NAME = "RestaurantPrefs";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USERNAME = "username";
    public static final String KEY_EMAIL = "email";
    public static final String KEY_FULL_NAME = "full_name";
    public static final String KEY_PHONE = "phone";
    public static final String KEY_ADDRESS = "address";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
}