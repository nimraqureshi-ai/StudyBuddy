package com.example.studybudy.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.studybudy.model.*
import org.json.JSONArray
import org.json.JSONObject

private const val REPO_PREFS_NAME = "studybudy_data"

object CourseRepository {
    private const val KEY_COURSES = "courses_json"
    private val courses = mutableListOf<Course>()
    private var prefs: SharedPreferences? = null

    init {
        seedDefaults()
    }

    fun init(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(REPO_PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        if (sp.contains(KEY_COURSES)) {
            loadFromPrefs(sp)
        } else {
            courses.clear()
            seedDefaults()
            save()
        }
    }

    private fun seedDefaults() {
        courses.add(Course("1", "Mobile Development", "CS401", "Dr. Smith", 3, "Fall 2024", 60))
        courses.add(Course("2", "Database Systems", "CS302", "Prof. Jones", 4, "Fall 2024", 40))
    }

    private fun loadFromPrefs(sp: SharedPreferences) {
        courses.clear()
        val raw = sp.getString(KEY_COURSES, null) ?: return
        runCatching {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                courses.add(
                    Course(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        code = obj.getString("code"),
                        instructor = obj.optString("instructor", ""),
                        credits = obj.optInt("credits", 3),
                        semester = obj.optString("semester", ""),
                        progress = obj.optInt("progress", 0)
                    )
                )
            }
        }
    }

    private fun save() {
        val sp = prefs ?: return
        val array = JSONArray()
        for (c in courses) {
            array.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("code", c.code)
                    put("instructor", c.instructor)
                    put("credits", c.credits)
                    put("semester", c.semester)
                    put("progress", c.progress)
                }
            )
        }
        sp.edit().putString(KEY_COURSES, array.toString()).apply()
    }

    fun getAll() = courses
    fun getById(id: String) = courses.find { it.id == id }
    fun add(course: Course): Boolean {
        val added = courses.add(course)
        if (added) save()
        return added
    }
    fun update(course: Course) {
        val index = courses.indexOfFirst { it.id == course.id }
        if (index != -1) {
            courses[index] = course
            save()
        }
    }
    fun delete(id: String): Boolean {
        val removed = courses.removeIf { it.id == id }
        if (removed) save()
        return removed
    }
}

object TaskRepository {
    private const val KEY_TASKS = "tasks_json"
    private val tasks = mutableListOf<Task>()
    private var prefs: SharedPreferences? = null

    init {
        seedDefaults()
    }

    fun init(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(REPO_PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        if (sp.contains(KEY_TASKS)) {
            loadFromPrefs(sp)
        } else {
            tasks.clear()
            seedDefaults()
            save()
        }
    }

    private fun seedDefaults() {
        tasks.add(Task("1", "Submit Project Proposal", "Draft the initial proposal", "1", System.currentTimeMillis() + 86400000, Priority.HIGH))
        tasks.add(Task("2", "Read Chapter 5", "Database normalization", "2", System.currentTimeMillis() - 86400000, Priority.MEDIUM, isDone = true))
    }

    private fun loadFromPrefs(sp: SharedPreferences) {
        tasks.clear()
        val raw = sp.getString(KEY_TASKS, null) ?: return
        runCatching {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val priority = runCatching { Priority.valueOf(obj.optString("priority", "MEDIUM")) }
                    .getOrDefault(Priority.MEDIUM)
                tasks.add(
                    Task(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        description = obj.optString("description", ""),
                        courseId = obj.optString("courseId", ""),
                        dueDate = obj.optLong("dueDate", System.currentTimeMillis()),
                        priority = priority,
                        isDone = obj.optBoolean("isDone", false),
                        hasReminder = obj.optBoolean("hasReminder", false)
                    )
                )
            }
        }
    }

    private fun save() {
        val sp = prefs ?: return
        val array = JSONArray()
        for (t in tasks) {
            array.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("description", t.description)
                    put("courseId", t.courseId)
                    put("dueDate", t.dueDate)
                    put("priority", t.priority.name)
                    put("isDone", t.isDone)
                    put("hasReminder", t.hasReminder)
                }
            )
        }
        sp.edit().putString(KEY_TASKS, array.toString()).apply()
    }

    fun getAll() = tasks
    fun getByCourse(courseId: String) = tasks.filter { it.courseId == courseId }
    fun add(task: Task): Boolean {
        val added = tasks.add(task)
        if (added) save()
        return added
    }
    fun update(task: Task) {
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index != -1) {
            tasks[index] = task
            save()
        }
    }
    fun delete(id: String): Boolean {
        val removed = tasks.removeIf { it.id == id }
        if (removed) save()
        return removed
    }
}

object NoteRepository {
    private const val KEY_NOTES = "notes_json"
    private val notes = mutableListOf<Note>()
    private var prefs: SharedPreferences? = null

    init {
        seedDefaults()
    }

    fun init(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(REPO_PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        if (sp.contains(KEY_NOTES)) {
            loadFromPrefs(sp)
        } else {
            notes.clear()
            seedDefaults()
            save()
        }
    }

    private fun seedDefaults() {
        notes.add(Note("1", "Kotlin Basics", "Variables, functions, and classes...", "1", System.currentTimeMillis(), 0xFF4F46E5.toInt()))
        notes.add(Note("2", "SQL Joins", "Inner join, outer join explained", "2", System.currentTimeMillis(), 0xFFD97706.toInt()))
    }

    private fun loadFromPrefs(sp: SharedPreferences) {
        notes.clear()
        val raw = sp.getString(KEY_NOTES, null) ?: return
        runCatching {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val courseId = if (obj.isNull("courseId")) null else obj.optString("courseId").takeIf { it.isNotEmpty() }
                notes.add(
                    Note(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        content = obj.optString("content", ""),
                        courseId = courseId,
                        date = obj.optLong("date", System.currentTimeMillis()),
                        color = obj.optInt("color", 0xFFFFFFFF.toInt())
                    )
                )
            }
        }
    }

    private fun save() {
        val sp = prefs ?: return
        val array = JSONArray()
        for (n in notes) {
            array.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("title", n.title)
                    put("content", n.content)
                    if (n.courseId != null) put("courseId", n.courseId) else put("courseId", JSONObject.NULL)
                    put("date", n.date)
                    put("color", n.color)
                }
            )
        }
        sp.edit().putString(KEY_NOTES, array.toString()).apply()
    }

    fun getAll() = notes
    fun getByCourse(courseId: String) = notes.filter { it.courseId == courseId }
    fun add(note: Note): Boolean {
        val added = notes.add(note)
        if (added) save()
        return added
    }
    fun update(note: Note) {
        val index = notes.indexOfFirst { it.id == note.id }
        if (index != -1) {
            notes[index] = note
            save()
        }
    }
    fun delete(id: String): Boolean {
        val removed = notes.removeIf { it.id == id }
        if (removed) save()
        return removed
    }
}

object GroupRepository {
    private const val KEY_GROUPS = "groups_json"
    private const val KEY_MESSAGES = "messages_json"
    private val groups = mutableListOf<Group>()
    val messages = mutableListOf<Message>()
    private var prefs: SharedPreferences? = null

    init {
        seedDefaultGroups()
        seedDefaultMessages()
    }

    fun init(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(REPO_PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        if (sp.contains(KEY_GROUPS)) {
            loadGroupsFromPrefs(sp)
        } else {
            groups.clear()
            seedDefaultGroups()
            saveGroups()
        }
        if (sp.contains(KEY_MESSAGES)) {
            loadMessagesFromPrefs(sp)
        } else {
            messages.clear()
            seedDefaultMessages()
            saveMessages()
        }
    }

    private fun seedDefaultGroups() {
        groups.add(Group("1", "Android Study Group", "Discussing advanced UI patterns", 12, false, true))
        groups.add(Group("2", "Exam Prep 2024", "Preparing for final exams", 45, true, false))
    }

    private fun seedDefaultMessages() {
        messages.add(Message("1", "Alice", "Hey everyone!", System.currentTimeMillis() - 3600000, false))
        messages.add(Message("2", "You", "Hello! Ready for the session?", System.currentTimeMillis(), true))
    }

    private fun loadGroupsFromPrefs(sp: SharedPreferences) {
        groups.clear()
        val raw = sp.getString(KEY_GROUPS, null) ?: return
        runCatching {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                groups.add(
                    Group(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        description = obj.optString("description", ""),
                        memberCount = obj.optInt("memberCount", 1),
                        isPrivate = obj.optBoolean("isPrivate", false),
                        isJoined = obj.optBoolean("isJoined", false)
                    )
                )
            }
        }
    }

    private fun loadMessagesFromPrefs(sp: SharedPreferences) {
        messages.clear()
        val raw = sp.getString(KEY_MESSAGES, null) ?: return
        runCatching {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                messages.add(
                    Message(
                        id = obj.getString("id"),
                        senderName = obj.getString("senderName"),
                        text = obj.getString("text"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        isMine = obj.optBoolean("isMine", false)
                    )
                )
            }
        }
    }

    private fun saveGroups() {
        val sp = prefs ?: return
        val array = JSONArray()
        for (g in groups) {
            array.put(
                JSONObject().apply {
                    put("id", g.id)
                    put("name", g.name)
                    put("description", g.description)
                    put("memberCount", g.memberCount)
                    put("isPrivate", g.isPrivate)
                    put("isJoined", g.isJoined)
                }
            )
        }
        sp.edit().putString(KEY_GROUPS, array.toString()).apply()
    }

    private fun saveMessages() {
        val sp = prefs ?: return
        val array = JSONArray()
        for (m in messages) {
            array.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("senderName", m.senderName)
                    put("text", m.text)
                    put("timestamp", m.timestamp)
                    put("isMine", m.isMine)
                }
            )
        }
        sp.edit().putString(KEY_MESSAGES, array.toString()).apply()
    }

    fun getAll() = groups
    fun getById(id: String) = groups.find { it.id == id }
    fun add(group: Group): Boolean {
        val added = groups.add(group)
        if (added) saveGroups()
        return added
    }
    fun join(id: String) {
        getById(id)?.let {
            it.isJoined = true
            saveGroups()
        }
    }
    fun leave(id: String) {
        getById(id)?.let {
            it.isJoined = false
            saveGroups()
        }
    }

    fun getMessages(groupId: String) = messages
    fun sendMessage(message: Message): Boolean {
        val added = messages.add(message)
        if (added) saveMessages()
        return added
    }
}
