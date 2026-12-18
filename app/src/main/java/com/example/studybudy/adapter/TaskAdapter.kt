package com.example.studybudy.adapter

import android.content.res.ColorStateList
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.studybudy.R
import com.example.studybudy.databinding.ItemTaskBinding
import com.example.studybudy.model.Priority
import com.example.studybudy.model.Task
import com.example.studybudy.repository.CourseRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TaskAdapter(
    private var tasks: List<Task>,
    private val onTaskChecked: (Task, Boolean) -> Unit,
    private val onItemClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    fun updateData(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(tasks[position])
    }

    override fun getItemCount() = tasks.size

    inner class TaskViewHolder(private val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(task: Task) {
            val ctx = binding.root.context
            binding.tvTaskTitle.text = task.title
            binding.cbDone.setOnCheckedChangeListener(null)
            binding.cbDone.isChecked = task.isDone

            if (task.isDone) {
                binding.tvTaskTitle.paintFlags = binding.tvTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvTaskTitle.alpha = 0.6f
            } else {
                binding.tvTaskTitle.paintFlags = binding.tvTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvTaskTitle.alpha = 1.0f
            }

            val course = CourseRepository.getById(task.courseId)
            binding.tvCourseName.text = course?.name ?: ctx.getString(R.string.no_course)
            binding.tvDueDate.text = dateFormat.format(Date(task.dueDate))

            val priorityColor = when (task.priority) {
                Priority.LOW -> 0xFF4CAF50.toInt()
                Priority.MEDIUM -> 0xFFFFC107.toInt()
                Priority.HIGH -> 0xFFF44336.toInt()
            }
            binding.viewPriority.backgroundTintList = ColorStateList.valueOf(priorityColor)

            binding.cbDone.setOnCheckedChangeListener { _, isChecked ->
                onTaskChecked(task, isChecked)
            }

            binding.root.setOnClickListener { onItemClick(task) }
        }
    }
}
