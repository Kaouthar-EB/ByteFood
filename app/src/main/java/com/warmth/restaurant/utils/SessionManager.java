package com.warmth.restaurant.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.warmth.restaurant.models.User;

public class SessionManager {
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context _context;

    public SessionManager(Context context) {
        this._context = context;
        pref = _context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(User user) {
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, true);
        editor.putInt(Constants.KEY_USER_ID, user.getUserId());
        editor.putString(Constants.KEY_USERNAME, user.getUsername());
        editor.putString(Constants.KEY_EMAIL, user.getEmail());
        editor.putString(Constants.KEY_FULL_NAME, user.getFullName()); // Ensure User model has this
        editor.putString(Constants.KEY_PHONE, user.getPhone());
        editor.putString(Constants.KEY_ADDRESS, user.getAddress());
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(Constants.KEY_IS_LOGGED_IN, false);
    }

    public User getUserDetails() {
        User user = new User();
        user.setUserId(pref.getInt(Constants.KEY_USER_ID, 0));
        user.setUsername(pref.getString(Constants.KEY_USERNAME, null));
        user.setEmail(pref.getString(Constants.KEY_EMAIL, null));
        user.setFullName(pref.getString(Constants.KEY_FULL_NAME, null));
        user.setPhone(pref.getString(Constants.KEY_PHONE, null));
        user.setAddress(pref.getString(Constants.KEY_ADDRESS, null));
        return user;
    }

    public void logout() {
        editor.clear();
        editor.commit();
    }
}
