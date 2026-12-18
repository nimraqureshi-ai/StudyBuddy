package com.example.studybudy;

import android.content.Intent;
import android.os.Bundle;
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

import com.example.studybudy.adapter.GroupAdapter;
import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ActivityGroupListBinding;
import com.example.studybudy.model.Group;
import com.example.studybudy.util.ModuleActions;
import com.example.studybudy.util.SimpleTextWatcher;

import java.util.Collections;
import java.util.List;

/**
 * Standalone Study Groups list screen backed by SQLite with search, options menu, and popup menu.
 */
public class GroupListActivity extends AppCompatActivity {
    private static final String KEY_QUERY = "key_query";
    private static final String KEY_SORT = "key_sort";
    private static final String KEY_JOINED_ONLY = "key_joined_only";

    private ActivityGroupListBinding binding;
    private DatabaseHelper dbHelper;
    private GroupAdapter adapter;
    private String currentQuery = "";
    private String currentSort = DatabaseHelper.SORT_DEFAULT;
    private boolean joinedOnly = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGroupListBinding.inflate(getLayoutInflater());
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
            joinedOnly = savedInstanceState.getBoolean(KEY_JOINED_ONLY, false);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        setupRecyclerView();
        setupSearch();

        binding.fabCreateGroup.setOnClickListener(v ->
                startActivity(new Intent(this, CreateGroupActivity.class)));

        updateUI();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_QUERY, currentQuery);
        outState.putString(KEY_SORT, currentSort);
        outState.putBoolean(KEY_JOINED_ONLY, joinedOnly);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }

    private void setupRecyclerView() {
        adapter = new GroupAdapter(
                Collections.emptyList(),
                group -> {
                    dbHelper.setGroupJoined(group.getId(), true);
                    Toast.makeText(this, getString(R.string.msg_group_joined, group.getName()), Toast.LENGTH_SHORT).show();
                    updateUI();
                },
                group -> {
                    Intent intent = new Intent(this, GroupDetailActivity.class);
                    intent.putExtra("GROUP_ID", group.getId());
                    startActivity(intent);
                }
        );
        adapter.setOnGroupMoreClickListener((group, anchor) ->
                ModuleActions.showGroupPopup(this, anchor, group, this::updateUI));

        binding.rvGroups.setLayoutManager(new LinearLayoutManager(this));
        binding.rvGroups.setAdapter(adapter);
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new SimpleTextWatcher(text -> {
            currentQuery = text;
            updateUI();
        }));
    }

    private void updateUI() {
        List<Group> groups = dbHelper.getGroups(currentQuery, joinedOnly, currentSort);
        adapter.updateData(groups);

        boolean isEmpty = groups.isEmpty();
        binding.rvGroups.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.layoutEmpty.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        if (isEmpty) {
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_share);
            binding.layoutEmpty.tvEmptyTitle.setText(R.string.empty_groups);
            binding.layoutEmpty.tvEmptyMessage.setText(R.string.create_first_group);
            binding.layoutEmpty.btnEmptyAction.setText(R.string.create_group);
            binding.layoutEmpty.btnEmptyAction.setVisibility(View.VISIBLE);
            binding.layoutEmpty.btnEmptyAction.setOnClickListener(v ->
                    startActivity(new Intent(this, CreateGroupActivity.class)));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_groups, menu);
        MenuItem joinedItem = menu.findItem(R.id.action_joined_only);
        if (joinedItem != null) {
            joinedItem.setChecked(joinedOnly);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_sort_name) {
            currentSort = DatabaseHelper.SORT_GROUP_NAME;
            updateUI();
            Toast.makeText(this, getString(R.string.sort_applied, getString(R.string.action_sort_name)), Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_joined_only) {
            joinedOnly = !joinedOnly;
            item.setChecked(joinedOnly);
            updateUI();
            return true;
        } else if (id == R.id.action_refresh) {
            updateUI();
            Toast.makeText(this, R.string.msg_data_refreshed, Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
