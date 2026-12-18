package com.example.studybudy;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studybudy.adapter.TaskAdapter;
import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ActivityTaskListBinding;
import com.example.studybudy.model.Course;
import com.example.studybudy.model.Task;
import com.example.studybudy.util.ModuleActions;
import com.example.studybudy.util.SimpleTextWatcher;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Collections;
import java.util.List;

/**
 * Standalone Tasks list screen backed by SQLite with filter chips, search, and menus.
 */
public class TaskListActivity extends AppCompatActivity {
    private static final String KEY_QUERY = "key_query";
    private static final String KEY_FILTER = "key_filter";
    private static final String KEY_SORT = "key_sort";

    private ActivityTaskListBinding binding;
    private DatabaseHelper dbHelper;
    private TaskAdapter adapter;
    private String courseFilterId;
    private String currentQuery = "";
    private String currentFilter = DatabaseHelper.FILTER_ALL;
    private String currentSort = DatabaseHelper.SORT_TASK_DUE_DATE;
    private Task contextTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTaskListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        courseFilterId = getIntent().getStringExtra("COURSE_ID");
        if (savedInstanceState != null) {
            currentQuery = savedInstanceState.getString(KEY_QUERY, "");
            currentFilter = savedInstanceState.getString(KEY_FILTER, DatabaseHelper.FILTER_ALL);
            currentSort = savedInstanceState.getString(KEY_SORT, DatabaseHelper.SORT_TASK_DUE_DATE);
        }

        setupToolbar();
        setupRecyclerView();
        setupFilters();
        setupSearch();

        binding.fabAddTask.setOnClickListener(v -> openAddTask());
        updateUI();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_QUERY, currentQuery);
        outState.putString(KEY_FILTER, currentFilter);
        outState.putString(KEY_SORT, currentSort);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        if (courseFilterId != null) {
            Course course = dbHelper.getCourseById(courseFilterId);
            if (course != null) {
                binding.toolbar.setSubtitle(course.getName());
            }
        }
    }

    private void openAddTask() {
        Intent intent = new Intent(this, AddEditTaskActivity.class);
        if (courseFilterId != null) {
            intent.putExtra("COURSE_ID", courseFilterId);
        }
        startActivity(intent);
    }

    private void setupRecyclerView() {
        adapter = new TaskAdapter(
                Collections.emptyList(),
                (task, isChecked) -> {
                    task.setDone(isChecked);
                    dbHelper.updateTask(task);
                    if (binding.rvTasks.isComputingLayout()) {
                        binding.rvTasks.post(this::updateUI);
                    } else {
                        updateUI();
                    }
                },
                task -> {
                    Intent intent = new Intent(this, TaskDetailActivity.class);
                    intent.putExtra("TASK_ID", task.getId());
                    startActivity(intent);
                }
        );
        adapter.setOnTaskLongClickListener((task, view) -> {
            contextTask = task;
            binding.rvTasks.showContextMenu();
        });
        adapter.setOnTaskMoreClickListener((task, anchor) ->
                ModuleActions.showTaskPopup(this, anchor, task, this::updateUI));

        binding.rvTasks.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTasks.setAdapter(adapter);
        registerForContextMenu(binding.rvTasks);
    }

    private void setupFilters() {
        if (DatabaseHelper.FILTER_PENDING.equals(currentFilter)) {
            binding.chipGroupFilter.check(R.id.chipPending);
        } else if (DatabaseHelper.FILTER_COMPLETED.equals(currentFilter)) {
            binding.chipGroupFilter.check(R.id.chipDone);
        } else if (DatabaseHelper.FILTER_OVERDUE.equals(currentFilter)) {
            binding.chipGroupFilter.check(R.id.chipOverdue);
        } else {
            binding.chipGroupFilter.check(R.id.chipAll);
        }

        binding.chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = group.getCheckedChipId();
            if (checkedId == R.id.chipPending) {
                currentFilter = DatabaseHelper.FILTER_PENDING;
            } else if (checkedId == R.id.chipDone) {
                currentFilter = DatabaseHelper.FILTER_COMPLETED;
            } else if (checkedId == R.id.chipOverdue) {
                currentFilter = DatabaseHelper.FILTER_OVERDUE;
            } else {
                currentFilter = DatabaseHelper.FILTER_ALL;
            }
            updateUI();
        });
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new SimpleTextWatcher(text -> {
            currentQuery = text;
            updateUI();
        }));
    }

    private void updateUI() {
        List<Task> tasks = dbHelper.getTasks(courseFilterId, currentFilter, currentQuery, currentSort);
        adapter.updateData(tasks);

        boolean isEmpty = tasks.isEmpty();
        binding.rvTasks.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.layoutEmpty.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        if (isEmpty) {
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_today);
            binding.layoutEmpty.tvEmptyTitle.setText(R.string.empty_tasks);
            binding.layoutEmpty.tvEmptyMessage.setText(R.string.add_your_first_task);
            binding.layoutEmpty.btnEmptyAction.setText(R.string.add_task);
            binding.layoutEmpty.btnEmptyAction.setVisibility(View.VISIBLE);
            binding.layoutEmpty.btnEmptyAction.setOnClickListener(v -> openAddTask());
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_tasks, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_filter_all) {
            binding.chipGroupFilter.check(R.id.chipAll);
            return true;
        } else if (id == R.id.action_filter_pending) {
            binding.chipGroupFilter.check(R.id.chipPending);
            return true;
        } else if (id == R.id.action_filter_completed) {
            binding.chipGroupFilter.check(R.id.chipDone);
            return true;
        } else if (id == R.id.action_filter_overdue) {
            binding.chipGroupFilter.check(R.id.chipOverdue);
            return true;
        } else if (id == R.id.action_sort_due_date) {
            currentSort = DatabaseHelper.SORT_TASK_DUE_DATE;
            updateUI();
            Toast.makeText(this, getString(R.string.sort_applied, getString(R.string.action_sort_due_date)), Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_sort_priority) {
            currentSort = DatabaseHelper.SORT_TASK_PRIORITY;
            updateUI();
            Toast.makeText(this, getString(R.string.sort_applied, getString(R.string.action_sort_priority)), Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_clear_completed) {
            confirmClearCompleted();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmClearCompleted() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.clear_completed_title)
                .setMessage(R.string.clear_completed_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    int deleted = dbHelper.clearCompletedTasks();
                    String msg = deleted > 0
                            ? getString(R.string.msg_completed_cleared, deleted)
                            : getString(R.string.msg_no_completed_tasks);
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                    updateUI();
                })
                .show();
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (contextTask != null) {
            getMenuInflater().inflate(R.menu.menu_context_task, menu);
            menu.setHeaderTitle(contextTask.getTitle());
            MenuItem toggle = menu.findItem(R.id.ctx_task_toggle_done);
            if (toggle != null) {
                toggle.setTitle(contextTask.isDone() ? R.string.mark_pending : R.string.mark_done);
            }
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (contextTask == null) {
            return super.onContextItemSelected(item);
        }
        Task selected = contextTask;
        contextTask = null;

        int id = item.getItemId();
        if (id == R.id.ctx_task_toggle_done) {
            selected.setDone(!selected.isDone());
            dbHelper.updateTask(selected);
            updateUI();
            return true;
        } else if (id == R.id.ctx_task_edit) {
            ModuleActions.openEditTask(this, selected.getId());
            return true;
        } else if (id == R.id.ctx_task_delete) {
            ModuleActions.confirmDeleteTask(this, selected.getId(), this::updateUI);
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
