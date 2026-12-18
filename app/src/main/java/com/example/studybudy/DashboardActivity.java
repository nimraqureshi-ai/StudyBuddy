package com.example.studybudy;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.studybudy.adapter.DashboardPagerAdapter;
import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ActivityDashboardBinding;
import com.example.studybudy.fragment.CoursesFragment;
import com.example.studybudy.fragment.GroupsFragment;
import com.example.studybudy.fragment.NotesFragment;
import com.example.studybudy.fragment.TasksFragment;
import com.example.studybudy.util.ModuleActions;
import com.example.studybudy.util.UserProfile;
import com.example.studybudy.util.UserProfileStore;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * Main hub combining the StudyBudy overview cards, TabLayout + ViewPager2 module tabs,
 * Navigation Drawer (DrawerLayout + NavigationView), and Options Menu.
 */
public class DashboardActivity extends AppCompatActivity {
    private static final String KEY_SELECTED_TAB = "key_selected_tab";
    private static final String KEY_OVERVIEW_EXPANDED = "key_overview_expanded";

    private ActivityDashboardBinding binding;
    private DatabaseHelper dbHelper;
    private ActionBarDrawerToggle drawerToggle;
    private boolean isOverviewExpanded = true;
    private boolean enableAutoCollapse = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);

        int restoredTab = 0;
        if (savedInstanceState != null) {
            restoredTab = savedInstanceState.getInt(KEY_SELECTED_TAB, 0);
            isOverviewExpanded = savedInstanceState.getBoolean(KEY_OVERVIEW_EXPANDED, true);
        }

        setupToolbarAndDrawer();
        setupOverviewNavigation();
        setupTabsAndPager(restoredTab);
        syncDrawerSelectionForCurrentState(restoredTab, isOverviewExpanded);
        setupBackHandling();
        updateProfileHeader();
        refreshDashboardStats();
    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        if (drawerToggle != null) {
            drawerToggle.syncState();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateProfileHeader();
        refreshDashboardStats();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_TAB, binding.viewPager.getCurrentItem());
        outState.putBoolean(KEY_OVERVIEW_EXPANDED, isOverviewExpanded);
    }

    private void setupToolbarAndDrawer() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        drawerToggle = new ActionBarDrawerToggle(
                this,
                binding.drawerLayout,
                binding.toolbar,
                R.string.nav_open_drawer,
                R.string.nav_close_drawer
        );
        binding.drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        binding.appBarDashboard.addOnOffsetChangedListener((appBarLayout, verticalOffset) ->
                isOverviewExpanded = Math.abs(verticalOffset) < appBarLayout.getTotalScrollRange() / 2);

        binding.navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                binding.appBarDashboard.setExpanded(true, true);
            } else if (id == R.id.nav_courses) {
                selectTabAndExpandList(DashboardPagerAdapter.TAB_COURSES);
            } else if (id == R.id.nav_tasks) {
                selectTabAndExpandList(DashboardPagerAdapter.TAB_TASKS);
            } else if (id == R.id.nav_notes) {
                selectTabAndExpandList(DashboardPagerAdapter.TAB_NOTES);
            } else if (id == R.id.nav_groups) {
                selectTabAndExpandList(DashboardPagerAdapter.TAB_GROUPS);
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
            } else if (id == R.id.nav_about) {
                startActivity(new Intent(this, AboutActivity.class));
            } else if (id == R.id.nav_logout) {
                ModuleActions.confirmLogout(this);
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        binding.navigationView.setCheckedItem(R.id.nav_dashboard);
    }

    private void selectTabAndExpandList(int tabIndex) {
        binding.viewPager.setCurrentItem(tabIndex, true);
        binding.appBarDashboard.setExpanded(false, true);
    }

    private void setupOverviewNavigation() {
        binding.statCardCourses.setOnClickListener(v ->
                startActivity(new Intent(this, CourseListActivity.class)));
        binding.statCardTasks.setOnClickListener(v ->
                startActivity(new Intent(this, TaskListActivity.class)));
        binding.statCardNotes.setOnClickListener(v ->
                startActivity(new Intent(this, NoteListActivity.class)));
        binding.statCardGroups.setOnClickListener(v ->
                startActivity(new Intent(this, GroupListActivity.class)));

        binding.cardCourses.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditCourseActivity.class)));
        binding.cardTasks.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditTaskActivity.class)));
        binding.cardNotes.setOnClickListener(v ->
                startActivity(new Intent(this, NoteEditorActivity.class)));
        binding.cardGroups.setOnClickListener(v ->
                startActivity(new Intent(this, CreateGroupActivity.class)));

        binding.btnSearch.setOnClickListener(v ->
                startActivity(new Intent(this, SearchResultsActivity.class)));
        binding.btnSettings.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
        binding.btnProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
    }

    private void setupTabsAndPager(int initialTab) {
        DashboardPagerAdapter pagerAdapter = new DashboardPagerAdapter(this);
        binding.viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) -> {
            switch (position) {
                case DashboardPagerAdapter.TAB_TASKS:
                    tab.setText(R.string.module_2);
                    tab.setIcon(R.drawable.ic_checklist);
                    break;
                case DashboardPagerAdapter.TAB_NOTES:
                    tab.setText(R.string.module_3);
                    tab.setIcon(R.drawable.ic_notes);
                    break;
                case DashboardPagerAdapter.TAB_GROUPS:
                    tab.setText(R.string.module_4);
                    tab.setIcon(R.drawable.ic_group);
                    break;
                case DashboardPagerAdapter.TAB_COURSES:
                default:
                    tab.setText(R.string.module_1);
                    tab.setIcon(R.drawable.ic_school);
                    break;
            }
        }).attach();

        binding.viewPager.setCurrentItem(initialTab, false);
        binding.appBarDashboard.setExpanded(isOverviewExpanded, false);

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                syncDrawerSelectionForTab(tab.getPosition());
                if (enableAutoCollapse) {
                    binding.appBarDashboard.setExpanded(false, true);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                if (enableAutoCollapse) {
                    binding.appBarDashboard.setExpanded(false, true);
                }
            }
        });

        binding.tabLayout.post(() -> enableAutoCollapse = true);
    }

    private void syncDrawerSelectionForTab(int position) {
        if (!enableAutoCollapse) {
            return;
        }
        checkDrawerItemForTab(position);
    }

    private void syncDrawerSelectionForCurrentState(int position, boolean overviewExpanded) {
        if (overviewExpanded && position == DashboardPagerAdapter.TAB_COURSES) {
            binding.navigationView.setCheckedItem(R.id.nav_dashboard);
        } else {
            checkDrawerItemForTab(position);
        }
    }

    private void checkDrawerItemForTab(int position) {
        switch (position) {
            case DashboardPagerAdapter.TAB_TASKS:
                binding.navigationView.setCheckedItem(R.id.nav_tasks);
                break;
            case DashboardPagerAdapter.TAB_NOTES:
                binding.navigationView.setCheckedItem(R.id.nav_notes);
                break;
            case DashboardPagerAdapter.TAB_GROUPS:
                binding.navigationView.setCheckedItem(R.id.nav_groups);
                break;
            case DashboardPagerAdapter.TAB_COURSES:
            default:
                binding.navigationView.setCheckedItem(R.id.nav_courses);
                break;
        }
    }

    private void setupBackHandling() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void updateProfileHeader() {
        UserProfile profile = UserProfileStore.load(this);
        binding.tvGreeting.setText(getString(R.string.hello_user, profile.getFirstName()));
        binding.tvProfileInitials.setText(profile.getInitials());

        if (binding.navigationView.getHeaderCount() > 0) {
            View headerView = binding.navigationView.getHeaderView(0);
            TextView tvNavName = headerView.findViewById(R.id.tvNavHeaderName);
            TextView tvNavEmail = headerView.findViewById(R.id.tvNavHeaderEmail);
            if (tvNavName != null) {
                tvNavName.setText(profile.getName());
            }
            if (tvNavEmail != null) {
                tvNavEmail.setText(profile.getEmail());
            }
        }
    }

    public void refreshDashboardStats() {
        int courseCount = dbHelper.countCourses();
        binding.tvCourseCount.setText(String.valueOf(courseCount));
        binding.tvCourseBadge.setText(getResources().getQuantityString(R.plurals.courses_count, courseCount, courseCount));

        int pendingTasks = dbHelper.countPendingTasks();
        binding.tvPendingTasksCount.setText(String.valueOf(pendingTasks));
        binding.tvTaskBadge.setText(getString(R.string.pending_tasks, pendingTasks));

        int noteCount = dbHelper.countNotes();
        binding.tvTotalNotesCount.setText(String.valueOf(noteCount));
        binding.tvNoteBadge.setText(getResources().getQuantityString(R.plurals.notes_count, noteCount, noteCount));

        int groupCount = dbHelper.countJoinedGroups();
        binding.tvJoinedGroupsCount.setText(String.valueOf(groupCount));
        binding.tvGroupBadge.setText(getString(R.string.groups_joined_count, groupCount));
    }

    private void refreshAllFragments() {
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (fragment instanceof CoursesFragment) {
                ((CoursesFragment) fragment).refreshData();
            } else if (fragment instanceof TasksFragment) {
                ((TasksFragment) fragment).refreshData();
            } else if (fragment instanceof NotesFragment) {
                ((NotesFragment) fragment).refreshData();
            } else if (fragment instanceof GroupsFragment) {
                ((GroupsFragment) fragment).refreshData();
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (drawerToggle != null && drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        int id = item.getItemId();
        if (id == R.id.action_search) {
            startActivity(new Intent(this, SearchResultsActivity.class));
            return true;
        } else if (id == R.id.action_refresh) {
            refreshDashboardStats();
            refreshAllFragments();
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
}
