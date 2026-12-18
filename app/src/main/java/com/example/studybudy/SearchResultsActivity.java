package com.example.studybudy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studybudy.adapter.CourseAdapter;
import com.example.studybudy.adapter.NoteAdapter;
import com.example.studybudy.adapter.SearchSectionHeaderAdapter;
import com.example.studybudy.adapter.TaskAdapter;
import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ActivitySearchResultsBinding;
import com.example.studybudy.model.Course;
import com.example.studybudy.model.Note;
import com.example.studybudy.model.Task;
import com.example.studybudy.util.ModuleActions;
import com.example.studybudy.util.SimpleTextWatcher;

import java.util.Collections;
import java.util.List;

/**
 * Global search screen querying courses, tasks, and notes directly from SQLite.
 */
public class SearchResultsActivity extends AppCompatActivity {
    private ActivitySearchResultsBinding binding;
    private DatabaseHelper dbHelper;
    private SearchSectionHeaderAdapter courseHeaderAdapter;
    private CourseAdapter courseAdapter;
    private SearchSectionHeaderAdapter taskHeaderAdapter;
    private TaskAdapter taskAdapter;
    private SearchSectionHeaderAdapter noteHeaderAdapter;
    private NoteAdapter noteAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySearchResultsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        setupRecyclerView();
        setupSearch();

        updateSearch("");
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCurrentQuery();
    }

    private void refreshCurrentQuery() {
        String current = binding.etSearch.getText() != null ? binding.etSearch.getText().toString() : "";
        updateSearch(current);
    }

    private void setupRecyclerView() {
        courseHeaderAdapter = new SearchSectionHeaderAdapter(
                R.string.module_1,
                R.drawable.ic_school,
                R.color.accent_courses,
                R.color.soft_purple
        );
        courseAdapter = new CourseAdapter(Collections.emptyList(), course -> {
            Intent intent = new Intent(this, CourseDetailActivity.class);
            intent.putExtra("COURSE_ID", course.getId());
            startActivity(intent);
        });
        courseAdapter.setOnCourseMoreClickListener((course, anchor) ->
                ModuleActions.showCoursePopup(this, anchor, course, this::refreshCurrentQuery));

        taskHeaderAdapter = new SearchSectionHeaderAdapter(
                R.string.module_2,
                R.drawable.ic_checklist,
                R.color.accent_tasks,
                R.color.soft_blue
        );
        taskAdapter = new TaskAdapter(
                Collections.emptyList(),
                (task, isChecked) -> {
                    task.setDone(isChecked);
                    dbHelper.updateTask(task);
                    if (binding.rvSearchResults.isComputingLayout()) {
                        binding.rvSearchResults.post(this::refreshCurrentQuery);
                    } else {
                        refreshCurrentQuery();
                    }
                },
                task -> {
                    Intent intent = new Intent(this, TaskDetailActivity.class);
                    intent.putExtra("TASK_ID", task.getId());
                    startActivity(intent);
                }
        );
        taskAdapter.setOnTaskMoreClickListener((task, anchor) ->
                ModuleActions.showTaskPopup(this, anchor, task, this::refreshCurrentQuery));

        noteHeaderAdapter = new SearchSectionHeaderAdapter(
                R.string.module_3,
                R.drawable.ic_notes,
                R.color.accent_notes,
                R.color.soft_yellow
        );
        noteAdapter = new NoteAdapter(Collections.emptyList(), true, note -> {
            Intent intent = new Intent(this, NoteEditorActivity.class);
            intent.putExtra("NOTE_ID", note.getId());
            startActivity(intent);
        });
        noteAdapter.setOnNoteMoreClickListener((note, anchor) ->
                ModuleActions.showNotePopup(this, anchor, note, this::refreshCurrentQuery));

        binding.rvSearchResults.setLayoutManager(new LinearLayoutManager(this));
        binding.rvSearchResults.setAdapter(new ConcatAdapter(
                courseHeaderAdapter,
                courseAdapter,
                taskHeaderAdapter,
                taskAdapter,
                noteHeaderAdapter,
                noteAdapter
        ));
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new SimpleTextWatcher(this::updateSearch));
    }

    private void updateSearch(String rawQuery) {
        String query = rawQuery != null ? rawQuery.trim() : "";
        if (query.isEmpty()) {
            courseHeaderAdapter.update(0, false);
            courseAdapter.updateData(Collections.emptyList());
            taskHeaderAdapter.update(0, false);
            taskAdapter.updateData(Collections.emptyList());
            noteHeaderAdapter.update(0, false);
            noteAdapter.updateData(Collections.emptyList());

            binding.rvSearchResults.setVisibility(View.GONE);
            binding.layoutEmpty.getRoot().setVisibility(View.VISIBLE);
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_search);
            binding.layoutEmpty.tvEmptyTitle.setText(R.string.search_prompt_title);
            binding.layoutEmpty.tvEmptyMessage.setText(R.string.search_prompt_desc);
            binding.layoutEmpty.tvEmptyMessage.setVisibility(View.VISIBLE);
            binding.layoutEmpty.btnEmptyAction.setVisibility(View.GONE);
            return;
        }

        List<Course> courses = dbHelper.getCourses(query, DatabaseHelper.SORT_DEFAULT);
        List<Task> tasks = dbHelper.getTasks(null, DatabaseHelper.FILTER_ALL, query, DatabaseHelper.SORT_TASK_DUE_DATE);
        List<Note> notes = dbHelper.getNotes(null, query, DatabaseHelper.SORT_NOTE_DATE);

        courseHeaderAdapter.update(courses.size(), false);
        courseAdapter.updateData(courses);

        taskHeaderAdapter.update(tasks.size(), !courses.isEmpty());
        taskAdapter.updateData(tasks);

        noteHeaderAdapter.update(notes.size(), !courses.isEmpty() || !tasks.isEmpty());
        noteAdapter.updateData(notes);

        boolean isEmpty = courses.isEmpty() && tasks.isEmpty() && notes.isEmpty();
        binding.rvSearchResults.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.layoutEmpty.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        if (isEmpty) {
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_search);
            binding.layoutEmpty.tvEmptyTitle.setText(getString(R.string.no_results, query));
            binding.layoutEmpty.tvEmptyMessage.setVisibility(View.GONE);
            binding.layoutEmpty.btnEmptyAction.setVisibility(View.GONE);
        }
    }
}
