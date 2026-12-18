package com.example.studybudy;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ActivityAddEditCourseBinding;
import com.example.studybudy.model.Course;
import com.example.studybudy.util.SimpleTextWatcher;

import java.util.UUID;

/**
 * Create or edit a Course record in SQLite, using ArrayAdapter + Spinner for credit hours.
 */
public class AddEditCourseActivity extends AppCompatActivity {
    private static final String[] CREDIT_OPTIONS = {"1", "2", "3", "4", "5"};

    private ActivityAddEditCourseBinding binding;
    private DatabaseHelper dbHelper;
    private String courseId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditCourseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        courseId = getIntent().getStringExtra("COURSE_ID");

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        setupCreditsSpinner();
        setupValidation();

        if (courseId != null) {
            loadCourseData(courseId);
            binding.toolbar.setTitle(R.string.edit_course);
        } else {
            // Default to 3 credits
            binding.spinnerCredits.setSelection(2);
        }

        binding.btnSave.setOnClickListener(v -> {
            if (validateForm()) {
                saveCourse();
            }
        });

        binding.btnCancel.setOnClickListener(v -> finish());
    }

    private void setupCreditsSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                CREDIT_OPTIONS
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerCredits.setAdapter(adapter);
    }

    private void setupValidation() {
        binding.etCourseName.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilCourseName.setError(null)));
        binding.etCourseCode.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilCourseCode.setError(null)));
        binding.etInstructor.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilInstructor.setError(null)));
        binding.etSemester.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilSemester.setError(null)));
    }

    private void loadCourseData(String id) {
        Course course = dbHelper.getCourseById(id);
        if (course == null) {
            return;
        }
        binding.etCourseName.setText(course.getName());
        binding.etCourseCode.setText(course.getCode());
        binding.etInstructor.setText(course.getInstructor());
        binding.etSemester.setText(course.getSemester());

        String creditsStr = String.valueOf(course.getCredits());
        for (int i = 0; i < CREDIT_OPTIONS.length; i++) {
            if (CREDIT_OPTIONS[i].equals(creditsStr)) {
                binding.spinnerCredits.setSelection(i);
                break;
            }
        }
    }

    private boolean validateForm() {
        boolean isValid = true;
        String name = binding.etCourseName.getText() != null ? binding.etCourseName.getText().toString().trim() : "";
        String code = binding.etCourseCode.getText() != null ? binding.etCourseCode.getText().toString().trim() : "";

        if (name.isEmpty()) {
            binding.tilCourseName.setError(getString(R.string.error_empty_field));
            isValid = false;
        }
        if (code.isEmpty()) {
            binding.tilCourseCode.setError(getString(R.string.error_empty_field));
            isValid = false;
        }
        if (!isValid) {
            Toast.makeText(this, R.string.msg_validation_error, Toast.LENGTH_SHORT).show();
        }
        return isValid;
    }

    private void saveCourse() {
        String name = binding.etCourseName.getText() != null ? binding.etCourseName.getText().toString().trim() : "";
        String code = binding.etCourseCode.getText() != null ? binding.etCourseCode.getText().toString().trim() : "";
        String instructor = binding.etInstructor.getText() != null ? binding.etInstructor.getText().toString().trim() : "";
        String semester = binding.etSemester.getText() != null ? binding.etSemester.getText().toString().trim() : "";

        int credits = 3;
        Object selected = binding.spinnerCredits.getSelectedItem();
        if (selected != null) {
            try {
                credits = Integer.parseInt(selected.toString());
            } catch (NumberFormatException ignored) {
                credits = 3;
            }
        }

        if (courseId == null) {
            Course newCourse = new Course(UUID.randomUUID().toString(), name, code, instructor, credits, semester, 0);
            dbHelper.insertCourse(newCourse);
        } else {
            Course existing = dbHelper.getCourseById(courseId);
            int existingProgress = existing != null ? existing.getProgress() : 0;
            Course updatedCourse = new Course(courseId, name, code, instructor, credits, semester, existingProgress);
            dbHelper.updateCourse(updatedCourse);
        }
        Toast.makeText(this, R.string.msg_course_saved, Toast.LENGTH_SHORT).show();
        finish();
    }
}
