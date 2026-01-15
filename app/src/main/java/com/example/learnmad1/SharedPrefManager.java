package com.example.learnmad1;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefManager {
    private static final String PREF_NAME = "LearnMADPrefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    // Level Selection Keys - ADDED
    private static final String KEY_SELECTED_LEVEL = "selected_level";
    private static final String KEY_IS_LEVEL_SELECTED = "is_level_selected";

    private static SharedPrefManager mInstance;
    private SharedPreferences sharedPreferences;

    private SharedPrefManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SharedPrefManager getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new SharedPrefManager(context);
        }
        return mInstance;
    }

    public void saveUserData(String userId, String email, String name, String role) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_ROLE, role);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    public String getUserRole() {
        return sharedPreferences.getString(KEY_USER_ROLE, "student");
    }

    public boolean isAdmin() {
        return getUserRole().equals("admin");
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public String getUserEmail() {
        return sharedPreferences.getString(KEY_USER_EMAIL, "");
    }

    public String getUserName() {
        return sharedPreferences.getString(KEY_USER_NAME, "");
    }

    public String getUserId() {
        return sharedPreferences.getString(KEY_USER_ID, "");
    }

    // ============= LEVEL SELECTION METHODS =============
    public void saveSelectedLevel(String level) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_SELECTED_LEVEL, level);
        editor.putBoolean(KEY_IS_LEVEL_SELECTED, true);
        editor.apply();
    }

    public String getSelectedLevel() {
        return sharedPreferences.getString(KEY_SELECTED_LEVEL, "beginner");
    }

    public boolean isLevelSelected() {
        return sharedPreferences.getBoolean(KEY_IS_LEVEL_SELECTED, false);
    }

    public void clearLevelSelection() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_SELECTED_LEVEL);
        editor.remove(KEY_IS_LEVEL_SELECTED);
        editor.apply();
    }
    // ============= END LEVEL SELECTION METHODS =============

    // Method to clear all data (kept for backward compatibility)
    public void clear() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }

    // Proper logout method
    public void logout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        // Clear only the user-specific data, keep other app preferences if any
        editor.remove(KEY_USER_ID);
        editor.remove(KEY_USER_EMAIL);
        editor.remove(KEY_USER_NAME);
        editor.remove(KEY_USER_ROLE);
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        // Keep level selection for next login
        // editor.remove(KEY_SELECTED_LEVEL);
        // editor.remove(KEY_IS_LEVEL_SELECTED);
        editor.apply();
    }

    // Optional: Clear everything including level selection on complete logout
    public void completeLogout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }
}