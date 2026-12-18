package com.example.studybudy

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.studybudy.util.startActivityWithFade

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        Handler(Looper.getMainLooper()).postDelayed({
            val prefs = getSharedPreferences("studybudy_prefs", Context.MODE_PRIVATE)
            val isFirstLaunch = prefs.getBoolean("first_launch", true)
            val isLoggedIn = prefs.getBoolean("is_logged_in", false)

            val targetActivity = when {
                isFirstLaunch -> OnboardingActivity::class.java
                isLoggedIn -> DashboardActivity::class.java
                else -> LoginActivity::class.java
            }

            startActivityWithFade(Intent(this, targetActivity))
            finish()
        }, 2000)
    }
}
