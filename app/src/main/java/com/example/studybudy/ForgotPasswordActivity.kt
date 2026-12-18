package com.example.studybudy

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import com.example.studybudy.databinding.ActivityForgotPasswordBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ForgotPasswordActivity : AppCompatActivity() {
    private lateinit var binding: ActivityForgotPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.etEmailRecovery.doOnTextChanged { _, _, _, _ -> binding.tilEmailRecovery.error = null }

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnSendRecovery.setOnClickListener {
            val email = binding.etEmailRecovery.text.toString()

            if (email.isEmpty()) {
                binding.tilEmailRecovery.error = getString(R.string.error_empty_field)
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.tilEmailRecovery.error = getString(R.string.error_invalid_email)
            } else {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.success)
                    .setMessage(getString(R.string.success_recovery_sent))
                    .setPositiveButton(R.string.ok) { _, _ ->
                        startActivity(Intent(this, ResetPasswordActivity::class.java))
                        finish()
                    }
                    .show()
            }
        }
    }
}
