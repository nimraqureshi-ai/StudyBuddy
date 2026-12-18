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

import com.example.studybudy.AddEditCourseActivity;
import com.example.studybudy.CourseDetailActivity;
import com.example.studybudy.DashboardActivity;
import com.example.studybudy.R;
import com.example.studybudy.adapter.CourseAdapter;
import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.FragmentTabListBinding;
import com.example.studybudy.model.Course;
import com.example.studybudy.util.ModuleActions;
import com.example.studybudy.util.SimpleTextWatcher;

import java.util.Collections;
import java.util.List;

/**
 * Tab Fragment displaying SQLite Courses with search, sort, ContextMenu, and PopupMenu.
 */
public class CoursesFragment extends Fragment {
    private static final String KEY_QUERY = "key_query";
    private static final String KEY_SORT = "key_sort";

    private FragmentTabListBinding binding;
    private DatabaseHelper dbHelper;
    private CourseAdapter adapter;
    private String currentQuery = "";
    private String currentSort = DatabaseHelper.SORT_DEFAULT;
    private Course contextCourse;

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
            currentSort = savedInstanceState.getString(KEY_SORT, DatabaseHelper.SORT_DEFAULT);
        }

        setupFab();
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
        outState.putString(KEY_SORT, currentSort);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupFab() {
        binding.fabAdd.setText(R.string.add_course);
        binding.fabAdd.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.primary));
        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditCourseActivity.class)));
    }

    private void setupRecyclerView() {
        adapter = new CourseAdapter(Collections.emptyList(), course -> {
            Intent intent = new Intent(requireContext(), CourseDetailActivity.class);
            intent.putExtra("COURSE_ID", course.getId());
            startActivity(intent);
        });
        adapter.setOnCourseLongClickListener((course, v) -> {
            contextCourse = course;
            binding.rvItems.showContextMenu();
        });
        adapter.setOnCourseMoreClickListener((course, anchor) ->
                ModuleActions.showCoursePopup(requireContext(), anchor, course, this::onDataModified));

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
                menuInflater.inflate(R.menu.menu_courses_tab, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                int id = menuItem.getItemId();
                if (id == R.id.action_sort_name) {
                    currentSort = DatabaseHelper.SORT_COURSE_NAME;
                    refreshData();
                    Toast.makeText(requireContext(), getString(R.string.sort_applied, getString(R.string.action_sort_name)), Toast.LENGTH_SHORT).show();
                    return true;
                } else if (id == R.id.action_sort_code) {
                    currentSort = DatabaseHelper.SORT_COURSE_CODE;
                    refreshData();
                    Toast.makeText(requireContext(), getString(R.string.sort_applied, getString(R.string.action_sort_code)), Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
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
        List<Course> courses = dbHelper.getCourses(currentQuery, currentSort);
        adapter.updateData(courses);

        boolean isEmpty = courses.isEmpty();
        binding.rvItems.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.layoutEmpty.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        if (isEmpty) {
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_search);
            binding.layoutEmpty.tvEmptyTitle.setText(R.string.empty_courses);
            binding.layoutEmpty.tvEmptyMessage.setText(R.string.add_your_first_course);
            binding.layoutEmpty.btnEmptyAction.setText(R.string.add_course);
            binding.layoutEmpty.btnEmptyAction.setVisibility(View.VISIBLE);
            binding.layoutEmpty.btnEmptyAction.setOnClickListener(v ->
                    startActivity(new Intent(requireContext(), AddEditCourseActivity.class)));
        }
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (contextCourse != null) {
            requireActivity().getMenuInflater().inflate(R.menu.menu_context_course, menu);
            menu.setHeaderTitle(contextCourse.getName());
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (contextCourse == null) {
            return super.onContextItemSelected(item);
        }
        int id = item.getItemId();
        if (id == R.id.ctx_course_edit) {
            Course selected = contextCourse;
            contextCourse = null;
            ModuleActions.openEditCourse(requireContext(), selected.getId());
            return true;
        } else if (id == R.id.ctx_course_delete) {
            Course selected = contextCourse;
            contextCourse = null;
            ModuleActions.confirmDeleteCourse(requireContext(), selected.getId(), this::onDataModified);
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
