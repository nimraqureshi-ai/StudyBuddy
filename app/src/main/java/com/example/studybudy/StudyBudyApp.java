package com.example.studybudy;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.studybudy.database.DatabaseHelper;

/**
 * Application subclass initializing night mode preference and SQLite database seeding.
 */
public class StudyBudyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        SharedPreferences prefs = getSharedPreferences("studybudy_prefs", Context.MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean("dark_mode", false);
        AppCompatDelegate.setDefaultNightMode(
                isDarkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );

        // Initialize SQLite database (creates tables and seeds default records on first run).
        DatabaseHelper.getInstance(this).getReadableDatabase();
    }
}
