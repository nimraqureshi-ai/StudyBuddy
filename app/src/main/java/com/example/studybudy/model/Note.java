package com.example.studybudy.model;

/**
 * Represents a color-coded study note optionally linked to a course.
 */
public class Note {
    private String id;
    private String title;
    private String content;
    private String courseId;
    private long date;
    private int color;

    public Note(String id, String title, String content, String courseId, long date, int color) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.courseId = courseId;
        this.date = date;
        this.color = color;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }
}
