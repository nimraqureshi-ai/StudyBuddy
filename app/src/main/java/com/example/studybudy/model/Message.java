package com.example.studybudy.model;

/**
 * Represents a chat message in a study group discussion.
 */
public class Message {
    private String id;
    private String groupId;
    private String senderName;
    private String text;
    private long timestamp;
    private boolean isMine;

    public Message(String id, String groupId, String senderName, String text, long timestamp, boolean isMine) {
        this.id = id;
        this.groupId = groupId;
        this.senderName = senderName;
        this.text = text;
        this.timestamp = timestamp;
        this.isMine = isMine;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isMine() {
        return isMine;
    }

    public void setMine(boolean mine) {
        isMine = mine;
    }
}
