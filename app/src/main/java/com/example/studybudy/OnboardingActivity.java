package com.example.studybudy;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.example.studybudy.adapter.OnboardingAdapter;
import com.example.studybudy.databinding.ActivityOnboardingBinding;
import com.example.studybudy.util.ActivityTransitions;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.Arrays;
import java.util.List;

/**
 * Interactive 3-page onboarding tour shown on first application launch.
 */
public class OnboardingActivity extends AppCompatActivity {
    private ActivityOnboardingBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupViewPager();

        binding.btnSkip.setOnClickListener(v -> finishOnboarding());
        binding.btnNext.setOnClickListener(v -> {
            if (binding.viewPager.getCurrentItem() < 2) {
                binding.viewPager.setCurrentItem(binding.viewPager.getCurrentItem() + 1);
            } else {
                finishOnboarding();
            }
        });
    }

    private void setupViewPager() {
        List<OnboardingAdapter.OnboardingItem> items = Arrays.asList(
                new OnboardingAdapter.OnboardingItem(
                        android.R.drawable.ic_menu_today,
                        getString(R.string.onboarding_1_title),
                        getString(R.string.onboarding_1_text)
                ),
                new OnboardingAdapter.OnboardingItem(
                        android.R.drawable.ic_menu_share,
                        getString(R.string.onboarding_2_title),
                        getString(R.string.onboarding_2_text)
                ),
                new OnboardingAdapter.OnboardingItem(
                        android.R.drawable.ic_menu_sort_by_size,
                        getString(R.string.onboarding_3_title),
                        getString(R.string.onboarding_3_text)
                )
        );

        binding.viewPager.setAdapter(new OnboardingAdapter(items));
        new TabLayoutMediator(binding.tabLayoutIndicator, binding.viewPager, (tab, position) -> {
        }).attach();

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                binding.btnNext.setText(position == 2 ? R.string.get_started : R.string.next);
            }
        });
    }

    private void finishOnboarding() {
        SharedPreferences prefs = getSharedPreferences("studybudy_prefs", Context.MODE_PRIVATE);
        prefs.edit().putBoolean("first_launch", false).apply();
        ActivityTransitions.startActivityWithFade(this, new Intent(this, LoginActivity.class));
        finish();
    }
}
