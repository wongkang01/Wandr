package com.example.Wandr.Models;

import java.util.List;

public class Activity {
    private String id;
    private String name;
    private String description;
    private String location;
    private String time;
    private double price;
    private double rating;
    private List<String> tags;

    public Activity(String id, String name, String description, String location, String time, 
                   double price, double rating, List<String> tags) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.location = location;
        this.time = time;
        this.price = price;
        this.rating = rating;
        this.tags = tags;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
} 