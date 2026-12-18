package com.example.studybudy

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import com.example.studybudy.databinding.ActivityEditProfileBinding
import com.example.studybudy.util.UserProfile
import com.example.studybudy.util.UserProfileStore

class EditProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupToolbar()
        loadUserData()

        binding.etName.doOnTextChanged { text, _, _, _ ->
            binding.tilName.error = null
            binding.tvAvatarInitials.text = UserProfile.computeInitials(text?.toString() ?: "")
        }

        binding.btnSave.setOnClickListener {
            if (validateForm()) {
                val name = binding.etName.text.toString().trim()
                val email = binding.etEmail.text.toString().trim()
                val phone = binding.etPhone.text.toString().trim()

                UserProfileStore.save(this, name, email, phone)

                val resultIntent = Intent().apply {
                    putExtra(UserProfileStore.EXTRA_PROFILE_NAME, name)
                    putExtra(UserProfileStore.EXTRA_PROFILE_EMAIL, email)
                    putExtra(UserProfileStore.EXTRA_PROFILE_PHONE, phone)
                }
                setResult(RESULT_OK, resultIntent)
                finish()
            }
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun loadUserData() {
        val profile = UserProfileStore.load(this)
        binding.etName.setText(profile.name)
        binding.etEmail.setText(profile.email)
        binding.etPhone.setText(profile.phone)
        binding.tvAvatarInitials.text = profile.initials
    }

    private fun validateForm(): Boolean {
        if (binding.etName.text.isNullOrBlank()) {
            binding.tilName.error = getString(R.string.error_empty_field)
            return false
        }
        return true
    }
}
