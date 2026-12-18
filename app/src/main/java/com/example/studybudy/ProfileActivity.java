package com.example.studybudy;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.databinding.ActivityProfileBinding;
import com.example.studybudy.util.ModuleActions;
import com.example.studybudy.util.UserProfile;
import com.example.studybudy.util.UserProfileStore;

/**
 * Displays the user's profile info and shortcuts to edit profile, change password, settings, and logout.
 */
public class ProfileActivity extends AppCompatActivity {
    private ActivityProfileBinding binding;

    private final ActivityResultLauncher<Intent> editProfileLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String name = result.getData().getStringExtra(UserProfileStore.EXTRA_PROFILE_NAME);
                    String email = result.getData().getStringExtra(UserProfileStore.EXTRA_PROFILE_EMAIL);
                    if (name != null && !name.trim().isEmpty()) {
                        String safeEmail = email != null ? email : UserProfileStore.load(this).getEmail();
                        displayProfile(name, safeEmail);
                    } else {
                        loadProfile();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        setupNavigation();
        loadProfile();

        binding.btnLogout.setOnClickListener(v -> ModuleActions.confirmLogout(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfile();
    }

    private void setupNavigation() {
        binding.btnEditProfile.setOnClickListener(v ->
                editProfileLauncher.launch(new Intent(this, EditProfileActivity.class)));
        binding.btnChangePassword.setOnClickListener(v ->
                startActivity(new Intent(this, ChangePasswordActivity.class)));
        binding.btnSettings.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
    }

    private void loadProfile() {
        UserProfile profile = UserProfileStore.load(this);
        displayProfile(profile.getName(), profile.getEmail());
    }

    private void displayProfile(String name, String email) {
        binding.tvProfileName.setText(name);
        binding.tvProfileEmail.setText(email);
        binding.tvAvatarInitials.setText(UserProfile.computeInitials(name));
    }
}
