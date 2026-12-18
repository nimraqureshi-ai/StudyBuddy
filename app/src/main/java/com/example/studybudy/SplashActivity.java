package com.example.studybudy;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.util.ActivityTransitions;

/**
 * Entry splash screen routing first-time, logged-in, or signed-out users.
 */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            SharedPreferences prefs = getSharedPreferences("studybudy_prefs", Context.MODE_PRIVATE);
            boolean isFirstLaunch = prefs.getBoolean("first_launch", true);
            boolean isLoggedIn = prefs.getBoolean("is_logged_in", false);

            Class<?> targetActivity;
            if (isFirstLaunch) {
                targetActivity = OnboardingActivity.class;
            } else if (isLoggedIn) {
                targetActivity = DashboardActivity.class;
            } else {
                targetActivity = LoginActivity.class;
            }

            ActivityTransitions.startActivityWithFade(this, new Intent(this, targetActivity));
            finish();
        }, 2000);
    }
}
