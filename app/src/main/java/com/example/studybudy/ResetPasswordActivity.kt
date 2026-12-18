package com.example.studybudy

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import com.example.studybudy.databinding.ActivityResetPasswordBinding
import com.example.studybudy.util.startActivityWithFade
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ResetPasswordActivity : AppCompatActivity() {
    private lateinit var binding: ActivityResetPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener { finish() }
        setupValidation()

        binding.btnResetPassword.setOnClickListener {
            if (validateForm()) {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.success)
                    .setMessage(getString(R.string.success_password_reset))
                    .setPositiveButton(R.string.login) { _, _ ->
                        val intent = Intent(this, LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivityWithFade(intent)
                    }
                    .show()
            }
        }
    }

    private fun setupValidation() {
        binding.etNewPassword.doOnTextChanged { _, _, _, _ -> binding.tilNewPassword.error = null }
        binding.etConfirmNewPassword.doOnTextChanged { _, _, _, _ -> binding.tilConfirmNewPassword.error = null }
    }

    private fun validateForm(): Boolean {
        var isValid = true
        val password = binding.etNewPassword.text.toString()
        val confirmPassword = binding.etConfirmNewPassword.text.toString()

        if (password.isEmpty()) {
            binding.tilNewPassword.error = getString(R.string.error_empty_field)
            isValid = false
        } else if (password.length < 8) {
            binding.tilNewPassword.error = getString(R.string.error_password_too_short)
            isValid = false
        } else if (!password.any { it.isDigit() } || !password.any { it.isLetter() }) {
            binding.tilNewPassword.error = getString(R.string.error_password_format)
            isValid = false
        }

        if (confirmPassword != password) {
            binding.tilConfirmNewPassword.error = getString(R.string.error_password_mismatch)
            isValid = false
        }

        return isValid
    }
}
