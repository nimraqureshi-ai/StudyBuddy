package com.example.studybudy

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import com.example.studybudy.databinding.ActivityAddEditCourseBinding
import com.example.studybudy.model.Course
import com.example.studybudy.repository.CourseRepository
import java.util.UUID

class AddEditCourseActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddEditCourseBinding
    private var courseId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditCourseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        courseId = intent.getStringExtra("COURSE_ID")

        setupToolbar()
        setupDropdown()
        setupValidation()

        if (courseId != null) {
            loadCourseData(courseId!!)
            binding.toolbar.title = getString(R.string.edit_course)
        }

        binding.btnSave.setOnClickListener {
            if (validateForm()) {
                saveCourse()
            }
        }

        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupDropdown() {
        val credits = arrayOf("1", "2", "3", "4", "5")
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, credits)
        binding.acCredits.setAdapter(adapter)
    }

    private fun setupValidation() {
        binding.etCourseName.doOnTextChanged { _, _, _, _ -> binding.tilCourseName.error = null }
        binding.etCourseCode.doOnTextChanged { _, _, _, _ -> binding.tilCourseCode.error = null }
        binding.etInstructor.doOnTextChanged { _, _, _, _ -> binding.tilInstructor.error = null }
        binding.etSemester.doOnTextChanged { _, _, _, _ -> binding.tilSemester.error = null }
    }

    private fun loadCourseData(id: String) {
        val course = CourseRepository.getById(id) ?: return
        binding.etCourseName.setText(course.name)
        binding.etCourseCode.setText(course.code)
        binding.etInstructor.setText(course.instructor)
        binding.acCredits.setText(course.credits.toString(), false)
        binding.etSemester.setText(course.semester)
    }

    private fun validateForm(): Boolean {
        var isValid = true
        if (binding.etCourseName.text.isNullOrEmpty()) {
            binding.tilCourseName.error = getString(R.string.error_empty_field)
            isValid = false
        }
        if (binding.etCourseCode.text.isNullOrEmpty()) {
            binding.tilCourseCode.error = getString(R.string.error_empty_field)
            isValid = false
        }
        return isValid
    }

    private fun saveCourse() {
        val name = binding.etCourseName.text.toString()
        val code = binding.etCourseCode.text.toString()
        val instructor = binding.etInstructor.text.toString()
        val credits = binding.acCredits.text.toString().toIntOrNull() ?: 3
        val semester = binding.etSemester.text.toString()

        if (courseId == null) {
            val newCourse = Course(UUID.randomUUID().toString(), name, code, instructor, credits, semester)
            CourseRepository.add(newCourse)
        } else {
            val existingProgress = CourseRepository.getById(courseId!!)?.progress ?: 0
            val updatedCourse = Course(courseId!!, name, code, instructor, credits, semester, existingProgress)
            CourseRepository.update(updatedCourse)
        }
        finish()
    }
}
