package com.example.studybudy

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.studybudy.databinding.ActivityCreateGroupBinding
import com.example.studybudy.model.Group
import com.example.studybudy.repository.GroupRepository
import java.util.UUID

class CreateGroupActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreateGroupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateGroupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnCreate.setOnClickListener {
            val name = binding.etGroupName.text.toString()
            val description = binding.etDescription.text.toString()
            val isPrivate = binding.switchPrivacy.isChecked

            if (name.isNotEmpty()) {
                val newGroup = Group(UUID.randomUUID().toString(), name, description, 1, isPrivate, true)
                GroupRepository.add(newGroup)
                finish()
            } else {
                binding.tilGroupName.error = getString(R.string.error_empty_field)
            }
        }
    }
}
