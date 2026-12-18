package com.example.studybudy;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.databinding.ActivityLoginBinding;
import com.example.studybudy.util.ActivityTransitions;
import com.example.studybudy.util.SimpleTextWatcher;
import com.example.studybudy.util.ValidationUtils;

/**
 * Login screen with real-time email and password validation.
 */
public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupValidation();

        binding.btnLogin.setOnClickListener(v -> {
            if (validateForm()) {
                SharedPreferences prefs = getSharedPreferences("studybudy_prefs", Context.MODE_PRIVATE);
                prefs.edit().putBoolean("is_logged_in", true).apply();

                Intent intent = new Intent(this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                ActivityTransitions.startActivityWithFade(this, intent);
            }
        });

        binding.btnNavigateRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        binding.tvForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));
    }

    private void setupValidation() {
        binding.etEmail.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilEmail.setError(null)));
        binding.etPassword.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilPassword.setError(null)));
    }

    private boolean validateForm() {
        boolean isValid = true;
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";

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

        return isValid;
    }
}
