package com.example.studybudy;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.databinding.ActivityForgotPasswordBinding;
import com.example.studybudy.util.SimpleTextWatcher;
import com.example.studybudy.util.ValidationUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Password recovery request screen.
 */
public class ForgotPasswordActivity extends AppCompatActivity {
    private ActivityForgotPasswordBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.etEmailRecovery.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilEmailRecovery.setError(null)));
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.btnSendRecovery.setOnClickListener(v -> {
            String email = binding.etEmailRecovery.getText() != null ? binding.etEmailRecovery.getText().toString() : "";
            String emailErr = ValidationUtils.validateEmail(this, email);
            if (emailErr != null) {
                binding.tilEmailRecovery.setError(emailErr);
            } else {
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.success)
                        .setMessage(getString(R.string.success_recovery_sent))
                        .setPositiveButton(R.string.ok, (dialog, which) -> {
                            startActivity(new Intent(this, ResetPasswordActivity.class));
                            finish();
                        })
                        .show();
            }
        });
    }
}
