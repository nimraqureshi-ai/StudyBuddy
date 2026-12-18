package com.example.studybudy.util

import android.content.Context
import com.example.studybudy.R

data class UserProfile(
    val name: String,
    val email: String,
    val phone: String
) {
    val firstName: String
        get() = name.trim().split(Regex("\\s+")).firstOrNull()?.takeIf { it.isNotEmpty() } ?: name

    val initials: String
        get() = computeInitials(name)

    companion object {
        fun computeInitials(name: String): String {
            val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (parts.isEmpty()) return "?"
            return parts.take(2)
                .map { it.first().uppercaseChar() }
                .joinToString("")
        }
    }
}

object UserProfileStore {
    private const val PREFS_NAME = "studybudy_prefs"
    private const val KEY_NAME = "profile_name"
    private const val KEY_EMAIL = "profile_email"
    private const val KEY_PHONE = "profile_phone"

    const val EXTRA_PROFILE_NAME = "EXTRA_PROFILE_NAME"
    const val EXTRA_PROFILE_EMAIL = "EXTRA_PROFILE_EMAIL"
    const val EXTRA_PROFILE_PHONE = "EXTRA_PROFILE_PHONE"

    fun load(context: Context): UserProfile {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val name = prefs.getString(KEY_NAME, null)
            ?.takeIf { it.isNotBlank() }
            ?: context.getString(R.string.default_user_name)
        val email = prefs.getString(KEY_EMAIL, null)
            ?.takeIf { it.isNotBlank() }
            ?: context.getString(R.string.default_user_email)
        val phone = prefs.getString(KEY_PHONE, null)
            ?: context.getString(R.string.default_user_phone)
        return UserProfile(name = name, email = email, phone = phone)
    }

    fun save(context: Context, name: String, email: String, phone: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_NAME, name.trim())
            .putString(KEY_EMAIL, email.trim())
            .putString(KEY_PHONE, phone.trim())
            .apply()
    }
}
