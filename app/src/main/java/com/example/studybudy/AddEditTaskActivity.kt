package com.example.studybudy

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import com.example.studybudy.databinding.ActivityAddEditTaskBinding
import com.example.studybudy.model.Priority
import com.example.studybudy.model.Task
import com.example.studybudy.repository.CourseRepository
import com.example.studybudy.repository.TaskRepository
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AddEditTaskActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddEditTaskBinding
    private var taskId: String? = null
    private var selectedDueDate: Long = System.currentTimeMillis()
    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        taskId = intent.getStringExtra("TASK_ID")

        setupToolbar()
        setupCourseDropdown()
        setupDatePicker()
        setupValidation()

        if (taskId != null) {
            loadTaskData(taskId!!)
            binding.toolbar.title = getString(R.string.edit_task)
        } else {
            intent.getStringExtra("COURSE_ID")?.let { courseId ->
                CourseRepository.getById(courseId)?.let { course ->
                    binding.acCourse.setText(course.name, false)
                }
            }
            binding.etDueDate.setText(dateFormat.format(Date(selectedDueDate)))
            binding.cgPriority.check(R.id.chipMedium)
        }

        binding.btnSave.setOnClickListener {
            if (validateForm()) {
                saveTask()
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

    private fun setupDatePicker() {
        binding.etDueDate.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.due_date)
                .setSelection(selectedDueDate)
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                selectedDueDate = selection
                binding.etDueDate.setText(dateFormat.format(Date(selectedDueDate)))
            }
            datePicker.show(supportFragmentManager, "DATE_PICKER")
        }
    }

    private fun setupValidation() {
        binding.etTaskTitle.doOnTextChanged { _, _, _, _ -> binding.tilTaskTitle.error = null }
    }

    private fun loadTaskData(id: String) {
        val task = TaskRepository.getAll().find { it.id == id } ?: return
        binding.etTaskTitle.setText(task.title)
        binding.etDescription.setText(task.description)

        val course = CourseRepository.getById(task.courseId)
        binding.acCourse.setText(course?.name ?: "", false)

        selectedDueDate = task.dueDate
        binding.etDueDate.setText(dateFormat.format(Date(selectedDueDate)))

        when (task.priority) {
            Priority.LOW -> binding.cgPriority.check(R.id.chipLow)
            Priority.MEDIUM -> binding.cgPriority.check(R.id.chipMedium)
            Priority.HIGH -> binding.cgPriority.check(R.id.chipHigh)
        }

        binding.switchReminder.isChecked = task.hasReminder
    }

    private fun validateForm(): Boolean {
        var isValid = true
        if (binding.etTaskTitle.text.isNullOrEmpty()) {
            binding.tilTaskTitle.error = getString(R.string.error_empty_field)
            isValid = false
        }
        return isValid
    }

    private fun saveTask() {
        val title = binding.etTaskTitle.text.toString()
        val description = binding.etDescription.text.toString()

        val courseName = binding.acCourse.text.toString()
        val courseId = CourseRepository.getAll().find { it.name == courseName }?.id ?: ""

        val priority = when (binding.cgPriority.checkedChipId) {
            R.id.chipLow -> Priority.LOW
            R.id.chipHigh -> Priority.HIGH
            else -> Priority.MEDIUM
        }

        val hasReminder = binding.switchReminder.isChecked

        if (taskId == null) {
            val newTask = Task(UUID.randomUUID().toString(), title, description, courseId, selectedDueDate, priority, false, hasReminder)
            TaskRepository.add(newTask)
        } else {
            val existingIsDone = TaskRepository.getAll().find { it.id == taskId }?.isDone ?: false
            val updatedTask = Task(taskId!!, title, description, courseId, selectedDueDate, priority, existingIsDone, hasReminder)
            TaskRepository.update(updatedTask)
        }
        finish()
    }
}
