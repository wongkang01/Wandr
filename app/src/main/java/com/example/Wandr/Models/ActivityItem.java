package com.example.Wandr.Models;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

public class ActivityItem extends BaseItemModel {
    private String location;
    private int likes;
    private List<Comment> comments;

    public ActivityItem(String id, String title, String description, double rating,
                        double price, String username, String thumbnail, String location, List<String> tags) {
        validateId(id);
        validateTitle(title);
        validateDescription(description);
        validateRating(rating);
        validatePrice(price);
        
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        
        this.owner = new User(username.trim(), id);
        this.thumbnail = thumbnail != null ? thumbnail.trim() : null;
        this.location = location != null ? location.trim() : null;
        this.likes = 0;
        this.comments = new ArrayList<>();
        setTags(new ArrayList<>(tags));
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location != null ? location.trim() : null;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = Math.max(0, likes);
    }

    public List<Comment> getComments() {
        return new ArrayList<>(comments);
    }

    public void setComments(List<Comment> comments) {
        this.comments = comments != null ? new ArrayList<>(comments) : new ArrayList<>();
    }

    @Override
    public String toString() {
        return "ActivityItem{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", location='" + location + '\'' +
                ", rating=" + rating +
                ", price=" + price +
                ", likes=" + likes +
                ", comments=" + comments +
                ", tags=" + tags +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ActivityItem that = (ActivityItem) o;
        return likes == that.likes &&
               Objects.equals(location, that.location) &&
               Objects.equals(comments, that.comments);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), location, likes, comments);
    }
}