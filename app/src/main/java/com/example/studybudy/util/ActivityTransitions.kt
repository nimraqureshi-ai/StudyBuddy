package com.example.studybudy.util

import android.app.Activity
import android.content.Intent
import androidx.core.app.ActivityOptionsCompat
import com.example.studybudy.R

/**
 * Starts an activity using a subtle cross-fade transition for root-level
 * navigation changes (e.g., Splash, Onboarding, Login, Dashboard, and Logout).
 */
fun Activity.startActivityWithFade(intent: Intent) {
    val options = ActivityOptionsCompat.makeCustomAnimation(this, R.anim.fade_in, R.anim.fade_out)
    startActivity(intent, options.toBundle())
}
