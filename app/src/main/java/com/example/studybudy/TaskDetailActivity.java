package com.example.studybudy;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ActivityTaskDetailBinding;
import com.example.studybudy.model.Course;
import com.example.studybudy.model.Priority;
import com.example.studybudy.model.Task;
import com.example.studybudy.util.ModuleActions;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Displays detailed information for a Task with mark-done, edit, and delete actions.
 */
public class TaskDetailActivity extends AppCompatActivity {
    private ActivityTaskDetailBinding binding;
    private DatabaseHelper dbHelper;
    private String taskId;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTaskDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        taskId = getIntent().getStringExtra("TASK_ID");

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        loadData();

        binding.btnMarkDone.setOnClickListener(v -> {
            Task task = dbHelper.getTaskById(taskId);
            if (task == null) {
                return;
            }
            task.setDone(!task.isDone());
            dbHelper.updateTask(task);
            loadData();
        });

        binding.btnEdit.setOnClickListener(v -> ModuleActions.openEditTask(this, taskId));
        binding.btnDelete.setOnClickListener(v -> ModuleActions.confirmDeleteTask(this, taskId, this::finish));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        if (taskId == null || taskId.isEmpty()) {
            finish();
            return;
        }
        Task task = dbHelper.getTaskById(taskId);
        if (task == null) {
            finish();
            return;
        }
        binding.tvTaskTitle.setText(task.getTitle());
        binding.tvDescription.setText(task.getDescription());

        Course course = dbHelper.getCourseById(task.getCourseId());
        binding.tvCourseName.setText(course != null ? course.getName() : getString(R.string.no_course));
        binding.tvDueDate.setText(dateFormat.format(new Date(task.getDueDate())));

        Priority priority = task.getPriority() != null ? task.getPriority() : Priority.MEDIUM;
        binding.tvPriority.setText(priority.name());
        int priorityColor;
        switch (priority) {
            case LOW:
                priorityColor = 0xFF4CAF50;
                break;
            case HIGH:
                priorityColor = 0xFFF44336;
                break;
            case MEDIUM:
            default:
                priorityColor = 0xFFFFC107;
                break;
        }
        binding.tvPriority.setTextColor(priorityColor);
        binding.btnMarkDone.setText(task.isDone() ? R.string.mark_pending : R.string.mark_done);
    }
}
