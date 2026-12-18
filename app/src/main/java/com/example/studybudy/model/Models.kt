package com.example.studybudy.model

import java.util.Date

data class Course(
    val id: String,
    val name: String,
    val code: String,
    val instructor: String,
    val credits: Int,
    val semester: String,
    var progress: Int = 0
)

data class Task(
    val id: String,
    val title: String,
    val description: String,
    val courseId: String,
    val dueDate: Long,
    val priority: Priority,
    var isDone: Boolean = false,
    val hasReminder: Boolean = false
)

enum class Priority { LOW, MEDIUM, HIGH }

data class Note(
    val id: String,
    val title: String,
    val content: String,
    val courseId: String?,
    val date: Long,
    val color: Int
)

data class Group(
    val id: String,
    val name: String,
    val description: String,
    val memberCount: Int,
    val isPrivate: Boolean,
    var isJoined: Boolean = false
)

data class Message(
    val id: String,
    val senderName: String,
    val text: String,
    val timestamp: Long,
    val isMine: Boolean
)
