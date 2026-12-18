package com.example.studybudy.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.studybudy.model.Course;
import com.example.studybudy.model.Group;
import com.example.studybudy.model.Message;
import com.example.studybudy.model.Note;
import com.example.studybudy.model.Priority;
import com.example.studybudy.model.Task;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLiteOpenHelper managing StudyBudy tables (courses, tasks, notes, study_groups, messages),
 * first-run sample data seeding, CRUD operations, search queries, sorting, and task filters.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "studybudy.db";
    public static final int DATABASE_VERSION = 1;

    // Table names
    public static final String TABLE_COURSES = "courses";
    public static final String TABLE_TASKS = "tasks";
    public static final String TABLE_NOTES = "notes";
    public static final String TABLE_GROUPS = "study_groups";
    public static final String TABLE_MESSAGES = "messages";

    // Filter & sort constants
    public static final String FILTER_ALL = "ALL";
    public static final String FILTER_PENDING = "PENDING";
    public static final String FILTER_COMPLETED = "COMPLETED";
    public static final String FILTER_OVERDUE = "OVERDUE";

    public static final String SORT_DEFAULT = "DEFAULT";
    public static final String SORT_COURSE_NAME = "NAME_ASC";
    public static final String SORT_COURSE_CODE = "CODE_ASC";
    public static final String SORT_TASK_DUE_DATE = "DUE_ASC";
    public static final String SORT_TASK_PRIORITY = "PRIORITY_DESC";
    public static final String SORT_NOTE_DATE = "DATE_DESC";
    public static final String SORT_NOTE_TITLE = "TITLE_ASC";
    public static final String SORT_GROUP_NAME = "NAME_ASC";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + TABLE_COURSES + " ("
                        + "id TEXT PRIMARY KEY, "
                        + "name TEXT NOT NULL, "
                        + "code TEXT NOT NULL, "
                        + "instructor TEXT, "
                        + "credits INTEGER DEFAULT 3, "
                        + "semester TEXT, "
                        + "progress INTEGER DEFAULT 0)"
        );

        db.execSQL(
                "CREATE TABLE " + TABLE_TASKS + " ("
                        + "id TEXT PRIMARY KEY, "
                        + "title TEXT NOT NULL, "
                        + "description TEXT, "
                        + "course_id TEXT, "
                        + "due_date INTEGER NOT NULL, "
                        + "priority TEXT NOT NULL, "
                        + "is_done INTEGER DEFAULT 0, "
                        + "has_reminder INTEGER DEFAULT 0)"
        );

        db.execSQL(
                "CREATE TABLE " + TABLE_NOTES + " ("
                        + "id TEXT PRIMARY KEY, "
                        + "title TEXT NOT NULL, "
                        + "content TEXT, "
                        + "course_id TEXT, "
                        + "date INTEGER NOT NULL, "
                        + "color INTEGER NOT NULL)"
        );

        db.execSQL(
                "CREATE TABLE " + TABLE_GROUPS + " ("
                        + "id TEXT PRIMARY KEY, "
                        + "name TEXT NOT NULL, "
                        + "description TEXT, "
                        + "member_count INTEGER DEFAULT 1, "
                        + "is_private INTEGER DEFAULT 0, "
                        + "is_joined INTEGER DEFAULT 0)"
        );

        db.execSQL(
                "CREATE TABLE " + TABLE_MESSAGES + " ("
                        + "id TEXT PRIMARY KEY, "
                        + "group_id TEXT NOT NULL, "
                        + "sender_name TEXT NOT NULL, "
                        + "text TEXT NOT NULL, "
                        + "timestamp INTEGER NOT NULL, "
                        + "is_mine INTEGER DEFAULT 0)"
        );

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MESSAGES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GROUPS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COURSES);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        long oneDayMs = 86400000L;

        insertCourseRow(db, new Course("1", "Mobile Development", "CS401", "Dr. Smith", 3, "Fall 2024", 60));
        insertCourseRow(db, new Course("2", "Database Systems", "CS302", "Prof. Jones", 4, "Fall 2024", 40));

        insertTaskRow(db, new Task("1", "Submit Project Proposal", "Draft the initial proposal", "1", now + oneDayMs, Priority.HIGH, false, false));
        insertTaskRow(db, new Task("2", "Read Chapter 5", "Database normalization", "2", now - oneDayMs, Priority.MEDIUM, true, false));

        insertNoteRow(db, new Note("1", "Kotlin Basics", "Variables, functions, and classes...", "1", now, 0xFF4F46E5));
        insertNoteRow(db, new Note("2", "SQL Joins", "Inner join, outer join explained", "2", now, 0xFFD97706));

        insertGroupRow(db, new Group("1", "Android Study Group", "Discussing advanced UI patterns", 12, false, true));
        insertGroupRow(db, new Group("2", "Exam Prep 2024", "Preparing for final exams", 45, true, false));

        insertMessageRow(db, new Message("1", "1", "Alice", "Hey everyone!", now - 3600000L, false));
        insertMessageRow(db, new Message("2", "1", "You", "Hello! Ready for the session?", now, true));
    }

    // ==================== COURSES CRUD & QUERIES ====================

    private void insertCourseRow(SQLiteDatabase db, Course course) {
        db.insert(TABLE_COURSES, null, toCourseValues(course));
    }

    private ContentValues toCourseValues(Course course) {
        ContentValues cv = new ContentValues();
        cv.put("id", course.getId());
        cv.put("name", course.getName());
        cv.put("code", course.getCode());
        cv.put("instructor", course.getInstructor());
        cv.put("credits", course.getCredits());
        cv.put("semester", course.getSemester());
        cv.put("progress", course.getProgress());
        return cv;
    }

    public boolean insertCourse(Course course) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_COURSES, null, toCourseValues(course)) != -1;
    }

    public boolean updateCourse(Course course) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE_COURSES, toCourseValues(course), "id = ?", new String[]{course.getId()}) > 0;
    }

    public boolean deleteCourse(String id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_COURSES, "id = ?", new String[]{id}) > 0;
    }

    public Course getCourseById(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_COURSES, null, "id = ?", new String[]{id}, null, null, null)) {
            if (c.moveToFirst()) {
                return cursorToCourse(c);
            }
        }
        return null;
    }

    public List<Course> getAllCourses() {
        return getCourses(null, SORT_DEFAULT);
    }

    public List<Course> getCourses(String query, String sortBy) {
        List<Course> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String selection = null;
        String[] selectionArgs = null;
        if (query != null && !query.trim().isEmpty()) {
            String like = "%" + query.trim() + "%";
            selection = "name LIKE ? OR code LIKE ? OR instructor LIKE ?";
            selectionArgs = new String[]{like, like, like};
        }

        String orderBy = null;
        if (SORT_COURSE_NAME.equals(sortBy)) {
            orderBy = "name COLLATE NOCASE ASC";
        } else if (SORT_COURSE_CODE.equals(sortBy)) {
            orderBy = "code COLLATE NOCASE ASC";
        }

        try (Cursor c = db.query(TABLE_COURSES, null, selection, selectionArgs, null, null, orderBy)) {
            while (c.moveToNext()) {
                list.add(cursorToCourse(c));
            }
        }
        return list;
    }

    public int countCourses() {
        return queryCount("SELECT COUNT(*) FROM " + TABLE_COURSES, null);
    }

    private Course cursorToCourse(Cursor c) {
        return new Course(
                c.getString(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("name")),
                c.getString(c.getColumnIndexOrThrow("code")),
                safeString(c.getString(c.getColumnIndexOrThrow("instructor"))),
                c.getInt(c.getColumnIndexOrThrow("credits")),
                safeString(c.getString(c.getColumnIndexOrThrow("semester"))),
                c.getInt(c.getColumnIndexOrThrow("progress"))
        );
    }

    // ==================== TASKS CRUD & QUERIES ====================

    private void insertTaskRow(SQLiteDatabase db, Task task) {
        db.insert(TABLE_TASKS, null, toTaskValues(task));
    }

    private ContentValues toTaskValues(Task task) {
        ContentValues cv = new ContentValues();
        cv.put("id", task.getId());
        cv.put("title", task.getTitle());
        cv.put("description", task.getDescription());
        cv.put("course_id", task.getCourseId());
        cv.put("due_date", task.getDueDate());
        cv.put("priority", task.getPriority() != null ? task.getPriority().name() : Priority.MEDIUM.name());
        cv.put("is_done", task.isDone() ? 1 : 0);
        cv.put("has_reminder", task.hasReminder() ? 1 : 0);
        return cv;
    }

    public boolean insertTask(Task task) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_TASKS, null, toTaskValues(task)) != -1;
    }

    public boolean updateTask(Task task) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE_TASKS, toTaskValues(task), "id = ?", new String[]{task.getId()}) > 0;
    }

    public boolean deleteTask(String id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_TASKS, "id = ?", new String[]{id}) > 0;
    }

    public int clearCompletedTasks() {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_TASKS, "is_done = 1", null);
    }

    public Task getTaskById(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_TASKS, null, "id = ?", new String[]{id}, null, null, null)) {
            if (c.moveToFirst()) {
                return cursorToTask(c);
            }
        }
        return null;
    }

    public List<Task> getTasksByCourse(String courseId) {
        return getTasks(courseId, FILTER_ALL, null, SORT_TASK_DUE_DATE);
    }

    public List<Task> getTasks(String courseId, String filter, String query, String sortBy) {
        List<Task> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        StringBuilder where = new StringBuilder();
        List<String> args = new ArrayList<>();

        if (courseId != null && !courseId.isEmpty()) {
            where.append("course_id = ?");
            args.add(courseId);
        }

        if (FILTER_PENDING.equals(filter)) {
            appendAnd(where);
            where.append("is_done = 0");
        } else if (FILTER_COMPLETED.equals(filter)) {
            appendAnd(where);
            where.append("is_done = 1");
        } else if (FILTER_OVERDUE.equals(filter)) {
            appendAnd(where);
            where.append("is_done = 0 AND due_date < ?");
            args.add(String.valueOf(System.currentTimeMillis()));
        }

        if (query != null && !query.trim().isEmpty()) {
            String like = "%" + query.trim() + "%";
            appendAnd(where);
            where.append("(title LIKE ? OR description LIKE ?)");
            args.add(like);
            args.add(like);
        }

        String orderBy = null;
        if (SORT_TASK_DUE_DATE.equals(sortBy)) {
            orderBy = "due_date ASC";
        } else if (SORT_TASK_PRIORITY.equals(sortBy)) {
            orderBy = "CASE priority WHEN 'HIGH' THEN 3 WHEN 'MEDIUM' THEN 2 ELSE 1 END DESC, due_date ASC";
        }

        String selection = where.length() > 0 ? where.toString() : null;
        String[] selectionArgs = args.isEmpty() ? null : args.toArray(new String[0]);

        try (Cursor c = db.query(TABLE_TASKS, null, selection, selectionArgs, null, null, orderBy)) {
            while (c.moveToNext()) {
                list.add(cursorToTask(c));
            }
        }
        return list;
    }

    public int countPendingTasks() {
        return queryCount("SELECT COUNT(*) FROM " + TABLE_TASKS + " WHERE is_done = 0", null);
    }

    private Task cursorToTask(Cursor c) {
        String priorityStr = c.getString(c.getColumnIndexOrThrow("priority"));
        Priority priority;
        try {
            priority = Priority.valueOf(priorityStr);
        } catch (Exception e) {
            priority = Priority.MEDIUM;
        }
        return new Task(
                c.getString(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("title")),
                safeString(c.getString(c.getColumnIndexOrThrow("description"))),
                safeString(c.getString(c.getColumnIndexOrThrow("course_id"))),
                c.getLong(c.getColumnIndexOrThrow("due_date")),
                priority,
                c.getInt(c.getColumnIndexOrThrow("is_done")) == 1,
                c.getInt(c.getColumnIndexOrThrow("has_reminder")) == 1
        );
    }

    // ==================== NOTES CRUD & QUERIES ====================

    private void insertNoteRow(SQLiteDatabase db, Note note) {
        db.insert(TABLE_NOTES, null, toNoteValues(note));
    }

    private ContentValues toNoteValues(Note note) {
        ContentValues cv = new ContentValues();
        cv.put("id", note.getId());
        cv.put("title", note.getTitle());
        cv.put("content", note.getContent());
        if (note.getCourseId() != null && !note.getCourseId().isEmpty()) {
            cv.put("course_id", note.getCourseId());
        } else {
            cv.putNull("course_id");
        }
        cv.put("date", note.getDate());
        cv.put("color", note.getColor());
        return cv;
    }

    public boolean insertNote(Note note) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_NOTES, null, toNoteValues(note)) != -1;
    }

    public boolean updateNote(Note note) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE_NOTES, toNoteValues(note), "id = ?", new String[]{note.getId()}) > 0;
    }

    public boolean deleteNote(String id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_NOTES, "id = ?", new String[]{id}) > 0;
    }

    public Note getNoteById(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_NOTES, null, "id = ?", new String[]{id}, null, null, null)) {
            if (c.moveToFirst()) {
                return cursorToNote(c);
            }
        }
        return null;
    }

    public List<Note> getNotesByCourse(String courseId) {
        return getNotes(courseId, null, SORT_NOTE_DATE);
    }

    public List<Note> getNotes(String courseId, String query, String sortBy) {
        List<Note> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        StringBuilder where = new StringBuilder();
        List<String> args = new ArrayList<>();

        if (courseId != null && !courseId.isEmpty()) {
            where.append("course_id = ?");
            args.add(courseId);
        }

        if (query != null && !query.trim().isEmpty()) {
            String like = "%" + query.trim() + "%";
            appendAnd(where);
            where.append("(title LIKE ? OR content LIKE ?)");
            args.add(like);
            args.add(like);
        }

        String orderBy = null;
        if (SORT_NOTE_DATE.equals(sortBy)) {
            orderBy = "date DESC";
        } else if (SORT_NOTE_TITLE.equals(sortBy)) {
            orderBy = "title COLLATE NOCASE ASC";
        }

        String selection = where.length() > 0 ? where.toString() : null;
        String[] selectionArgs = args.isEmpty() ? null : args.toArray(new String[0]);

        try (Cursor c = db.query(TABLE_NOTES, null, selection, selectionArgs, null, null, orderBy)) {
            while (c.moveToNext()) {
                list.add(cursorToNote(c));
            }
        }
        return list;
    }

    public int countNotes() {
        return queryCount("SELECT COUNT(*) FROM " + TABLE_NOTES, null);
    }

    private Note cursorToNote(Cursor c) {
        int courseIdx = c.getColumnIndexOrThrow("course_id");
        String courseId = c.isNull(courseIdx) ? null : c.getString(courseIdx);
        return new Note(
                c.getString(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("title")),
                safeString(c.getString(c.getColumnIndexOrThrow("content"))),
                courseId,
                c.getLong(c.getColumnIndexOrThrow("date")),
                c.getInt(c.getColumnIndexOrThrow("color"))
        );
    }

    // ==================== STUDY GROUPS CRUD & QUERIES ====================

    private void insertGroupRow(SQLiteDatabase db, Group group) {
        db.insert(TABLE_GROUPS, null, toGroupValues(group));
    }

    private ContentValues toGroupValues(Group group) {
        ContentValues cv = new ContentValues();
        cv.put("id", group.getId());
        cv.put("name", group.getName());
        cv.put("description", group.getDescription());
        cv.put("member_count", group.getMemberCount());
        cv.put("is_private", group.isPrivate() ? 1 : 0);
        cv.put("is_joined", group.isJoined() ? 1 : 0);
        return cv;
    }

    public boolean insertGroup(Group group) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_GROUPS, null, toGroupValues(group)) != -1;
    }

    public boolean updateGroup(Group group) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE_GROUPS, toGroupValues(group), "id = ?", new String[]{group.getId()}) > 0;
    }

    public boolean deleteGroup(String id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_MESSAGES, "group_id = ?", new String[]{id});
        return db.delete(TABLE_GROUPS, "id = ?", new String[]{id}) > 0;
    }

    public Group getGroupById(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_GROUPS, null, "id = ?", new String[]{id}, null, null, null)) {
            if (c.moveToFirst()) {
                return cursorToGroup(c);
            }
        }
        return null;
    }

    public List<Group> getGroups(String query, boolean joinedOnly, String sortBy) {
        List<Group> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        StringBuilder where = new StringBuilder();
        List<String> args = new ArrayList<>();

        if (joinedOnly) {
            where.append("is_joined = 1");
        }

        if (query != null && !query.trim().isEmpty()) {
            String like = "%" + query.trim() + "%";
            appendAnd(where);
            where.append("(name LIKE ? OR description LIKE ?)");
            args.add(like);
            args.add(like);
        }

        String orderBy = SORT_GROUP_NAME.equals(sortBy) ? "name COLLATE NOCASE ASC" : null;
        String selection = where.length() > 0 ? where.toString() : null;
        String[] selectionArgs = args.isEmpty() ? null : args.toArray(new String[0]);

        try (Cursor c = db.query(TABLE_GROUPS, null, selection, selectionArgs, null, null, orderBy)) {
            while (c.moveToNext()) {
                list.add(cursorToGroup(c));
            }
        }
        return list;
    }

    public void setGroupJoined(String id, boolean joined) {
        Group group = getGroupById(id);
        if (group == null || group.isJoined() == joined) {
            return;
        }
        group.setJoined(joined);
        int updatedCount = joined ? group.getMemberCount() + 1 : Math.max(1, group.getMemberCount() - 1);
        group.setMemberCount(updatedCount);
        updateGroup(group);
    }

    public int countJoinedGroups() {
        return queryCount("SELECT COUNT(*) FROM " + TABLE_GROUPS + " WHERE is_joined = 1", null);
    }

    private Group cursorToGroup(Cursor c) {
        return new Group(
                c.getString(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("name")),
                safeString(c.getString(c.getColumnIndexOrThrow("description"))),
                c.getInt(c.getColumnIndexOrThrow("member_count")),
                c.getInt(c.getColumnIndexOrThrow("is_private")) == 1,
                c.getInt(c.getColumnIndexOrThrow("is_joined")) == 1
        );
    }

    // ==================== MESSAGES CRUD & QUERIES ====================

    private void insertMessageRow(SQLiteDatabase db, Message message) {
        db.insert(TABLE_MESSAGES, null, toMessageValues(message));
    }

    private ContentValues toMessageValues(Message message) {
        ContentValues cv = new ContentValues();
        cv.put("id", message.getId());
        cv.put("group_id", message.getGroupId());
        cv.put("sender_name", message.getSenderName());
        cv.put("text", message.getText());
        cv.put("timestamp", message.getTimestamp());
        cv.put("is_mine", message.isMine() ? 1 : 0);
        return cv;
    }

    public boolean insertMessage(Message message) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_MESSAGES, null, toMessageValues(message)) != -1;
    }

    public List<Message> getMessages(String groupId) {
        List<Message> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String selection = (groupId != null && !groupId.isEmpty()) ? "group_id = ?" : null;
        String[] selectionArgs = (groupId != null && !groupId.isEmpty()) ? new String[]{groupId} : null;

        try (Cursor c = db.query(TABLE_MESSAGES, null, selection, selectionArgs, null, null, "timestamp ASC")) {
            while (c.moveToNext()) {
                list.add(new Message(
                        c.getString(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("group_id")),
                        c.getString(c.getColumnIndexOrThrow("sender_name")),
                        c.getString(c.getColumnIndexOrThrow("text")),
                        c.getLong(c.getColumnIndexOrThrow("timestamp")),
                        c.getInt(c.getColumnIndexOrThrow("is_mine")) == 1
                ));
            }
        }
        return list;
    }

    // ==================== HELPERS ====================

    private int queryCount(String sql, String[] args) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(sql, args)) {
            if (c.moveToFirst()) {
                return c.getInt(0);
            }
        }
        return 0;
    }

    private void appendAnd(StringBuilder sb) {
        if (sb.length() > 0) {
            sb.append(" AND ");
        }
    }

    private String safeString(String s) {
        return s != null ? s : "";
    }
}
