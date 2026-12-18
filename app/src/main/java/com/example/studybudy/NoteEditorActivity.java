package com.example.studybudy;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ActivityNoteEditorBinding;
import com.example.studybudy.model.Course;
import com.example.studybudy.model.Note;
import com.example.studybudy.util.ModuleActions;
import com.example.studybudy.util.SimpleTextWatcher;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Create or edit a color-coded Note in SQLite, using ArrayAdapter + Spinner for Course selection.
 */
public class NoteEditorActivity extends AppCompatActivity {
    private static final String KEY_COLOR = "key_color";
    private static final int[] NOTE_COLORS = {
            0xFFA5B4FC,
            0xFF2DD4BF,
            0xFFFBBF24,
            0xFFF472B6,
            Color.WHITE
    };

    private ActivityNoteEditorBinding binding;
    private DatabaseHelper dbHelper;
    private String noteId;
    private int selectedColor = Color.WHITE;
    private List<Course> courseList = new ArrayList<>();
    private List<View> colorViews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNoteEditorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        noteId = getIntent().getStringExtra("NOTE_ID");

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.etNoteTitle.addTextChangedListener(new SimpleTextWatcher(text -> binding.etNoteTitle.setError(null)));
        setupCourseSpinner();
        setupColorPicker();

        if (savedInstanceState != null) {
            selectedColor = savedInstanceState.getInt(KEY_COLOR, Color.WHITE);
            highlightSelectedColor();
            if (noteId != null) {
                binding.toolbar.setTitle(R.string.edit_note);
            }
        } else if (noteId != null) {
            loadNoteData(noteId);
            binding.toolbar.setTitle(R.string.edit_note);
        } else {
            String preselectedCourseId = getIntent().getStringExtra("COURSE_ID");
            if (preselectedCourseId != null) {
                selectCourseInSpinner(preselectedCourseId);
            }
            highlightSelectedColor();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_COLOR, selectedColor);
    }

    private void setupCourseSpinner() {
        courseList = dbHelper.getAllCourses();
        List<String> labels = new ArrayList<>();
        labels.add(getString(R.string.no_course_selected));
        for (Course c : courseList) {
            labels.add(c.getName());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                labels
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerCourse.setAdapter(adapter);
    }

    private void selectCourseInSpinner(String courseId) {
        if (courseId == null || courseId.isEmpty()) {
            binding.spinnerCourse.setSelection(0);
            return;
        }
        for (int i = 0; i < courseList.size(); i++) {
            if (courseList.get(i).getId().equals(courseId)) {
                binding.spinnerCourse.setSelection(i + 1);
                return;
            }
        }
        binding.spinnerCourse.setSelection(0);
    }

    private void setupColorPicker() {
        colorViews = Arrays.asList(
                binding.color1,
                binding.color2,
                binding.color3,
                binding.color4,
                binding.color5
        );

        for (int i = 0; i < colorViews.size(); i++) {
            final int index = i;
            colorViews.get(i).setOnClickListener(v -> {
                selectedColor = NOTE_COLORS[index];
                highlightSelectedColor();
            });
        }
    }

    private void highlightSelectedColor() {
        if (colorViews == null) {
            return;
        }
        for (int i = 0; i < colorViews.size(); i++) {
            View v = colorViews.get(i);
            boolean isMatch = NOTE_COLORS[i] == selectedColor;
            float scale = isMatch ? 1.15f : 1.0f;
            v.animate().scaleX(scale).scaleY(scale).setDuration(120).start();
            v.setSelected(isMatch);
        }
    }

    private void loadNoteData(String id) {
        Note note = dbHelper.getNoteById(id);
        if (note == null) {
            return;
        }
        binding.etNoteTitle.setText(note.getTitle());
        binding.etNoteContent.setText(note.getContent());
        selectedColor = note.getColor();
        highlightSelectedColor();
        selectCourseInSpinner(note.getCourseId());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_note_editor, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_save) {
            saveNote();
            return true;
        } else if (id == R.id.action_delete) {
            if (noteId != null) {
                ModuleActions.confirmDeleteNote(this, noteId, this::finish);
            } else {
                finish();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void saveNote() {
        String title = binding.etNoteTitle.getText() != null ? binding.etNoteTitle.getText().toString().trim() : "";
        String content = binding.etNoteContent.getText() != null ? binding.etNoteContent.getText().toString().trim() : "";

        if (title.isEmpty()) {
            binding.etNoteTitle.setError(getString(R.string.error_empty_field));
            Toast.makeText(this, R.string.msg_validation_error, Toast.LENGTH_SHORT).show();
            return;
        }

        int pos = binding.spinnerCourse.getSelectedItemPosition();
        String courseId = (pos > 0 && pos - 1 < courseList.size()) ? courseList.get(pos - 1).getId() : null;

        if (noteId == null) {
            Note newNote = new Note(
                    UUID.randomUUID().toString(),
                    title,
                    content,
                    courseId,
                    System.currentTimeMillis(),
                    selectedColor
            );
            dbHelper.insertNote(newNote);
        } else {
            Note updatedNote = new Note(
                    noteId,
                    title,
                    content,
                    courseId,
                    System.currentTimeMillis(),
                    selectedColor
            );
            dbHelper.updateNote(updatedNote);
        }
        Toast.makeText(this, R.string.msg_note_saved, Toast.LENGTH_SHORT).show();
        finish();
    }
}
