package com.example.studybudy.fragment;

import android.content.Intent;
import android.os.Bundle;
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

import com.example.studybudy.CreateGroupActivity;
import com.example.studybudy.DashboardActivity;
import com.example.studybudy.GroupDetailActivity;
import com.example.studybudy.R;
import com.example.studybudy.adapter.GroupAdapter;
import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.FragmentTabListBinding;
import com.example.studybudy.model.Group;
import com.example.studybudy.util.ModuleActions;
import com.example.studybudy.util.SimpleTextWatcher;

import java.util.Collections;
import java.util.List;

/**
 * Tab Fragment displaying SQLite Study Groups with search, Join button, and options/popup menus.
 */
public class GroupsFragment extends Fragment {
    private static final String KEY_QUERY = "key_query";
    private static final String KEY_SORT = "key_sort";
    private static final String KEY_JOINED_ONLY = "key_joined_only";

    private FragmentTabListBinding binding;
    private DatabaseHelper dbHelper;
    private GroupAdapter adapter;
    private String currentQuery = "";
    private String currentSort = DatabaseHelper.SORT_DEFAULT;
    private boolean joinedOnly = false;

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
            joinedOnly = savedInstanceState.getBoolean(KEY_JOINED_ONLY, false);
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
        outState.putBoolean(KEY_JOINED_ONLY, joinedOnly);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupFab() {
        binding.fabAdd.setText(R.string.create_group);
        binding.fabAdd.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.accent_groups));
        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CreateGroupActivity.class)));
    }

    private void setupRecyclerView() {
        adapter = new GroupAdapter(
                Collections.emptyList(),
                group -> {
                    dbHelper.setGroupJoined(group.getId(), true);
                    Toast.makeText(requireContext(), getString(R.string.msg_group_joined, group.getName()), Toast.LENGTH_SHORT).show();
                    onDataModified();
                },
                group -> {
                    Intent intent = new Intent(requireContext(), GroupDetailActivity.class);
                    intent.putExtra("GROUP_ID", group.getId());
                    startActivity(intent);
                }
        );
        adapter.setOnGroupMoreClickListener((group, anchor) ->
                ModuleActions.showGroupPopup(requireContext(), anchor, group, this::onDataModified));

        binding.rvItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvItems.setAdapter(adapter);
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
                menuInflater.inflate(R.menu.menu_groups_tab, menu);
                MenuItem joinedItem = menu.findItem(R.id.action_joined_only);
                if (joinedItem != null) {
                    joinedItem.setChecked(joinedOnly);
                }
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                int id = menuItem.getItemId();
                if (id == R.id.action_sort_name) {
                    currentSort = DatabaseHelper.SORT_GROUP_NAME;
                    refreshData();
                    Toast.makeText(requireContext(), getString(R.string.sort_applied, getString(R.string.action_sort_name)), Toast.LENGTH_SHORT).show();
                    return true;
                } else if (id == R.id.action_joined_only) {
                    joinedOnly = !joinedOnly;
                    menuItem.setChecked(joinedOnly);
                    refreshData();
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
        List<Group> groups = dbHelper.getGroups(currentQuery, joinedOnly, currentSort);
        adapter.updateData(groups);

        boolean isEmpty = groups.isEmpty();
        binding.rvItems.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.layoutEmpty.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        if (isEmpty) {
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_share);
            binding.layoutEmpty.tvEmptyTitle.setText(R.string.empty_groups);
            binding.layoutEmpty.tvEmptyMessage.setText(R.string.create_first_group);
            binding.layoutEmpty.btnEmptyAction.setText(R.string.create_group);
            binding.layoutEmpty.btnEmptyAction.setVisibility(View.VISIBLE);
            binding.layoutEmpty.btnEmptyAction.setOnClickListener(v ->
                    startActivity(new Intent(requireContext(), CreateGroupActivity.class)));
        }
    }
}
