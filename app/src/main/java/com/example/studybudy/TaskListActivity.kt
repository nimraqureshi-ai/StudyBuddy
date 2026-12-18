package com.example.studybudy

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studybudy.adapter.TaskAdapter
import com.example.studybudy.databinding.ActivityTaskListBinding
import com.example.studybudy.model.Task
import com.example.studybudy.repository.CourseRepository
import com.example.studybudy.repository.TaskRepository

class TaskListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTaskListBinding
    private lateinit var adapter: TaskAdapter
    private var courseFilterId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        courseFilterId = intent.getStringExtra("COURSE_ID")
        setupToolbar()
        setupRecyclerView()
        setupFilters()
        setupSearch()

        binding.fabAddTask.setOnClickListener {
            openAddTask()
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

    private fun openAddTask() {
        val intent = Intent(this, AddEditTaskActivity::class.java)
        courseFilterId?.let { intent.putExtra("COURSE_ID", it) }
        startActivity(intent)
    }

    private fun setupRecyclerView() {
        adapter = TaskAdapter(
            emptyList(),
            onTaskChecked = { task, isChecked ->
                task.isDone = isChecked
                TaskRepository.update(task)
                updateUI()
            },
            onItemClick = { task ->
                val intent = Intent(this, TaskDetailActivity::class.java)
                intent.putExtra("TASK_ID", task.id)
                startActivity(intent)
            }
        )
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter
    }

    private fun setupFilters() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, _ ->
            updateUI()
        }
    }

    private fun setupSearch() {
        binding.etSearch.doOnTextChanged { _, _, _, _ -> updateUI() }
    }

    private fun updateUI() {
        var tasks: List<Task> = courseFilterId?.let {
            TaskRepository.getByCourse(it)
        } ?: TaskRepository.getAll().toList()

        val searchText = binding.etSearch.text.toString()

        if (searchText.isNotEmpty()) {
            tasks = tasks.filter { it.title.contains(searchText, ignoreCase = true) }
        }

        when (binding.chipGroupFilter.checkedChipId) {
            R.id.chipPending -> tasks = tasks.filter { !it.isDone }
            R.id.chipDone -> tasks = tasks.filter { it.isDone }
            R.id.chipOverdue -> tasks = tasks.filter { !it.isDone && it.dueDate < System.currentTimeMillis() }
        }

        adapter.updateData(tasks)

        val isEmpty = tasks.isEmpty()
        binding.rvTasks.isVisible = !isEmpty
        binding.layoutEmpty.root.isVisible = isEmpty

        if (isEmpty) {
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_today)
            binding.layoutEmpty.tvEmptyTitle.text = getString(R.string.empty_tasks)
            binding.layoutEmpty.tvEmptyMessage.text = getString(R.string.add_your_first_task)
            binding.layoutEmpty.btnEmptyAction.text = getString(R.string.add_task)
            binding.layoutEmpty.btnEmptyAction.setOnClickListener {
                openAddTask()
            }
        }
    }
}
