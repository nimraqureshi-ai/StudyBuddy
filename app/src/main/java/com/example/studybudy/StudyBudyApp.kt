package com.example.studybudy

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.example.studybudy.repository.CourseRepository
import com.example.studybudy.repository.GroupRepository
import com.example.studybudy.repository.NoteRepository
import com.example.studybudy.repository.TaskRepository

class StudyBudyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences("studybudy_prefs", Context.MODE_PRIVATE)
        val isDarkMode = prefs.getBoolean("dark_mode", false)
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        CourseRepository.init(this)
        TaskRepository.init(this)
        NoteRepository.init(this)
        GroupRepository.init(this)
    }
}
