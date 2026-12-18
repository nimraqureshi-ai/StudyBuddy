package com.example.studybudy.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studybudy.AddEditTaskActivity;
import com.example.studybudy.DashboardActivity;
import com.example.studybudy.R;
import com.example.studybudy.TaskDetailActivity;
import com.example.studybudy.adapter.TaskAdapter;
import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.FragmentTabListBinding;
import com.example.studybudy.model.Task;
import com.example.studybudy.util.ModuleActions;
import com.example.studybudy.util.SimpleTextWatcher;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Collections;
import java.util.List;

/**
 * Tab Fragment displaying SQLite Tasks with filter chips, search, options/context/popup menus.
 */
public class TasksFragment extends Fragment {
    private static final String KEY_QUERY = "key_query";
    private static final String KEY_FILTER = "key_filter";
    private static final String KEY_SORT = "key_sort";

    private FragmentTabListBinding binding;
    private DatabaseHelper dbHelper;
    private TaskAdapter adapter;
    private String currentQuery = "";
    private String currentFilter = DatabaseHelper.FILTER_ALL;
    private String currentSort = DatabaseHelper.SORT_TASK_DUE_DATE;
    private Task contextTask;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTabListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = DatabaseHelper.getInstance(requireContext());

        if (savedInstanceState != null) {
            currentQuery = savedInstanceState.getString(KEY_QUERY, "");
            currentFilter = savedInstanceState.getString(KEY_FILTER, DatabaseHelper.FILTER_ALL);
            currentSort = savedInstanceState.getString(KEY_SORT, DatabaseHelper.SORT_TASK_DUE_DATE);
        }

        setupFab();
        setupFilters();
        setupRecyclerView();
        setupSearch();
        setupMenu();
        refreshData();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_QUERY, currentQuery);
        outState.putString(KEY_FILTER, currentFilter);
        outState.putString(KEY_SORT, currentSort);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupFab() {
        binding.fabAdd.setText(R.string.add_task);
        binding.fabAdd.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.accent_tasks));
        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditTaskActivity.class)));
    }

    private void setupFilters() {
        binding.hsvTaskFilters.setVisibility(View.VISIBLE);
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
            refreshData();
        });
    }

    private void setupRecyclerView() {
        adapter = new TaskAdapter(
                Collections.emptyList(),
                (task, isChecked) -> {
                    task.setDone(isChecked);
                    dbHelper.updateTask(task);
                    if (binding != null && binding.rvItems.isComputingLayout()) {
                        binding.rvItems.post(this::onDataModified);
                    } else {
                        onDataModified();
                    }
                },
                task -> {
                    Intent intent = new Intent(requireContext(), TaskDetailActivity.class);
                    intent.putExtra("TASK_ID", task.getId());
                    startActivity(intent);
                }
        );
        adapter.setOnTaskLongClickListener((task, v) -> {
            contextTask = task;
            binding.rvItems.showContextMenu();
        });
        adapter.setOnTaskMoreClickListener((task, anchor) ->
                ModuleActions.showTaskPopup(requireContext(), anchor, task, this::onDataModified));

        binding.rvItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvItems.setAdapter(adapter);
        registerForContextMenu(binding.rvItems);
    }

    private void setupSearch() {
        if (!currentQuery.isEmpty()) {
            binding.etSearch.setText(currentQuery);
        }
        binding.etSearch.addTextChangedListener(new SimpleTextWatcher(text -> {
            currentQuery = text;
            refreshData();
        }));
    }

    private void setupMenu() {
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu_tasks, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                int id = menuItem.getItemId();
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
                    refreshData();
                    Toast.makeText(requireContext(), getString(R.string.sort_applied, getString(R.string.action_sort_due_date)), Toast.LENGTH_SHORT).show();
                    return true;
                } else if (id == R.id.action_sort_priority) {
                    currentSort = DatabaseHelper.SORT_TASK_PRIORITY;
                    refreshData();
                    Toast.makeText(requireContext(), getString(R.string.sort_applied, getString(R.string.action_sort_priority)), Toast.LENGTH_SHORT).show();
                    return true;
                } else if (id == R.id.action_clear_completed) {
                    confirmClearCompleted();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    private void confirmClearCompleted() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.clear_completed_title)
                .setMessage(R.string.clear_completed_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    int deleted = dbHelper.clearCompletedTasks();
                    String msg = deleted > 0
                            ? getString(R.string.msg_completed_cleared, deleted)
                            : getString(R.string.msg_no_completed_tasks);
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
                    onDataModified();
                })
                .show();
    }

    private void onDataModified() {
        refreshData();
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).refreshDashboardStats();
        }
    }

    public void refreshData() {
        if (binding == null) {
            return;
        }
        List<Task> tasks = dbHelper.getTasks(null, currentFilter, currentQuery, currentSort);
        adapter.updateData(tasks);

        boolean isEmpty = tasks.isEmpty();
        binding.rvItems.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.layoutEmpty.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        if (isEmpty) {
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_today);
            binding.layoutEmpty.tvEmptyTitle.setText(R.string.empty_tasks);
            binding.layoutEmpty.tvEmptyMessage.setText(R.string.add_your_first_task);
            binding.layoutEmpty.btnEmptyAction.setText(R.string.add_task);
            binding.layoutEmpty.btnEmptyAction.setVisibility(View.VISIBLE);
            binding.layoutEmpty.btnEmptyAction.setOnClickListener(v ->
                    startActivity(new Intent(requireContext(), AddEditTaskActivity.class)));
        }
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (contextTask != null) {
            requireActivity().getMenuInflater().inflate(R.menu.menu_context_task, menu);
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
        int id = item.getItemId();
        if (id == R.id.ctx_task_toggle_done) {
            Task selected = contextTask;
            contextTask = null;
            selected.setDone(!selected.isDone());
            dbHelper.updateTask(selected);
            onDataModified();
            return true;
        } else if (id == R.id.ctx_task_edit) {
            Task selected = contextTask;
            contextTask = null;
            ModuleActions.openEditTask(requireContext(), selected.getId());
            return true;
        } else if (id == R.id.ctx_task_delete) {
            Task selected = contextTask;
            contextTask = null;
            ModuleActions.confirmDeleteTask(requireContext(), selected.getId(), this::onDataModified);
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
