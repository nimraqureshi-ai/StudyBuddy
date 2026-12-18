package com.example.studybudy

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.studybudy.databinding.ActivityProfileBinding
import com.example.studybudy.util.UserProfile
import com.example.studybudy.util.UserProfileStore
import com.example.studybudy.util.startActivityWithFade

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding

    private val editProfileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val name = data?.getStringExtra(UserProfileStore.EXTRA_PROFILE_NAME)
            val email = data?.getStringExtra(UserProfileStore.EXTRA_PROFILE_EMAIL)
            if (!name.isNullOrBlank()) {
                displayProfile(name, email ?: UserProfileStore.load(this).email)
            } else {
                loadProfile()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupToolbar()
        setupNavigation()
        loadProfile()

        binding.btnLogout.setOnClickListener {
            logout()
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfile()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupNavigation() {
        binding.btnEditProfile.setOnClickListener {
            editProfileLauncher.launch(Intent(this, EditProfileActivity::class.java))
        }
        binding.btnChangePassword.setOnClickListener {
            startActivity(Intent(this, ChangePasswordActivity::class.java))
        }
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun loadProfile() {
        val profile = UserProfileStore.load(this)
        displayProfile(profile.name, profile.email)
    }

    private fun displayProfile(name: String, email: String) {
        binding.tvProfileName.text = name
        binding.tvProfileEmail.text = email
        binding.tvAvatarInitials.text = UserProfile.computeInitials(name)
    }

    private fun logout() {
        val prefs = getSharedPreferences("studybudy_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("is_logged_in", false).apply()

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivityWithFade(intent)
        finish()
    }
}
