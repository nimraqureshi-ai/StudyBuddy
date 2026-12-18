package com.example.studybudy

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.studybudy.databinding.ActivityDashboardBinding
import com.example.studybudy.repository.CourseRepository
import com.example.studybudy.repository.GroupRepository
import com.example.studybudy.repository.NoteRepository
import com.example.studybudy.repository.TaskRepository
import com.example.studybudy.util.UserProfileStore

class DashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setupNavigation()
        updateProfileHeader()
        updateBadges()
    }

    override fun onResume() {
        super.onResume()
        updateProfileHeader()
        updateBadges()
    }

    private fun setupNavigation() {
        // Statistics cards open the respective module lists
        binding.statCardCourses.setOnClickListener {
            startActivity(Intent(this, CourseListActivity::class.java))
        }
        binding.statCardTasks.setOnClickListener {
            startActivity(Intent(this, TaskListActivity::class.java))
        }
        binding.statCardNotes.setOnClickListener {
            startActivity(Intent(this, NoteListActivity::class.java))
        }
        binding.statCardGroups.setOnClickListener {
            startActivity(Intent(this, GroupListActivity::class.java))
        }

        // Quick Action cards jump directly to each module's Add form
        binding.cardCourses.setOnClickListener {
            startActivity(Intent(this, AddEditCourseActivity::class.java))
        }
        binding.cardTasks.setOnClickListener {
            startActivity(Intent(this, AddEditTaskActivity::class.java))
        }
        binding.cardNotes.setOnClickListener {
            startActivity(Intent(this, NoteEditorActivity::class.java))
        }
        binding.cardGroups.setOnClickListener {
            startActivity(Intent(this, CreateGroupActivity::class.java))
        }

        binding.btnSearch.setOnClickListener {
            startActivity(Intent(this, SearchResultsActivity::class.java))
        }
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun updateProfileHeader() {
        val profile = UserProfileStore.load(this)
        binding.tvGreeting.text = getString(R.string.hello_user, profile.firstName)
        binding.tvProfileInitials.text = profile.initials
    }

    private fun updateBadges() {
        val courseCount = CourseRepository.getAll().size
        binding.tvCourseCount.text = courseCount.toString()
        binding.tvCourseBadge.text = resources.getQuantityString(R.plurals.courses_count, courseCount, courseCount)

        val pendingTasks = TaskRepository.getAll().count { !it.isDone }
        binding.tvPendingTasksCount.text = pendingTasks.toString()
        binding.tvTaskBadge.text = getString(R.string.pending_tasks, pendingTasks)

        val noteCount = NoteRepository.getAll().size
        binding.tvTotalNotesCount.text = noteCount.toString()
        binding.tvNoteBadge.text = resources.getQuantityString(R.plurals.notes_count, noteCount, noteCount)

        val groupCount = GroupRepository.getAll().count { it.isJoined }
        binding.tvJoinedGroupsCount.text = groupCount.toString()
        binding.tvGroupBadge.text = getString(R.string.groups_joined_count, groupCount)
    }
}
