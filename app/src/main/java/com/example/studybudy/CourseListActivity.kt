package com.example.studybudy

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studybudy.adapter.CourseAdapter
import com.example.studybudy.databinding.ActivityCourseListBinding
import com.example.studybudy.repository.CourseRepository

class CourseListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCourseListBinding
    private lateinit var adapter: CourseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCourseListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupToolbar()
        setupRecyclerView()
        setupSearch()

        binding.fabAddCourse.setOnClickListener {
            startActivity(Intent(this, AddEditCourseActivity::class.java))
        }

        updateUI()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = CourseAdapter(emptyList()) { course ->
            val intent = Intent(this, CourseDetailActivity::class.java)
            intent.putExtra("COURSE_ID", course.id)
            startActivity(intent)
        }
        binding.rvCourses.layoutManager = LinearLayoutManager(this)
        binding.rvCourses.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.doOnTextChanged { text, _, _, _ ->
            val filtered = CourseRepository.getAll().filter {
                it.name.contains(text ?: "", ignoreCase = true) || 
                it.code.contains(text ?: "", ignoreCase = true)
            }
            adapter.updateData(filtered)
        }
    }

    private fun updateUI() {
        val courses = CourseRepository.getAll()
        adapter.updateData(courses)
        
        val isEmpty = courses.isEmpty()
        binding.rvCourses.isVisible = !isEmpty
        binding.layoutEmpty.root.isVisible = isEmpty
        
        if (isEmpty) {
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_search)
            binding.layoutEmpty.tvEmptyTitle.text = getString(R.string.empty_courses)
            binding.layoutEmpty.tvEmptyMessage.text = getString(R.string.add_your_first_course)
            binding.layoutEmpty.btnEmptyAction.text = getString(R.string.add_course)
            binding.layoutEmpty.btnEmptyAction.setOnClickListener {
                startActivity(Intent(this, AddEditCourseActivity::class.java))
            }
        }
    }
}
