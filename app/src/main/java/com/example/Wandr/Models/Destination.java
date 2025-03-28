package com.example.Wandr.Models;

public class Destination {
    private String name;
    private String description;
    private double rating;
    private int priceLevel;
    private String imageUrl;
    private String authorName;

    public Destination(String name, String description, double rating, int priceLevel, String imageUrl, String authorName) {
        this.name = name;
        this.description = description;
        this.rating = rating;
        this.priceLevel = priceLevel;
        this.imageUrl = imageUrl;
        this.authorName = authorName;
    }

    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getRating() { return rating; }
    public int getPriceLevel() { return priceLevel; }
    public String getImageUrl() { return imageUrl; }
    public String getAuthorName() { return authorName; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setRating(double rating) { this.rating = rating; }
    public void setPriceLevel(int priceLevel) { this.priceLevel = priceLevel; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
} 