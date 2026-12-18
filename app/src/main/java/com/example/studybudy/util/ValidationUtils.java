package com.example.studybudy.util;

import android.content.Context;
import android.util.Patterns;

import com.example.studybudy.R;

/**
 * Shared validation helpers for authentication and password management forms.
 */
public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static String validateEmail(Context ctx, String email) {
        if (email == null || email.isEmpty()) {
            return ctx.getString(R.string.error_empty_field);
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return ctx.getString(R.string.error_invalid_email);
        }
        return null;
    }

    public static String validatePassword(Context ctx, String password) {
        if (password == null || password.isEmpty()) {
            return ctx.getString(R.string.error_empty_field);
        }
        if (password.length() < 8) {
            return ctx.getString(R.string.error_password_too_short);
        }
        boolean hasDigit = false;
        boolean hasLetter = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (Character.isLetter(c)) {
                hasLetter = true;
            }
        }
        if (!hasDigit || !hasLetter) {
            return ctx.getString(R.string.error_password_format);
        }
        return null;
    }
}
