package com.example.studybudy.model;

/**
 * Represents a peer study group that students can create, join, or leave.
 */
public class Group {
    private String id;
    private String name;
    private String description;
    private int memberCount;
    private boolean isPrivate;
    private boolean isJoined;

    public Group(String id, String name, String description, int memberCount, boolean isPrivate, boolean isJoined) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.memberCount = memberCount;
        this.isPrivate = isPrivate;
        this.isJoined = isJoined;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public void setPrivate(boolean aPrivate) {
        isPrivate = aPrivate;
    }

    public boolean isJoined() {
        return isJoined;
    }

    public void setJoined(boolean joined) {
        isJoined = joined;
    }
}
