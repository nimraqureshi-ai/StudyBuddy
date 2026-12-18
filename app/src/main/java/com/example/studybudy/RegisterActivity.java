package com.example.studybudy;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.databinding.ActivityRegisterBinding;
import com.example.studybudy.util.SimpleTextWatcher;
import com.example.studybudy.util.UserProfileStore;
import com.example.studybudy.util.ValidationUtils;

/**
 * Registration screen validating profile details and persisting user name/email.
 */
public class RegisterActivity extends AppCompatActivity {
    private ActivityRegisterBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupValidation();

        binding.btnRegister.setOnClickListener(v -> {
            if (validateForm()) {
                String existingPhone = UserProfileStore.load(this).getPhone();
                String name = binding.etName.getText() != null ? binding.etName.getText().toString() : "";
                String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString() : "";
                UserProfileStore.save(this, name, email, existingPhone);

                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });

        binding.btnBackToLogin.setOnClickListener(v -> finish());
        binding.tvLoginLink.setOnClickListener(v -> finish());
    }

    private void setupValidation() {
        binding.etName.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilName.setError(null)));
        binding.etEmail.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilEmail.setError(null)));
        binding.etPassword.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilPassword.setError(null)));
        binding.etConfirmPassword.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilConfirmPassword.setError(null)));
    }

    private boolean validateForm() {
        boolean isValid = true;
        String name = binding.etName.getText() != null ? binding.etName.getText().toString() : "";
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";
        String confirmPassword = binding.etConfirmPassword.getText() != null ? binding.etConfirmPassword.getText().toString() : "";

        if (name.isEmpty()) {
            binding.tilName.setError(getString(R.string.error_empty_field));
            isValid = false;
        }

        String emailErr = ValidationUtils.validateEmail(this, email);
        if (emailErr != null) {
            binding.tilEmail.setError(emailErr);
            isValid = false;
        }

        String passwordErr = ValidationUtils.validatePassword(this, password);
        if (passwordErr != null) {
            binding.tilPassword.setError(passwordErr);
            isValid = false;
        }

        if (!confirmPassword.equals(password)) {
            binding.tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
            isValid = false;
        }

        return isValid;
    }
}
