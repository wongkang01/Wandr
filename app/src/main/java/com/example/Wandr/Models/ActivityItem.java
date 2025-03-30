package com.example.Wandr.Models;

import java.util.List;

public class ActivityItem {
    private String id;
    private String title;
    private String description;
    private double rating;
    private double price;
    private String username;
    private String thumbnail;
    private String location;
    private List<String> tags;

    public ActivityItem(String id, String title, String description, double rating,
                        double price, String username, String thumbnail, String location, List<String> tags) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.rating = rating;
        this.price = price;
        this.username = username;
        this.thumbnail = thumbnail;
        this.location = location;
        this.tags = tags;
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

    public double getPrice() {
        return price;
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
}