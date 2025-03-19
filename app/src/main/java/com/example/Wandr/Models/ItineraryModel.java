package com.example.Wandr.Models;

import com.google.type.DateTime;

import java.util.ArrayList;

public class ItineraryModel implements ItemInterface {
    private String itinerary_id, title, description, thumbnail;
    private User owner;

    private ArrayList<String> tags;
    private double rating, price_range;

    // Constructor
    public ItineraryModel(User owner, String itinerary_id, String title, String description, double rating, double price, int duration, String thumbnail) {
        this.itinerary_id = itinerary_id;
        this.owner = owner;
        this.title = title;
        this.description = description;
        this.rating = rating;
        this.price_range = price;
        this.thumbnail = thumbnail;
    }

    // Empty constructor for serialization
    public ItineraryModel() {
    }

    // Open-Close Principle
    @Override
    public String getId() {
        return itinerary_id;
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
        return price_range;
    }

    @Override
    public String getThumbnail() {
        return thumbnail;
    }
}
