package com.example.Wandr.Models;

import java.util.ArrayList;
import java.util.List;

public class VideoItem {
    private String id;
    private String title;
    private String description;
    private String videoUrl;
    private String username;
    private String thumbnail;
    private boolean isLiked;
    private int likeCount;
    private int commentCount;
    private List<Comment> comments;

    public VideoItem(String id, String title, String description, String videoUrl, 
                    String username, String thumbnail) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.videoUrl = videoUrl;
        this.username = username;
        this.thumbnail = thumbnail;
        this.isLiked = false;
        this.likeCount = 0;
        this.commentCount = 0;
        this.comments = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getVideoUrl() { return videoUrl; }
    public String getUsername() { return username; }
    public String getThumbnail() { return thumbnail; }
    public boolean isLiked() { return isLiked; }
    public int getLikeCount() { return likeCount; }
    public int getCommentCount() { return commentCount; }
    public List<Comment> getComments() { return new ArrayList<>(comments); }

    public void setLiked(boolean liked) {
        isLiked = liked;
        if (liked) {
            likeCount++;
        } else {
            likeCount = Math.max(0, likeCount - 1);
        }
    }

    public void setCommentCount(int count) {
        this.commentCount = Math.max(0, count);
    }

    public void addComment(Comment comment) {
        comments.add(comment);
        commentCount = comments.size();
    }
} 