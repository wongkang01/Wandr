package com.example.Wandr.Models;

import java.util.ArrayList;


public class ActivityModel implements ItemInterface {
    private String activity_id, title, description, location, location_link, thumbnail;
    private User owner;
    private ArrayList<String> tags;
    private double rating, price;

    // Constructor
    public ActivityModel(User owner, String activity_id, String title, ArrayList<String> tags,
                         String description, String location,
                         String location_link, double rating,
                         double price, String thumbnail) {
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
        return tags;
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
