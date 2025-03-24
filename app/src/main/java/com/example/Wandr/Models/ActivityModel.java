package com.example.Wandr.Models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ActivityModel implements ItemInterface {
    private String activity_id, title, description, location, location_link, thumbnail;
    private User owner;
    private List<String> tags;
    private double rating, price;

    // Constructor
    public ActivityModel(@NonNull User owner, @NonNull String activity_id, @NonNull String title, @NonNull List<String> tags,
                         @NonNull String description, @NonNull String location,
                         @Nullable String location_link, double rating,
                         double price, @Nullable String thumbnail) {
        this.activity_id = activity_id;
        this.title = title;
        this.owner = owner;
        this.tags = tags;
        this.description = description;
        this.location = location;
        this.location_link = location_link;
        this.rating = rating;
        this.price = price;
        this.thumbnail = thumbnail;
    }

    // Empty constructor for serialization
    public ActivityModel() {
    }

    // Open-Close Principle
    @Override
    public String getId() {
        return activity_id;
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public User getOwner() {
        return owner;
    }

    @Override
    public ArrayList<String> getTags() {
        return (ArrayList<String>) tags;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public double getRating() {
        return rating;
    }

    @Override
    public double getPrice() {
        return price;
    }

    @Override
    public String getThumbnail() {
        return thumbnail;
    }

    public String getLocation() {
        return location;
    }

    public String getLocationLink() {
        return location_link;
    }
}
