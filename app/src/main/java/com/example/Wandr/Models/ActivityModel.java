package com.example.Wandr.Models;

import java.util.List;

public class ActivityModel implements ItemInterface {
    private String id;
    private String title;
    private List<String> tags;
    private String description;
    private String location;
    private String location_link;
    private double rating;
    private double price;
    private String cover_photo;

    // Constructor
    public ActivityModel(String id, String title, List<String> tags,
                         String description, String location,
                         String location_link, double rating,
                         double price, String cover_photo) {
        this.id = id;
        this.title = title;
        this.tags = tags;
        this.description = description;
        this.location = location;
        this.location_link = location_link;
        this.rating = rating;
        this.price = price;
        this.cover_photo = cover_photo;
    }

    // Empty constructor for serialization
    public ActivityModel() {
    }

    // Getters and setters
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public String getLocationLink() {
        return "";
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLocation_link() {
        return location_link;
    }

    public void setLocation_link(String location_link) {
        this.location_link = location_link;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String getCoverPhoto() {
        return "";
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getCover_photo() {
        return cover_photo;
    }

    public void setCover_photo(String cover_photo) {
        this.cover_photo = cover_photo;
    }
}
