package com.example.studybudy;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ActivityAddEditTaskBinding;
import com.example.studybudy.model.Course;
import com.example.studybudy.model.Priority;
import com.example.studybudy.model.Task;
import com.example.studybudy.util.SimpleTextWatcher;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Create or edit a Task record in SQLite, using ArrayAdapter + Spinner for Course selection.
 */
public class AddEditTaskActivity extends AppCompatActivity {
    private static final String KEY_DUE_DATE = "key_due_date";

    private ActivityAddEditTaskBinding binding;
    private DatabaseHelper dbHelper;
    private String taskId;
    private long selectedDueDate = System.currentTimeMillis();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private List<Course> courseList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditTaskBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        taskId = getIntent().getStringExtra("TASK_ID");

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        setupCourseSpinner();
        setupDatePicker();
        setupValidation();

        if (savedInstanceState != null) {
            selectedDueDate = savedInstanceState.getLong(KEY_DUE_DATE, System.currentTimeMillis());
            binding.etDueDate.setText(dateFormat.format(new Date(selectedDueDate)));
        } else if (taskId != null) {
            loadTaskData(taskId);
            binding.toolbar.setTitle(R.string.edit_task);
        } else {
            String preselectedCourseId = getIntent().getStringExtra("COURSE_ID");
            if (preselectedCourseId != null) {
                selectCourseInSpinner(preselectedCourseId);
            }
            binding.etDueDate.setText(dateFormat.format(new Date(selectedDueDate)));
            binding.cgPriority.check(R.id.chipMedium);
        }

        if (savedInstanceState != null && taskId != null) {
            binding.toolbar.setTitle(R.string.edit_task);
        }

        binding.btnSave.setOnClickListener(v -> {
            if (validateForm()) {
                saveTask();
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(KEY_DUE_DATE, selectedDueDate);
    }

    private void setupCourseSpinner() {
        courseList = dbHelper.getAllCourses();
        List<String> labels = new ArrayList<>();
        labels.add(getString(R.string.no_course_selected));
        for (Course c : courseList) {
            labels.add(c.getName());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                labels
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerCourse.setAdapter(adapter);
    }

    private void selectCourseInSpinner(String courseId) {
        if (courseId == null || courseId.isEmpty()) {
            binding.spinnerCourse.setSelection(0);
            return;
        }
        for (int i = 0; i < courseList.size(); i++) {
            if (courseList.get(i).getId().equals(courseId)) {
                binding.spinnerCourse.setSelection(i + 1);
                return;
            }
        }
        binding.spinnerCourse.setSelection(0);
    }

    private void setupDatePicker() {
        binding.etDueDate.setOnClickListener(v -> {
            if (getSupportFragmentManager().findFragmentByTag("DATE_PICKER") != null) {
                return;
            }
            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText(R.string.due_date)
                    .setSelection(selectedDueDate)
                    .build();

            datePicker.addOnPositiveButtonClickListener(selection -> {
                selectedDueDate = selection;
                binding.etDueDate.setText(dateFormat.format(new Date(selectedDueDate)));
            });
            datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
        });
    }

    private void setupValidation() {
        binding.etTaskTitle.addTextChangedListener(new SimpleTextWatcher(text -> binding.tilTaskTitle.setError(null)));
    }

    private void loadTaskData(String id) {
        Task task = dbHelper.getTaskById(id);
        if (task == null) {
            return;
        }
        binding.etTaskTitle.setText(task.getTitle());
        binding.etDescription.setText(task.getDescription());
        selectCourseInSpinner(task.getCourseId());

        selectedDueDate = task.getDueDate();
        binding.etDueDate.setText(dateFormat.format(new Date(selectedDueDate)));

        Priority priority = task.getPriority() != null ? task.getPriority() : Priority.MEDIUM;
        switch (priority) {
            case LOW:
                binding.cgPriority.check(R.id.chipLow);
                break;
            case HIGH:
                binding.cgPriority.check(R.id.chipHigh);
                break;
            case MEDIUM:
            default:
                binding.cgPriority.check(R.id.chipMedium);
                break;
        }

        binding.switchReminder.setChecked(task.hasReminder());
    }

    private boolean validateForm() {
        String title = binding.etTaskTitle.getText() != null ? binding.etTaskTitle.getText().toString().trim() : "";
        if (title.isEmpty()) {
            binding.tilTaskTitle.setError(getString(R.string.error_empty_field));
            Toast.makeText(this, R.string.msg_validation_error, Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void saveTask() {
        String title = binding.etTaskTitle.getText() != null ? binding.etTaskTitle.getText().toString().trim() : "";
        String description = binding.etDescription.getText() != null ? binding.etDescription.getText().toString().trim() : "";

        int pos = binding.spinnerCourse.getSelectedItemPosition();
        String courseId = (pos > 0 && pos - 1 < courseList.size()) ? courseList.get(pos - 1).getId() : "";

        int checkedId = binding.cgPriority.getCheckedChipId();
        Priority priority;
        if (checkedId == R.id.chipLow) {
            priority = Priority.LOW;
        } else if (checkedId == R.id.chipHigh) {
            priority = Priority.HIGH;
        } else {
            priority = Priority.MEDIUM;
        }

        boolean hasReminder = binding.switchReminder.isChecked();

        if (taskId == null) {
            Task newTask = new Task(
                    UUID.randomUUID().toString(),
                    title,
                    description,
                    courseId,
                    selectedDueDate,
                    priority,
                    false,
                    hasReminder
            );
            dbHelper.insertTask(newTask);
        } else {
            Task existing = dbHelper.getTaskById(taskId);
            boolean existingIsDone = existing != null && existing.isDone();
            Task updatedTask = new Task(
                    taskId,
                    title,
                    description,
                    courseId,
                    selectedDueDate,
                    priority,
                    existingIsDone,
                    hasReminder
            );
            dbHelper.updateTask(updatedTask);
        }
        Toast.makeText(this, R.string.msg_task_saved, Toast.LENGTH_SHORT).show();
        finish();
    }
}
