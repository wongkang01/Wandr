package com.example.Wandr.Models;

import java.util.List;

public class Destination {
    private String name;
    private String description;
    private String imageUrl;
    private List<ActivityItem> activities;
    private double rating;
    private int priceLevel;
    private User owner;

    public Destination(String name, String description, String imageUrl, List<ActivityItem> activities, double rating, int priceLevel, User owner) {
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.activities = activities;
        this.rating = rating;
        this.priceLevel = priceLevel;
        this.owner = owner;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public List<ActivityItem> getActivities() {
        return activities;
    }

    public void setActivities(List<ActivityItem> activities) {
        this.activities = activities;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getPriceLevel() {
        return priceLevel;
    }

    public void setPriceLevel(int priceLevel) {
        this.priceLevel = priceLevel;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }
} 