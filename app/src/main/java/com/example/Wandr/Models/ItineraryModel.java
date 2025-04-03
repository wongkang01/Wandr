package com.example.Wandr.Models;

import java.util.ArrayList;
import java.util.Objects;

public class ItineraryModel extends BaseItemModel {
    private int duration;

    // Constructor
    public ItineraryModel(User owner, String itinerary_id, String title, String description, 
                         double rating, double price, int duration, String thumbnail) {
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
        this.tags = new ArrayList<>();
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
        return duration == that.duration;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), duration);
    }
}
