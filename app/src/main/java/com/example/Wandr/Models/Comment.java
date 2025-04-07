package com.example.Wandr.Models;

public class Comment {
    private String id;
    private String userId;
    private String username;
    private String text;
    private String timestamp;
    private String userAvatarUrl;

    // No-argument constructor required for Firebase
    public Comment() {
        // Empty constructor for Firebase deserialization
    }

    public Comment(String id, String userId, String username, String text, String timestamp, String userAvatarUrl) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.text = text;
        this.timestamp = timestamp;
        this.userAvatarUrl = userAvatarUrl;
    }

    public Comment(String id, String userId, String username, String text, String timestamp) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.text = text;
        this.timestamp = timestamp;
    }

    // Getters
    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getText() { return text; }
    public String getTimestamp() { return timestamp; }
    public String getUserAvatarUrl() { return userAvatarUrl; }
}