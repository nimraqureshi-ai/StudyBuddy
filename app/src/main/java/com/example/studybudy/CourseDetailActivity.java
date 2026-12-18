package com.example.studybudy;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ActivityCourseDetailBinding;
import com.example.studybudy.model.Course;
import com.example.studybudy.util.ModuleActions;

/**
 * Displays details and linked tasks/notes counts for a single Course.
 */
public class CourseDetailActivity extends AppCompatActivity {
    private ActivityCourseDetailBinding binding;
    private DatabaseHelper dbHelper;
    private String courseId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCourseDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        courseId = getIntent().getStringExtra("COURSE_ID");

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        loadData();

        binding.btnEdit.setOnClickListener(v -> ModuleActions.openEditCourse(this, courseId));

        binding.btnDelete.setOnClickListener(v ->
                ModuleActions.confirmDeleteCourse(this, courseId, this::finish));

        binding.btnViewTasks.setOnClickListener(v -> {
            Intent intent = new Intent(this, TaskListActivity.class);
            intent.putExtra("COURSE_ID", courseId);
            startActivity(intent);
        });

        binding.btnViewNotes.setOnClickListener(v -> {
            Intent intent = new Intent(this, NoteListActivity.class);
            intent.putExtra("COURSE_ID", courseId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        if (courseId == null || courseId.isEmpty()) {
            finish();
            return;
        }
        Course course = dbHelper.getCourseById(courseId);
        if (course == null) {
            finish();
            return;
        }
        binding.tvCourseName.setText(course.getName());
        binding.tvCourseCode.setText(course.getCode());
        binding.tvInstructor.setText(course.getInstructor());
        binding.tvCreditsVal.setText(String.valueOf(course.getCredits()));

        binding.tvTasksCount.setText(String.valueOf(dbHelper.getTasksByCourse(course.getId()).size()));
        binding.tvNotesCount.setText(String.valueOf(dbHelper.getNotesByCourse(course.getId()).size()));
    }
}
