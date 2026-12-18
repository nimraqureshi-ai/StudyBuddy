package com.example.studybudy

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.studybudy.databinding.ActivityGroupDetailBinding
import com.example.studybudy.repository.GroupRepository
import com.google.android.material.tabs.TabLayout

class GroupDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGroupDetailBinding
    private var groupId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroupDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        groupId = intent.getStringExtra("GROUP_ID")
        setupToolbar()
        loadData()
        updateTabContent(0)

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                updateTabContent(tab?.position ?: 0)
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        binding.btnChat.setOnClickListener {
            val intent = Intent(this, GroupChatActivity::class.java)
            intent.putExtra("GROUP_ID", groupId)
            startActivity(intent)
        }

        binding.btnLeave.setOnClickListener {
            GroupRepository.leave(groupId ?: "")
            finish()
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun loadData() {
        val group = GroupRepository.getById(groupId ?: "") ?: return
        binding.tvGroupName.text = group.name
        binding.tvMemberCount.text = resources.getQuantityString(
            R.plurals.members_count,
            group.memberCount,
            group.memberCount
        )
    }

    private fun updateTabContent(position: Int) {
        binding.tvTabContent.text = when (position) {
            0 -> getString(R.string.group_members_placeholder)
            1 -> getString(R.string.group_shared_notes_placeholder)
            2 -> getString(R.string.group_discussion_prompt)
            else -> ""
        }
    }
}
