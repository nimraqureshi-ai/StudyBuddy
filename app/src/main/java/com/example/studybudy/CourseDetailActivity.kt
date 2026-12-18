package com.example.studybudy

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.studybudy.databinding.ActivityCourseDetailBinding
import com.example.studybudy.repository.CourseRepository
import com.example.studybudy.repository.NoteRepository
import com.example.studybudy.repository.TaskRepository
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class CourseDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCourseDetailBinding
    private var courseId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCourseDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        courseId = intent.getStringExtra("COURSE_ID")
        setupToolbar()
        loadData()

        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, AddEditCourseActivity::class.java)
            intent.putExtra("COURSE_ID", courseId)
            startActivity(intent)
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }

        binding.btnViewTasks.setOnClickListener {
            val intent = Intent(this, TaskListActivity::class.java)
            intent.putExtra("COURSE_ID", courseId)
            startActivity(intent)
        }

        binding.btnViewNotes.setOnClickListener {
            val intent = Intent(this, NoteListActivity::class.java)
            intent.putExtra("COURSE_ID", courseId)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun loadData() {
        val course = CourseRepository.getById(courseId ?: "") ?: return
        binding.tvCourseName.text = course.name
        binding.tvCourseCode.text = course.code
        binding.tvInstructor.text = course.instructor
        binding.tvCreditsVal.text = course.credits.toString()

        binding.tvTasksCount.text = TaskRepository.getByCourse(course.id).size.toString()
        binding.tvNotesCount.text = NoteRepository.getByCourse(course.id).size.toString()
    }

    private fun showDeleteConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_course)
            .setMessage(R.string.delete_course_confirm)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                CourseRepository.delete(courseId ?: "")
                finish()
            }
            .show()
    }
}
