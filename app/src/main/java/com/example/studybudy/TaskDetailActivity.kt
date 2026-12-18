package com.example.studybudy

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.studybudy.databinding.ActivityTaskDetailBinding
import com.example.studybudy.model.Priority
import com.example.studybudy.repository.CourseRepository
import com.example.studybudy.repository.TaskRepository
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TaskDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTaskDetailBinding
    private var taskId: String? = null
    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        taskId = intent.getStringExtra("TASK_ID")
        setupToolbar()
        loadData()

        binding.btnMarkDone.setOnClickListener {
            val task = TaskRepository.getAll().find { it.id == taskId } ?: return@setOnClickListener
            task.isDone = !task.isDone
            TaskRepository.update(task)
            loadData()
        }

        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, AddEditTaskActivity::class.java)
            intent.putExtra("TASK_ID", taskId)
            startActivity(intent)
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirmation()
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
        val task = TaskRepository.getAll().find { it.id == taskId } ?: return
        binding.tvTaskTitle.text = task.title
        binding.tvDescription.text = task.description

        val course = CourseRepository.getById(task.courseId)
        binding.tvCourseName.text = course?.name ?: getString(R.string.no_course)

        binding.tvDueDate.text = dateFormat.format(Date(task.dueDate))

        binding.tvPriority.text = task.priority.name
        val priorityColor = when (task.priority) {
            Priority.LOW -> 0xFF4CAF50.toInt()
            Priority.MEDIUM -> 0xFFFFC107.toInt()
            Priority.HIGH -> 0xFFF44336.toInt()
        }
        binding.tvPriority.setTextColor(priorityColor)

        binding.btnMarkDone.text = if (task.isDone) {
            getString(R.string.mark_pending)
        } else {
            getString(R.string.mark_done)
        }
    }

    private fun showDeleteConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_task)
            .setMessage(R.string.delete_task_confirm)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                TaskRepository.delete(taskId ?: "")
                finish()
            }
            .show()
    }
}
