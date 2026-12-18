package com.example.studybudy

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.studybudy.adapter.OnboardingAdapter
import com.example.studybudy.databinding.ActivityOnboardingBinding
import com.example.studybudy.util.startActivityWithFade
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupViewPager()

        binding.btnSkip.setOnClickListener { finishOnboarding() }
        binding.btnNext.setOnClickListener {
            if (binding.viewPager.currentItem < 2) {
                binding.viewPager.currentItem += 1
            } else {
                finishOnboarding()
            }
        }
    }

    private fun setupViewPager() {
        val items = listOf(
            OnboardingAdapter.OnboardingItem(
                android.R.drawable.ic_menu_today,
                getString(R.string.onboarding_1_title),
                getString(R.string.onboarding_1_text)
            ),
            OnboardingAdapter.OnboardingItem(
                android.R.drawable.ic_menu_share,
                getString(R.string.onboarding_2_title),
                getString(R.string.onboarding_2_text)
            ),
            OnboardingAdapter.OnboardingItem(
                android.R.drawable.ic_menu_sort_by_size,
                getString(R.string.onboarding_3_title),
                getString(R.string.onboarding_3_text)
            )
        )

        binding.viewPager.adapter = OnboardingAdapter(items)
        TabLayoutMediator(binding.tabLayoutIndicator, binding.viewPager) { _, _ -> }.attach()

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                if (position == 2) {
                    binding.btnNext.text = getString(R.string.get_started)
                } else {
                    binding.btnNext.text = getString(R.string.next)
                }
            }
        })
    }

    private fun finishOnboarding() {
        val prefs = getSharedPreferences("studybudy_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("first_launch", false).apply()
        startActivityWithFade(Intent(this, LoginActivity::class.java))
        finish()
    }
}
