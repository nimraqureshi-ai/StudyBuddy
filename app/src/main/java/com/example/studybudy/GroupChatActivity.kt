package com.example.studybudy

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studybudy.adapter.MessageAdapter
import com.example.studybudy.databinding.ActivityGroupChatBinding
import com.example.studybudy.model.Message
import com.example.studybudy.repository.GroupRepository
import java.util.UUID

class GroupChatActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGroupChatBinding
    private lateinit var adapter: MessageAdapter
    private var groupId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroupChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        groupId = intent.getStringExtra("GROUP_ID")
        setupToolbar()
        setupRecyclerView()

        binding.btnSend.setOnClickListener {
            sendMessage()
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        val messages = GroupRepository.getMessages(groupId ?: "")
        adapter = MessageAdapter(messages)
        binding.rvChat.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        binding.rvChat.adapter = adapter
    }

    private fun sendMessage() {
        val text = binding.etMessage.text.toString().trim()
        if (text.isNotEmpty()) {
            val newMessage = Message(
                UUID.randomUUID().toString(),
                getString(R.string.sender_you),
                text,
                System.currentTimeMillis(),
                true
            )
            GroupRepository.sendMessage(newMessage)
            binding.etMessage.text.clear()
            adapter.updateData(GroupRepository.getMessages(groupId ?: ""))
            binding.rvChat.scrollToPosition(adapter.itemCount - 1)
        }
    }
}
