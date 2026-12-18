package com.example.studybudy

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studybudy.adapter.CourseAdapter
import com.example.studybudy.adapter.NoteAdapter
import com.example.studybudy.adapter.SearchSectionHeaderAdapter
import com.example.studybudy.adapter.TaskAdapter
import com.example.studybudy.databinding.ActivitySearchResultsBinding
import com.example.studybudy.repository.CourseRepository
import com.example.studybudy.repository.NoteRepository
import com.example.studybudy.repository.TaskRepository

class SearchResultsActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySearchResultsBinding
    private lateinit var courseHeaderAdapter: SearchSectionHeaderAdapter
    private lateinit var courseAdapter: CourseAdapter
    private lateinit var taskHeaderAdapter: SearchSectionHeaderAdapter
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var noteHeaderAdapter: SearchSectionHeaderAdapter
    private lateinit var noteAdapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchResultsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupToolbar()
        setupRecyclerView()
        setupSearch()

        updateSearch("")
    }

    override fun onResume() {
        super.onResume()
        updateSearch(binding.etSearch.text?.toString() ?: "")
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        courseHeaderAdapter = SearchSectionHeaderAdapter(
            titleRes = R.string.module_1,
            iconRes = R.drawable.ic_school,
            accentColorRes = R.color.accent_courses,
            softBgColorRes = R.color.soft_purple
        )
        courseAdapter = CourseAdapter(emptyList()) { course ->
            val intent = Intent(this, CourseDetailActivity::class.java)
            intent.putExtra("COURSE_ID", course.id)
            startActivity(intent)
        }

        taskHeaderAdapter = SearchSectionHeaderAdapter(
            titleRes = R.string.module_2,
            iconRes = R.drawable.ic_checklist,
            accentColorRes = R.color.accent_tasks,
            softBgColorRes = R.color.soft_blue
        )
        taskAdapter = TaskAdapter(emptyList(), { task, isChecked ->
            task.isDone = isChecked
            TaskRepository.update(task)
        }, { task ->
            val intent = Intent(this, TaskDetailActivity::class.java)
            intent.putExtra("TASK_ID", task.id)
            startActivity(intent)
        })

        noteHeaderAdapter = SearchSectionHeaderAdapter(
            titleRes = R.string.module_3,
            iconRes = R.drawable.ic_notes,
            accentColorRes = R.color.accent_notes,
            softBgColorRes = R.color.soft_yellow
        )
        noteAdapter = NoteAdapter(emptyList(), useListSpacing = true) { note ->
            val intent = Intent(this, NoteEditorActivity::class.java)
            intent.putExtra("NOTE_ID", note.id)
            startActivity(intent)
        }

        binding.rvSearchResults.layoutManager = LinearLayoutManager(this)
        binding.rvSearchResults.adapter = ConcatAdapter(
            courseHeaderAdapter,
            courseAdapter,
            taskHeaderAdapter,
            taskAdapter,
            noteHeaderAdapter,
            noteAdapter
        )
    }

    private fun setupSearch() {
        binding.etSearch.doOnTextChanged { text, _, _, _ ->
            updateSearch(text?.toString() ?: "")
        }
    }

    private fun updateSearch(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.isEmpty()) {
            courseHeaderAdapter.update(0, false)
            courseAdapter.updateData(emptyList())
            taskHeaderAdapter.update(0, false)
            taskAdapter.updateData(emptyList())
            noteHeaderAdapter.update(0, false)
            noteAdapter.updateData(emptyList())

            binding.rvSearchResults.isVisible = false
            binding.layoutEmpty.root.isVisible = true
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_search)
            binding.layoutEmpty.tvEmptyTitle.text = getString(R.string.search_prompt_title)
            binding.layoutEmpty.tvEmptyMessage.text = getString(R.string.search_prompt_desc)
            binding.layoutEmpty.tvEmptyMessage.isVisible = true
            binding.layoutEmpty.btnEmptyAction.isVisible = false
            return
        }

        val courses = CourseRepository.getAll().filter {
            it.name.contains(query, true) ||
                it.code.contains(query, true) ||
                it.instructor.contains(query, true)
        }
        val tasks = TaskRepository.getAll().filter {
            it.title.contains(query, true) ||
                it.description.contains(query, true)
        }
        val notes = NoteRepository.getAll().filter {
            it.title.contains(query, true) ||
                it.content.contains(query, true)
        }

        courseHeaderAdapter.update(courses.size, showDivider = false)
        courseAdapter.updateData(courses)

        taskHeaderAdapter.update(tasks.size, showDivider = courses.isNotEmpty())
        taskAdapter.updateData(tasks)

        noteHeaderAdapter.update(notes.size, showDivider = courses.isNotEmpty() || tasks.isNotEmpty())
        noteAdapter.updateData(notes)

        val isEmpty = courses.isEmpty() && tasks.isEmpty() && notes.isEmpty()
        binding.rvSearchResults.isVisible = !isEmpty
        binding.layoutEmpty.root.isVisible = isEmpty

        if (isEmpty) {
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_search)
            binding.layoutEmpty.tvEmptyTitle.text = getString(R.string.no_results, query)
            binding.layoutEmpty.tvEmptyMessage.isVisible = false
            binding.layoutEmpty.btnEmptyAction.isVisible = false
        }
    }
}
