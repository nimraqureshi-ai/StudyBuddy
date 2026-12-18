package com.example.studybudy;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ActivityCreateGroupBinding;
import com.example.studybudy.model.Group;
import com.example.studybudy.util.SimpleTextWatcher;

import java.util.UUID;

/**
 * Form screen for creating a new Study Group persisted in SQLite.
 */
public class CreateGroupActivity extends AppCompatActivity {
    private ActivityCreateGroupBinding binding;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateGroupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.etGroupName.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilGroupName.setError(null)));

        binding.btnCreate.setOnClickListener(v -> {
            String name = binding.etGroupName.getText() != null ? binding.etGroupName.getText().toString().trim() : "";
            String description = binding.etDescription.getText() != null ? binding.etDescription.getText().toString().trim() : "";
            boolean isPrivate = binding.switchPrivacy.isChecked();

            if (!name.isEmpty()) {
                Group newGroup = new Group(UUID.randomUUID().toString(), name, description, 1, isPrivate, true);
                dbHelper.insertGroup(newGroup);
                Toast.makeText(this, R.string.msg_group_created, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                binding.tilGroupName.setError(getString(R.string.error_empty_field));
                Toast.makeText(this, R.string.msg_validation_error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
