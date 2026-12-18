package com.example.studybudy;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.databinding.ActivityChangePasswordBinding;
import com.example.studybudy.util.SimpleTextWatcher;
import com.example.studybudy.util.ValidationUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * In-app password update screen with current/new/confirm password checks.
 */
public class ChangePasswordActivity extends AppCompatActivity {
    private ActivityChangePasswordBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChangePasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        setupValidation();

        binding.btnSave.setOnClickListener(v -> {
            if (validateForm()) {
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.success)
                        .setMessage(getString(R.string.success_password_reset))
                        .setPositiveButton(R.string.ok, (dialog, which) -> finish())
                        .show();
            }
        });
    }

    private void setupValidation() {
        binding.etCurrentPassword.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilCurrentPassword.setError(null)));
        binding.etNewPassword.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilNewPassword.setError(null)));
        binding.etConfirmPassword.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilConfirmPassword.setError(null)));
    }

    private boolean validateForm() {
        boolean isValid = true;
        String current = binding.etCurrentPassword.getText() != null ? binding.etCurrentPassword.getText().toString() : "";
        String newPass = binding.etNewPassword.getText() != null ? binding.etNewPassword.getText().toString() : "";
        String confirm = binding.etConfirmPassword.getText() != null ? binding.etConfirmPassword.getText().toString() : "";

        if (current.isEmpty()) {
            binding.tilCurrentPassword.setError(getString(R.string.error_empty_field));
            isValid = false;
        }

        String passwordErr = ValidationUtils.validatePassword(this, newPass);
        if (passwordErr != null) {
            binding.tilNewPassword.setError(passwordErr);
            isValid = false;
        }

        if (!confirm.equals(newPass)) {
            binding.tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
            isValid = false;
        }

        return isValid;
    }
}
