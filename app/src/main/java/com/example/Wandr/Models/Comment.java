package com.example.Wandr.Models;

public class Comment {
    private String id;
    private String userId;
    private String username;
    private String text;
    private String timestamp;
    private String userAvatarUrl;
    private float rating;

    // No-argument constructor required for Firebase
    public Comment() {
        // Empty constructor for Firebase deserialization
        this.rating = 0f;
    }

    public Comment(String id, String userId, String username, String text, String timestamp, String userAvatarUrl) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.text = text;
        this.timestamp = timestamp;
        this.userAvatarUrl = userAvatarUrl;
        this.rating = 0f;
    }

    public Comment(String id, String userId, String username, String text, String timestamp) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.text = text;
        this.timestamp = timestamp;
        this.rating = 0f;
    }

    public Comment(String id, String userId, String username, String text, String timestamp, String userAvatarUrl, float rating) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.text = text;
        this.timestamp = timestamp;
        this.userAvatarUrl = userAvatarUrl;
        this.rating = rating;
    }

    // Getters
    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getText() { return text; }
    public String getTimestamp() { return timestamp; }
    public String getUserAvatarUrl() { return userAvatarUrl; }
    public float getRating() { return rating; }

    // Setter for rating
    public void setRating(float rating) {
        this.rating = Math.min(Math.max(rating, 0), 5); // Ensure rating is between 0-5
    }
}