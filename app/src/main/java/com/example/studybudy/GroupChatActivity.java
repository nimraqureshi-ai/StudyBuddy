package com.example.studybudy;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studybudy.adapter.MessageAdapter;
import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ActivityGroupChatBinding;
import com.example.studybudy.model.Group;
import com.example.studybudy.model.Message;

import java.util.List;
import java.util.UUID;

/**
 * Group discussion chat screen backed by SQLite messages table.
 */
public class GroupChatActivity extends AppCompatActivity {
    private ActivityGroupChatBinding binding;
    private DatabaseHelper dbHelper;
    private MessageAdapter adapter;
    private String groupId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGroupChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        groupId = getIntent().getStringExtra("GROUP_ID");
        if (groupId == null) {
            groupId = "";
        }

        setupToolbar();
        setupRecyclerView();

        binding.btnSend.setOnClickListener(v -> sendMessage());
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        Group group = dbHelper.getGroupById(groupId);
        if (group != null) {
            binding.toolbar.setTitle(group.getName());
        }
    }

    private void setupRecyclerView() {
        List<Message> messages = dbHelper.getMessages(groupId);
        adapter = new MessageAdapter(messages);
        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        binding.rvChat.setLayoutManager(lm);
        binding.rvChat.setAdapter(adapter);
    }

    private void sendMessage() {
        String text = binding.etMessage.getText() != null ? binding.etMessage.getText().toString().trim() : "";
        if (text.isEmpty()) {
            Toast.makeText(this, R.string.msg_empty_message, Toast.LENGTH_SHORT).show();
            return;
        }
        Message newMessage = new Message(
                UUID.randomUUID().toString(),
                groupId,
                getString(R.string.sender_you),
                text,
                System.currentTimeMillis(),
                true
        );
        dbHelper.insertMessage(newMessage);
        binding.etMessage.getText().clear();
        List<Message> updated = dbHelper.getMessages(groupId);
        adapter.updateData(updated);
        if (!updated.isEmpty()) {
            binding.rvChat.scrollToPosition(updated.size() - 1);
        }
    }
}
