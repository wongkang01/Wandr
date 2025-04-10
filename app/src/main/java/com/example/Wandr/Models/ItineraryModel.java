package com.example.Wandr.Models;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ItineraryModel extends BaseItemModel {
    private int duration;
    private String location;
    private List<Day> days;
    private ArrayList<String> tags;
    private User owner;
    private int likes;
    private List<Comment> comments;

    // Constructor
    public ItineraryModel(User owner, String itinerary_id, String title, String description, 
                         double rating, double price, int duration, String thumbnail, String location) {
        validateOwner(owner);
        validateId(itinerary_id);
        validateTitle(title);
        validateDescription(description);
        validateRating(rating);
        validatePrice(price);
        
        if (duration < 0) {
            throw new IllegalArgumentException("Duration cannot be negative");
        }
        
        this.duration = duration;
        this.thumbnail = thumbnail != null ? thumbnail.trim() : null;
        this.location = location;
        this.tags = new ArrayList<>();
        this.days = new ArrayList<>();
        this.likes = 0;
        this.comments = new ArrayList<>();
    }

    // Empty constructor for serialization
    public ItineraryModel() {
        super();
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        if (duration < 0) {
            throw new IllegalArgumentException("Duration cannot be negative");
        }
        this.duration = duration;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public List<Day> getDays() {
        return new ArrayList<>(days);
    }

    public void setDays(List<Day> days) {
        this.days = new ArrayList<>(days);
    }

    @Override
    public ArrayList<String> getTags() {
        return new ArrayList<>(tags);
    }

    public void setTags(ArrayList<String> tags) {
        this.tags = new ArrayList<>(tags);
    }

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
    public String toString() {
        return "ItineraryModel{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", duration=" + duration +
                ", rating=" + rating +
                ", price=" + price +
                ", tags=" + tags +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ItineraryModel that = (ItineraryModel) o;
        return duration == that.duration &&
                Objects.equals(location, that.location) &&
                Objects.equals(days, that.days) &&
                Objects.equals(tags, that.tags) &&
                Objects.equals(owner, that.owner) &&
                likes == that.likes &&
                Objects.equals(comments, that.comments);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), duration, location, days, tags, owner, likes, comments);
    }

    @Override
    public String getUsername() {
        return owner.getUsername();
    }
}
