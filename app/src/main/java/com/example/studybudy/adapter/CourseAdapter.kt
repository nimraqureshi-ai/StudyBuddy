package com.example.studybudy.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.studybudy.R
import com.example.studybudy.databinding.ItemCourseBinding
import com.example.studybudy.model.Course

class CourseAdapter(
    private var courses: List<Course>,
    private val onItemClick: (Course) -> Unit
) : RecyclerView.Adapter<CourseAdapter.CourseViewHolder>() {

    fun updateData(newCourses: List<Course>) {
        courses = newCourses
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val binding = ItemCourseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CourseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        holder.bind(courses[position])
    }

    override fun getItemCount() = courses.size

    inner class CourseViewHolder(private val binding: ItemCourseBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(course: Course) {
            val ctx = binding.root.context
            binding.tvCourseName.text = course.name
            binding.tvCourseCode.text = course.code
            binding.tvInstructor.text = course.instructor
            binding.tvCredits.text = ctx.resources.getQuantityString(
                R.plurals.credits_count,
                course.credits,
                course.credits
            )
            binding.pbCourseProgress.progress = course.progress
            binding.root.setOnClickListener { onItemClick(course) }
        }
    }
}
