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
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.example.studybudy.DashboardActivity;
import com.example.studybudy.NoteEditorActivity;
import com.example.studybudy.R;
import com.example.studybudy.adapter.NoteAdapter;
import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.FragmentTabListBinding;
import com.example.studybudy.model.Note;
import com.example.studybudy.util.ModuleActions;
import com.example.studybudy.util.SimpleTextWatcher;

import java.util.Collections;
import java.util.List;

/**
 * Tab Fragment displaying SQLite Notes in Grid or List layout with menus.
 */
public class NotesFragment extends Fragment {
    private static final String KEY_QUERY = "key_query";
    private static final String KEY_SORT = "key_sort";
    private static final String KEY_GRID = "key_grid";

    private FragmentTabListBinding binding;
    private DatabaseHelper dbHelper;
    private NoteAdapter adapter;
    private String currentQuery = "";
    private String currentSort = DatabaseHelper.SORT_NOTE_DATE;
    private boolean isGridMode = true;
    private Note contextNote;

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
            currentSort = savedInstanceState.getString(KEY_SORT, DatabaseHelper.SORT_NOTE_DATE);
            isGridMode = savedInstanceState.getBoolean(KEY_GRID, true);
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
        outState.putBoolean(KEY_GRID, isGridMode);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupFab() {
        binding.fabAdd.setText(R.string.new_note);
        binding.fabAdd.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.accent_notes));
        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), NoteEditorActivity.class)));
    }

    private void setupRecyclerView() {
        adapter = new NoteAdapter(Collections.emptyList(), !isGridMode, note -> {
            Intent intent = new Intent(requireContext(), NoteEditorActivity.class);
            intent.putExtra("NOTE_ID", note.getId());
            startActivity(intent);
        });
        adapter.setOnNoteLongClickListener((note, v) -> {
            contextNote = note;
            binding.rvItems.showContextMenu();
        });
        adapter.setOnNoteMoreClickListener((note, anchor) ->
                ModuleActions.showNotePopup(requireContext(), anchor, note, this::onDataModified));

        applyLayoutManager();
        binding.rvItems.setAdapter(adapter);
        registerForContextMenu(binding.rvItems);
    }

    private void applyLayoutManager() {
        if (isGridMode) {
            binding.rvItems.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        } else {
            binding.rvItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        }
        adapter.setUseListSpacing(!isGridMode);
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
                menuInflater.inflate(R.menu.menu_notes, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                int id = menuItem.getItemId();
                if (id == R.id.action_sort_date) {
                    currentSort = DatabaseHelper.SORT_NOTE_DATE;
                    refreshData();
                    Toast.makeText(requireContext(), getString(R.string.sort_applied, getString(R.string.action_sort_date)), Toast.LENGTH_SHORT).show();
                    return true;
                } else if (id == R.id.action_sort_title) {
                    currentSort = DatabaseHelper.SORT_NOTE_TITLE;
                    refreshData();
                    Toast.makeText(requireContext(), getString(R.string.sort_applied, getString(R.string.action_sort_title)), Toast.LENGTH_SHORT).show();
                    return true;
                } else if (id == R.id.action_toggle_layout) {
                    isGridMode = !isGridMode;
                    applyLayoutManager();
                    Toast.makeText(requireContext(), isGridMode ? R.string.msg_switched_grid : R.string.msg_switched_list, Toast.LENGTH_SHORT).show();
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
        List<Note> notes = dbHelper.getNotes(null, currentQuery, currentSort);
        adapter.updateData(notes);

        boolean isEmpty = notes.isEmpty();
        binding.rvItems.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.layoutEmpty.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        if (isEmpty) {
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_edit);
            binding.layoutEmpty.tvEmptyTitle.setText(R.string.empty_notes);
            binding.layoutEmpty.tvEmptyMessage.setText(R.string.add_your_first_note);
            binding.layoutEmpty.btnEmptyAction.setText(R.string.new_note);
            binding.layoutEmpty.btnEmptyAction.setVisibility(View.VISIBLE);
            binding.layoutEmpty.btnEmptyAction.setOnClickListener(v ->
                    startActivity(new Intent(requireContext(), NoteEditorActivity.class)));
        }
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (contextNote != null) {
            requireActivity().getMenuInflater().inflate(R.menu.menu_context_note, menu);
            menu.setHeaderTitle(contextNote.getTitle());
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (contextNote == null) {
            return super.onContextItemSelected(item);
        }
        int id = item.getItemId();
        if (id == R.id.ctx_note_edit) {
            Note selected = contextNote;
            contextNote = null;
            ModuleActions.openEditNote(requireContext(), selected.getId());
            return true;
        } else if (id == R.id.ctx_note_delete) {
            Note selected = contextNote;
            contextNote = null;
            ModuleActions.confirmDeleteNote(requireContext(), selected.getId(), this::onDataModified);
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
