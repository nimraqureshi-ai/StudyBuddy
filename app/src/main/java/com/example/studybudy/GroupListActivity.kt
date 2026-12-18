package com.example.studybudy

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studybudy.adapter.GroupAdapter
import com.example.studybudy.databinding.ActivityGroupListBinding
import com.example.studybudy.repository.GroupRepository

class GroupListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGroupListBinding
    private lateinit var adapter: GroupAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroupListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupToolbar()
        setupRecyclerView()

        binding.fabCreateGroup.setOnClickListener {
            startActivity(Intent(this, CreateGroupActivity::class.java))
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
        adapter = GroupAdapter(
            emptyList(),
            onJoinClick = { group ->
                GroupRepository.join(group.id)
                updateUI()
            },
            onItemClick = { group ->
                val intent = Intent(this, GroupDetailActivity::class.java)
                intent.putExtra("GROUP_ID", group.id)
                startActivity(intent)
            }
        )
        binding.rvGroups.layoutManager = LinearLayoutManager(this)
        binding.rvGroups.adapter = adapter
    }

    private fun updateUI() {
        val groups = GroupRepository.getAll()
        adapter.updateData(groups)

        val isEmpty = groups.isEmpty()
        binding.rvGroups.isVisible = !isEmpty
        binding.layoutEmpty.root.isVisible = isEmpty

        if (isEmpty) {
            binding.layoutEmpty.ivEmptyIllustration.setImageResource(android.R.drawable.ic_menu_share)
            binding.layoutEmpty.tvEmptyTitle.text = getString(R.string.empty_groups)
            binding.layoutEmpty.tvEmptyMessage.text = getString(R.string.create_first_group)
            binding.layoutEmpty.btnEmptyAction.text = getString(R.string.create_group)
            binding.layoutEmpty.btnEmptyAction.setOnClickListener {
                startActivity(Intent(this, CreateGroupActivity::class.java))
            }
        }
    }
}
