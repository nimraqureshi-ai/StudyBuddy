package com.example.studybudy

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import com.example.studybudy.databinding.ActivityChangePasswordBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ChangePasswordActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChangePasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupToolbar()
        setupValidation()

        binding.btnSave.setOnClickListener {
            if (validateForm()) {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.success)
                    .setMessage(getString(R.string.success_password_reset))
                    .setPositiveButton(R.string.ok) { _, _ -> finish() }
                    .show()
            }
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupValidation() {
        binding.etCurrentPassword.doOnTextChanged { _, _, _, _ -> binding.tilCurrentPassword.error = null }
        binding.etNewPassword.doOnTextChanged { _, _, _, _ -> binding.tilNewPassword.error = null }
        binding.etConfirmPassword.doOnTextChanged { _, _, _, _ -> binding.tilConfirmPassword.error = null }
    }

    private fun validateForm(): Boolean {
        var isValid = true
        val current = binding.etCurrentPassword.text.toString()
        val new = binding.etNewPassword.text.toString()
        val confirm = binding.etConfirmPassword.text.toString()

        if (current.isEmpty()) {
            binding.tilCurrentPassword.error = getString(R.string.error_empty_field)
            isValid = false
        }

        if (new.isEmpty()) {
            binding.tilNewPassword.error = getString(R.string.error_empty_field)
            isValid = false
        } else if (new.length < 8) {
            binding.tilNewPassword.error = getString(R.string.error_password_too_short)
            isValid = false
        } else if (!new.any { it.isDigit() } || !new.any { it.isLetter() }) {
            binding.tilNewPassword.error = getString(R.string.error_password_format)
            isValid = false
        }

        if (confirm != new) {
            binding.tilConfirmPassword.error = getString(R.string.error_password_mismatch)
            isValid = false
        }

        return isValid
    }
}
