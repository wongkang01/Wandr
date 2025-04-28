package com.example.Wandr.Models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ItineraryItem implements Serializable, ItemInterface {
    private String id;
    private String title;
    private String description;
    private double rating;
    private String username;
    private String thumbnail;
    private String location;
    private List<String> tags;
    private String priceRange;
    private int duration;
    private List<Day> days;

    public ItineraryItem(String id, String title, String description, double rating,
                        String username, String thumbnail, String location,
                        List<String> tags, String priceRange) {
        validateId(id);
        validateTitle(title);
        validateDescription(description);
        validateRating(rating);

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }

        this.id = id;
        this.title = title;
        this.description = description;
        this.rating = rating;
        this.username = username.trim();
        this.thumbnail = thumbnail != null ? thumbnail.trim() : null;
        this.location = location != null ? location.trim() : null;
        this.priceRange = priceRange != null ? priceRange.trim() : "$";
        setTags(new ArrayList<>(tags));
        this.days = new ArrayList<>();
    }

    private void validateId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty");
        }
    }

    private void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
    }

    private void validateDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be null or empty");
        }
    }

    private void validateRating(double rating) {
        if (rating < 0 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 0 and 5");
        }
    }

    public void setTags(List<String> tags) {
        this.tags = new ArrayList<>(tags);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public double getRating() {
        return rating;
    }

    public String getUsername() {
        return username;
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public String getLocation() {
        return location;
    }

    public List<String> getTags() {
        return tags;
    }

    public String getPriceRange() {
        return priceRange;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setDuration(String duration) {
        // Parse the duration string to get the number of days
        // Format is "X day(s)"
        try {
            String[] parts = duration.split(" ");
            if (parts.length >= 1) {
                this.duration = Integer.parseInt(parts[0]);
            } else {
                this.duration = 0;
            }
        } catch (NumberFormatException e) {
            this.duration = 0;
        }
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setPriceRange(String priceRange) {
        this.priceRange = priceRange;
    }

    @Override
    public double getPrice() {
        // Convert price range to a numeric value for sorting/filtering
        switch (priceRange) {
            case "$":
                return 1.0;
            case "$$":
                return 2.0;
            case "$$$":
                return 3.0;
            case "$$$$":
                return 4.0;
            default:
                return 0.0;
        }
    }

    @Override
    public User getOwner() {
        return new User(username, id);
    }

    @Override
    public String toString() {
        return "ItineraryItem{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", location='" + location + '\'' +
                ", rating=" + rating +
                ", priceRange=" + priceRange +
                ", tags=" + tags +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ItineraryItem that = (ItineraryItem) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public List<Day> getDays() {
        return days;
    }

    public void setDays(List<Day> days) {
        this.days = days;
    }
}