package com.example.studybudy;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.databinding.ActivityEditProfileBinding;
import com.example.studybudy.util.SimpleTextWatcher;
import com.example.studybudy.util.UserProfile;
import com.example.studybudy.util.UserProfileStore;

/**
 * Allows editing user profile name and phone number with live avatar initials preview.
 */
public class EditProfileActivity extends AppCompatActivity {
    private ActivityEditProfileBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        loadUserData();

        binding.etName.addTextChangedListener(new SimpleTextWatcher(text -> {
            binding.tilName.setError(null);
            binding.tvAvatarInitials.setText(UserProfile.computeInitials(text));
        }));

        binding.btnSave.setOnClickListener(v -> {
            if (validateForm()) {
                String name = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
                String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
                String phone = binding.etPhone.getText() != null ? binding.etPhone.getText().toString().trim() : "";

                UserProfileStore.save(this, name, email, phone);

                Intent resultIntent = new Intent();
                resultIntent.putExtra(UserProfileStore.EXTRA_PROFILE_NAME, name);
                resultIntent.putExtra(UserProfileStore.EXTRA_PROFILE_EMAIL, email);
                resultIntent.putExtra(UserProfileStore.EXTRA_PROFILE_PHONE, phone);
                setResult(RESULT_OK, resultIntent);
                finish();
            }
        });
    }

    private void loadUserData() {
        UserProfile profile = UserProfileStore.load(this);
        binding.etName.setText(profile.getName());
        binding.etEmail.setText(profile.getEmail());
        binding.etPhone.setText(profile.getPhone());
        binding.tvAvatarInitials.setText(profile.getInitials());
    }

    private boolean validateForm() {
        if (binding.etName.getText() == null || binding.etName.getText().toString().trim().isEmpty()) {
            binding.tilName.setError(getString(R.string.error_empty_field));
            return false;
        }
        return true;
    }
}
