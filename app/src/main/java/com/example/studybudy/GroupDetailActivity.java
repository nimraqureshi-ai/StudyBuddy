package com.example.studybudy;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studybudy.database.DatabaseHelper;
import com.example.studybudy.databinding.ActivityGroupDetailBinding;
import com.example.studybudy.model.Group;
import com.google.android.material.tabs.TabLayout;

/**
 * Displays study group summary, Members/Shared Notes/Discussion tabs, and chat/leave actions.
 */
public class GroupDetailActivity extends AppCompatActivity {
    private ActivityGroupDetailBinding binding;
    private DatabaseHelper dbHelper;
    private String groupId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGroupDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = DatabaseHelper.getInstance(this);
        groupId = getIntent().getStringExtra("GROUP_ID");

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        loadData();
        updateTabContent(0);

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                updateTabContent(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        binding.btnChat.setOnClickListener(v -> {
            Intent intent = new Intent(this, GroupChatActivity.class);
            intent.putExtra("GROUP_ID", groupId);
            startActivity(intent);
        });

        binding.btnLeave.setOnClickListener(v -> {
            Group group = dbHelper.getGroupById(groupId);
            if (group != null) {
                boolean joinNow = !group.isJoined();
                dbHelper.setGroupJoined(groupId, joinNow);
                String msg = getString(joinNow ? R.string.msg_group_joined : R.string.msg_group_left, group.getName());
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            }
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        Group group = dbHelper.getGroupById(groupId);
        if (group == null) {
            finish();
            return;
        }
        binding.tvGroupName.setText(group.getName());
        binding.tvMemberCount.setText(getResources().getQuantityString(
                R.plurals.members_count,
                group.getMemberCount(),
                group.getMemberCount()
        ));
        binding.btnLeave.setText(group.isJoined() ? R.string.leave_group : R.string.join);
    }

    private void updateTabContent(int position) {
        switch (position) {
            case 0:
                binding.tvTabContent.setText(R.string.group_members_placeholder);
                break;
            case 1:
                binding.tvTabContent.setText(R.string.group_shared_notes_placeholder);
                break;
            case 2:
                binding.tvTabContent.setText(R.string.group_discussion_prompt);
                break;
            default:
                binding.tvTabContent.setText("");
                break;
        }
    }
}
