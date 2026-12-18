package com.example.studybudy

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.studybudy.adapter.NoteAdapter
import com.example.studybudy.databinding.ActivityNoteListBinding
import com.example.studybudy.repository.CourseRepository
import com.example.studybudy.repository.NoteRepository

class NoteListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNoteListBinding
    private lateinit var adapter: NoteAdapter
    private var courseFilterId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        courseFilterId = intent.getStringExtra("COURSE_ID")
        setupToolbar()
        setupRecyclerView()
        setupSearch()

        binding.fabAddNote.setOnClickListener {
            openNewNote()
        }

        updateUI()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
        courseFilterId?.let { id ->
            CourseRepository.getById(id)?.let { course ->
                binding.toolbar.subtitle = course.name
            }
        }
    }

    private fun openNewNote() {
        val intent = Intent(this, NoteEditorActivity::class.java)
        courseFilterId?.let { intent.putExtra("COURSE_ID", it) }
        startActivity(intent)
    }

    private fun setupRecyclerView() {
        adapter = NoteAdapter(emptyList()) { note ->
            val intent = Intent(this, NoteEditorActivity::class.java)
            intent.putExtra("NOTE_ID", note.id)
            startActivity(intent)
        }
        binding.rvNotes.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.rvNotes.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.doOnTextChanged { _, _, _, _ ->
            updateUI()
        }
    }

    private fun updateUI() {
        val searchText = binding.etSearch.text?.toString() ?: ""
        var notes = courseFilterId?.let {
            NoteRepository.getByCourse(it)
        } ?: NoteRepository.getAll()

        if (searchText.isNotEmpty()) {
            notes = notes.filter {
                it.title.contains(searchText, ignoreCase = true) ||
                    it.content.contains(searchText, ignoreCase = true)
            }
        }

        adapter.updateData(notes)

        val isEmpty = notes.isEmpty()
        binding.rvNotes.isVisible = !isEmpty
        binding.layoutEmpty.root.isVisible = isEmpty

        if (isEmpty) {
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_edit)
            binding.layoutEmpty.tvEmptyTitle.text = getString(R.string.empty_notes)
            binding.layoutEmpty.tvEmptyMessage.text = getString(R.string.add_your_first_note)
            binding.layoutEmpty.btnEmptyAction.text = getString(R.string.new_note)
            binding.layoutEmpty.btnEmptyAction.setOnClickListener {
                openNewNote()
            }
        }
    }
}
