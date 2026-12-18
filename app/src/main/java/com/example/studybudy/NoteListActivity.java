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
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.example.studybudy.adapter.NoteAdapter;
import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ActivityNoteListBinding;
import com.example.studybudy.model.Course;
import com.example.studybudy.model.Note;
import com.example.studybudy.util.ModuleActions;
import com.example.studybudy.util.SimpleTextWatcher;

import java.util.Collections;
import java.util.List;

/**
 * Standalone Notes list screen backed by SQLite with Grid/List toggle and menus.
 */
public class NoteListActivity extends AppCompatActivity {
    private static final String KEY_QUERY = "key_query";
    private static final String KEY_SORT = "key_sort";
    private static final String KEY_GRID = "key_grid";

    private ActivityNoteListBinding binding;
    private DatabaseHelper dbHelper;
    private NoteAdapter adapter;
    private String courseFilterId;
    private String currentQuery = "";
    private String currentSort = DatabaseHelper.SORT_NOTE_DATE;
    private boolean isGridMode = true;
    private Note contextNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNoteListBinding.inflate(getLayoutInflater());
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
            currentSort = savedInstanceState.getString(KEY_SORT, DatabaseHelper.SORT_NOTE_DATE);
            isGridMode = savedInstanceState.getBoolean(KEY_GRID, true);
        }

        setupToolbar();
        setupRecyclerView();
        setupSearch();

        binding.fabAddNote.setOnClickListener(v -> openNewNote());
        updateUI();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_QUERY, currentQuery);
        outState.putString(KEY_SORT, currentSort);
        outState.putBoolean(KEY_GRID, isGridMode);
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

    private void openNewNote() {
        Intent intent = new Intent(this, NoteEditorActivity.class);
        if (courseFilterId != null) {
            intent.putExtra("COURSE_ID", courseFilterId);
        }
        startActivity(intent);
    }

    private void setupRecyclerView() {
        adapter = new NoteAdapter(Collections.emptyList(), !isGridMode, note -> {
            Intent intent = new Intent(this, NoteEditorActivity.class);
            intent.putExtra("NOTE_ID", note.getId());
            startActivity(intent);
        });
        adapter.setOnNoteLongClickListener((note, view) -> {
            contextNote = note;
            binding.rvNotes.showContextMenu();
        });
        adapter.setOnNoteMoreClickListener((note, anchor) ->
                ModuleActions.showNotePopup(this, anchor, note, this::updateUI));

        applyLayoutManager();
        binding.rvNotes.setAdapter(adapter);
        registerForContextMenu(binding.rvNotes);
    }

    private void applyLayoutManager() {
        if (isGridMode) {
            binding.rvNotes.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        } else {
            binding.rvNotes.setLayoutManager(new LinearLayoutManager(this));
        }
        adapter.setUseListSpacing(!isGridMode);
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new SimpleTextWatcher(text -> {
            currentQuery = text;
            updateUI();
        }));
    }

    private void updateUI() {
        List<Note> notes = dbHelper.getNotes(courseFilterId, currentQuery, currentSort);
        adapter.updateData(notes);

        boolean isEmpty = notes.isEmpty();
        binding.rvNotes.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.layoutEmpty.getRoot().setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        if (isEmpty) {
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_edit);
            binding.layoutEmpty.tvEmptyTitle.setText(R.string.empty_notes);
            binding.layoutEmpty.tvEmptyMessage.setText(R.string.add_your_first_note);
            binding.layoutEmpty.btnEmptyAction.setText(R.string.new_note);
            binding.layoutEmpty.btnEmptyAction.setVisibility(View.VISIBLE);
            binding.layoutEmpty.btnEmptyAction.setOnClickListener(v -> openNewNote());
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_notes, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_sort_date) {
            currentSort = DatabaseHelper.SORT_NOTE_DATE;
            updateUI();
            Toast.makeText(this, getString(R.string.sort_applied, getString(R.string.action_sort_date)), Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_sort_title) {
            currentSort = DatabaseHelper.SORT_NOTE_TITLE;
            updateUI();
            Toast.makeText(this, getString(R.string.sort_applied, getString(R.string.action_sort_title)), Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_toggle_layout) {
            isGridMode = !isGridMode;
            applyLayoutManager();
            Toast.makeText(this, isGridMode ? R.string.msg_switched_grid : R.string.msg_switched_list, Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (contextNote != null) {
            getMenuInflater().inflate(R.menu.menu_context_note, menu);
            menu.setHeaderTitle(contextNote.getTitle());
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (contextNote == null) {
            return super.onContextItemSelected(item);
        }
        Note selected = contextNote;
        contextNote = null;

        int id = item.getItemId();
        if (id == R.id.ctx_note_edit) {
            ModuleActions.openEditNote(this, selected.getId());
            return true;
        } else if (id == R.id.ctx_note_delete) {
            ModuleActions.confirmDeleteNote(this, selected.getId(), this::updateUI);
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
