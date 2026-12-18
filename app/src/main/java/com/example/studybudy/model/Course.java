package com.example.studybudy.model;

/**
 * Represents an academic course tracked in StudyBudy.
 */
public class Course {
    private String id;
    private String name;
    private String code;
    private String instructor;
    private int credits;
    private String semester;
    private int progress;

    public Course(String id, String name, String code, String instructor, int credits, String semester, int progress) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.instructor = instructor;
        this.credits = credits;
        this.semester = semester;
        this.progress = progress;
    }

    public Course(String id, String name, String code, String instructor, int credits, String semester) {
        this(id, name, code, instructor, credits, semester, 0);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }
}
