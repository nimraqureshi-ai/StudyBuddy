package com.example.studybudy;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.databinding.ActivityResetPasswordBinding;
import com.example.studybudy.util.ActivityTransitions;
import com.example.studybudy.util.SimpleTextWatcher;
import com.example.studybudy.util.ValidationUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Password reset screen with validation and redirect to login.
 */
public class ResetPasswordActivity extends AppCompatActivity {
    private ActivityResetPasswordBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityResetPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        setupValidation();

        binding.btnResetPassword.setOnClickListener(v -> {
            if (validateForm()) {
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.success)
                        .setMessage(getString(R.string.success_password_reset))
                        .setPositiveButton(R.string.login, (dialog, which) -> {
                            Intent intent = new Intent(this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            ActivityTransitions.startActivityWithFade(this, intent);
                        })
                        .show();
            }
        });
    }

    private void setupValidation() {
        binding.etNewPassword.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilNewPassword.setError(null)));
        binding.etConfirmNewPassword.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilConfirmNewPassword.setError(null)));
    }

    private boolean validateForm() {
        boolean isValid = true;
        String password = binding.etNewPassword.getText() != null ? binding.etNewPassword.getText().toString() : "";
        String confirmPassword = binding.etConfirmNewPassword.getText() != null ? binding.etConfirmNewPassword.getText().toString() : "";

        String passwordErr = ValidationUtils.validatePassword(this, password);
        if (passwordErr != null) {
            binding.tilNewPassword.setError(passwordErr);
            isValid = false;
        }

        if (!confirmPassword.equals(password)) {
            binding.tilConfirmNewPassword.setError(getString(R.string.error_password_mismatch));
            isValid = false;
        }

        return isValid;
    }
}
