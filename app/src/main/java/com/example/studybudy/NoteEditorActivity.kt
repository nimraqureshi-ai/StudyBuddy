package com.example.studybudy

import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.studybudy.databinding.ActivityNoteEditorBinding
import com.example.studybudy.model.Note
import com.example.studybudy.repository.CourseRepository
import com.example.studybudy.repository.NoteRepository
import java.util.UUID

class NoteEditorActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNoteEditorBinding
    private var noteId: String? = null
    private var selectedColor: Int = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        noteId = intent.getStringExtra("NOTE_ID")
        setupToolbar()
        setupCourseDropdown()
        setupColorPicker()

        if (noteId != null) {
            loadNoteData(noteId!!)
            binding.toolbar.title = getString(R.string.edit_note)
        } else {
            intent.getStringExtra("COURSE_ID")?.let { courseId ->
                CourseRepository.getById(courseId)?.let { course ->
                    binding.acCourse.setText(course.name, false)
                }
            }
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupCourseDropdown() {
        val courses = CourseRepository.getAll()
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, courses.map { it.name })
        binding.acCourse.setAdapter(adapter)
    }

    private fun setupColorPicker() {
        val colors = listOf(0xFFA5B4FC.toInt(), 0xFF2DD4BF.toInt(), 0xFFFBBF24.toInt(), 0xFFF472B6.toInt(), Color.WHITE)
        val colorViews = listOf(binding.color1, binding.color2, binding.color3, binding.color4, binding.color5)

        colorViews.forEachIndexed { index, view ->
            view.setOnClickListener {
                selectedColor = colors[index]
                colorViews.forEachIndexed { i, v ->
                    val scale = if (i == index) 1.15f else 1.0f
                    v.animate().scaleX(scale).scaleY(scale).setDuration(120).start()
                    v.isSelected = (i == index)
                }
            }
        }
    }

    private fun loadNoteData(id: String) {
        val note = NoteRepository.getAll().find { it.id == id } ?: return
        binding.etNoteTitle.setText(note.title)
        binding.etNoteContent.setText(note.content)
        selectedColor = note.color

        val course = CourseRepository.getById(note.courseId ?: "")
        binding.acCourse.setText(course?.name ?: "", false)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_note_editor, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_save -> {
                saveNote()
                true
            }
            R.id.action_delete -> {
                noteId?.let { NoteRepository.delete(it) }
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun saveNote() {
        val title = binding.etNoteTitle.text.toString()
        val content = binding.etNoteContent.text.toString()
        val courseName = binding.acCourse.text.toString()
        val courseId = CourseRepository.getAll().find { it.name == courseName }?.id

        if (noteId == null) {
            val newNote = Note(UUID.randomUUID().toString(), title, content, courseId, System.currentTimeMillis(), selectedColor)
            NoteRepository.add(newNote)
        } else {
            val updatedNote = Note(noteId!!, title, content, courseId, System.currentTimeMillis(), selectedColor)
            NoteRepository.update(updatedNote)
        }
        finish()
    }
}
