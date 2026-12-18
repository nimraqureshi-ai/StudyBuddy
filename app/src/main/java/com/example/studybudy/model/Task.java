package com.example.studybudy.model;

/**
 * Represents a student task or deadline associated with an optional course.
 */
public class Task {
    private String id;
    private String title;
    private String description;
    private String courseId;
    private long dueDate;
    private Priority priority;
    private boolean isDone;
    private boolean hasReminder;

    public Task(
            String id,
            String title,
            String description,
            String courseId,
            long dueDate,
            Priority priority,
            boolean isDone,
            boolean hasReminder
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.courseId = courseId;
        this.dueDate = dueDate;
        this.priority = priority;
        this.isDone = isDone;
        this.hasReminder = hasReminder;
    }

    public Task(String id, String title, String description, String courseId, long dueDate, Priority priority) {
        this(id, title, description, courseId, dueDate, priority, false, false);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public long getDueDate() {
        return dueDate;
    }

    public void setDueDate(long dueDate) {
        this.dueDate = dueDate;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public boolean isDone() {
        return isDone;
    }

    public void setDone(boolean done) {
        isDone = done;
    }

    public boolean hasReminder() {
        return hasReminder;
    }

    public void setHasReminder(boolean hasReminder) {
        this.hasReminder = hasReminder;
    }
}
