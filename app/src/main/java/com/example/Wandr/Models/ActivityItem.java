package com.example.Wandr.Models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ActivityItem implements Serializable, ItemInterface {
    private String id;
    private String title;
    private String description;
    private double rating;
    private double price;
    private String thumbnail;
    private String location;
    private String time;
    private List<String> tags;
    private User owner;
    private int likes;
    private List<Comment> comments;
    private String username;

    public ActivityItem(String id, String title, String description, double rating,
                       double price, String username, String thumbnail, String location,
                       String time, List<String> tags) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.rating = rating;
        this.price = price;
        this.owner = new User(username, id);
        this.thumbnail = thumbnail;
        this.location = location;
        this.time = time;
        this.tags = new ArrayList<>(tags);
        this.likes = 0;
        this.comments = new ArrayList<>();
        this.username = username;
    }

    // Getters and Setters
    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    @Override
    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public String getThumbnail() {
        return thumbnail;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    @Override
    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    @Override
    public List<String> getTags() {
        return new ArrayList<>(tags);
    }

    public void setTags(List<String> tags) {
        this.tags = new ArrayList<>(tags);
    }

    @Override
    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public List<Comment> getComments() {
        return new ArrayList<>(comments);
    }

    public void setComments(List<Comment> comments) {
        this.comments = new ArrayList<>(comments);
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public String toString() {
        return "ActivityItem{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", rating=" + rating +
                ", price=" + price +
                ", thumbnail='" + thumbnail + '\'' +
                ", location='" + location + '\'' +
                ", time='" + time + '\'' +
                ", tags=" + tags +
                ", owner=" + owner +
                ", likes=" + likes +
                ", comments=" + comments +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ActivityItem that = (ActivityItem) o;
        return Double.compare(that.rating, rating) == 0 &&
                Double.compare(that.price, price) == 0 &&
                likes == that.likes &&
                Objects.equals(id, that.id) &&
                Objects.equals(title, that.title) &&
                Objects.equals(description, that.description) &&
                Objects.equals(thumbnail, that.thumbnail) &&
                Objects.equals(location, that.location) &&
                Objects.equals(time, that.time) &&
                Objects.equals(tags, that.tags) &&
                Objects.equals(owner, that.owner) &&
                Objects.equals(comments, that.comments);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, description, rating, price, thumbnail, location, time, tags, owner, likes, comments);
    }
}