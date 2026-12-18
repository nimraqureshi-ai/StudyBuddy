package com.example.studybudy.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.studybudy.R;

/**
 * Persists and loads user profile information from SharedPreferences.
 */
public final class UserProfileStore {

    private static final String PREFS_NAME = "studybudy_prefs";
    private static final String KEY_NAME = "profile_name";
    private static final String KEY_EMAIL = "profile_email";
    private static final String KEY_PHONE = "profile_phone";

    public static final String EXTRA_PROFILE_NAME = "EXTRA_PROFILE_NAME";
    public static final String EXTRA_PROFILE_EMAIL = "EXTRA_PROFILE_EMAIL";
    public static final String EXTRA_PROFILE_PHONE = "EXTRA_PROFILE_PHONE";

    private UserProfileStore() {
    }

    public static UserProfile load(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String name = prefs.getString(KEY_NAME, null);
        if (name == null || name.trim().isEmpty()) {
            name = context.getString(R.string.default_user_name);
        }
        String email = prefs.getString(KEY_EMAIL, null);
        if (email == null || email.trim().isEmpty()) {
            email = context.getString(R.string.default_user_email);
        }
        String phone = prefs.getString(KEY_PHONE, null);
        if (phone == null) {
            phone = context.getString(R.string.default_user_phone);
        }
        return new UserProfile(name, email, phone);
    }

    public static void save(Context context, String name, String email, String phone) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_NAME, name != null ? name.trim() : "")
                .putString(KEY_EMAIL, email != null ? email.trim() : "")
                .putString(KEY_PHONE, phone != null ? phone.trim() : "")
                .apply();
    }
}
