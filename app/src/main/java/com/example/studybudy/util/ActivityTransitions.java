package com.example.studybudy.util;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.core.app.ActivityOptionsCompat;

import com.example.studybudy.R;

/**
 * Helper for starting root-level navigation activities with a subtle cross-fade animation.
 */
public final class ActivityTransitions {

    private ActivityTransitions() {
    }

    public static void startActivityWithFade(Activity activity, Intent intent) {
        Bundle options = ActivityOptionsCompat.makeCustomAnimation(
                activity,
                R.anim.fade_in,
                R.anim.fade_out
        ).toBundle();
        activity.startActivity(intent, options);
    }
}
