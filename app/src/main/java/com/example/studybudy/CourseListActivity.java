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
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studybudy.adapter.CourseAdapter;
import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ActivityCourseListBinding;
import com.example.studybudy.model.Course;
import com.example.studybudy.util.ModuleActions;
import com.example.studybudy.util.SimpleTextWatcher;

import java.util.Collections;
import java.util.List;

/**
 * Standalone Courses list screen backed by SQLite with Options, Context, and Popup menus.
 */
public class CourseListActivity extends AppCompatActivity {
    private static final String KEY_QUERY = "key_query";
    private static final String KEY_SORT = "key_sort";

    private ActivityCourseListBinding binding;
    private DatabaseHelper dbHelper;
    private CourseAdapter adapter;
    private String currentQuery = "";
    private String currentSort = DatabaseHelper.SORT_DEFAULT;
    private Course contextCourse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCourseListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        if (savedInstanceState != null) {
            currentQuery = savedInstanceState.getString(KEY_QUERY, "");
            currentSort = savedInstanceState.getString(KEY_SORT, DatabaseHelper.SORT_DEFAULT);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        setupRecyclerView();
        setupSearch();

        binding.fabAddCourse.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditCourseActivity.class)));

        updateUI();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_QUERY, currentQuery);
        outState.putString(KEY_SORT, currentSort);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }

    private void setupRecyclerView() {
        adapter = new CourseAdapter(Collections.emptyList(), course -> {
            Intent intent = new Intent(this, CourseDetailActivity.class);
            intent.putExtra("COURSE_ID", course.getId());
            startActivity(intent);
        });
        adapter.setOnCourseLongClickListener((course, view) -> {
            contextCourse = course;
            binding.rvCourses.showContextMenu();
        });
        adapter.setOnCourseMoreClickListener((course, anchor) ->
                ModuleActions.showCoursePopup(this, anchor, course, this::updateUI));

        binding.rvCourses.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCourses.setAdapter(adapter);
        registerForContextMenu(binding.rvCourses);
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new SimpleTextWatcher(text -> {
            currentQuery = text;
            updateUI();
        }));
    }

    private void updateUI() {
        List<Course> courses = dbHelper.getCourses(currentQuery, currentSort);
        adapter.updateData(courses);

        boolean isEmpty = courses.isEmpty();
        binding.rvCourses.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.layoutEmpty.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        if (isEmpty) {
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_search);
            binding.layoutEmpty.tvEmptyTitle.setText(R.string.empty_courses);
            binding.layoutEmpty.tvEmptyMessage.setText(R.string.add_your_first_course);
            binding.layoutEmpty.btnEmptyAction.setText(R.string.add_course);
            binding.layoutEmpty.btnEmptyAction.setVisibility(View.VISIBLE);
            binding.layoutEmpty.btnEmptyAction.setOnClickListener(v ->
                    startActivity(new Intent(this, AddEditCourseActivity.class)));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_courses, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem != null && searchItem.getActionView() instanceof SearchView) {
            SearchView searchView = (SearchView) searchItem.getActionView();
            searchView.setQueryHint(getString(R.string.search_hint));
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    currentQuery = query != null ? query : "";
                    updateUI();
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    currentQuery = newText != null ? newText : "";
                    updateUI();
                    return true;
                }
            });
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_sort_name) {
            currentSort = DatabaseHelper.SORT_COURSE_NAME;
            updateUI();
            Toast.makeText(this, getString(R.string.sort_applied, getString(R.string.action_sort_name)), Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_sort_code) {
            currentSort = DatabaseHelper.SORT_COURSE_CODE;
            updateUI();
            Toast.makeText(this, getString(R.string.sort_applied, getString(R.string.action_sort_code)), Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_refresh) {
            updateUI();
            Toast.makeText(this, R.string.msg_data_refreshed, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            ModuleActions.confirmLogout(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (contextCourse != null) {
            getMenuInflater().inflate(R.menu.menu_context_course, menu);
            menu.setHeaderTitle(contextCourse.getName());
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (contextCourse == null) {
            return super.onContextItemSelected(item);
        }
        Course selected = contextCourse;
        contextCourse = null;

        int id = item.getItemId();
        if (id == R.id.ctx_course_edit) {
            ModuleActions.openEditCourse(this, selected.getId());
            return true;
        } else if (id == R.id.ctx_course_delete) {
            ModuleActions.confirmDeleteCourse(this, selected.getId(), this::updateUI);
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
