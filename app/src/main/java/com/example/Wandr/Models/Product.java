package com.example.Wandr.Models;

import java.io.Serializable;

public class Product implements Serializable {
    private String id;
    private String name;
    private String description;
    private double price;
    private String currency;
    private String imageUrl;
    private String category;
    private boolean isFeatured;
    private double rating; // Rating out of 5

    public Product() {
        // Required empty constructor for Firebase
    }

    public Product(String id, String name, String description, double price, String currency, String imageUrl, String category, boolean isFeatured, double rating) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.currency = currency;
        this.imageUrl = imageUrl;
        this.category = category;
        this.isFeatured = isFeatured;
        this.rating = rating;
    }

    // Getters and Setters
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

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isFeatured() {
        return isFeatured;
    }

    public void setFeatured(boolean featured) {
        isFeatured = featured;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public double getPriceInCurrency(String targetCurrency) {
        if (currency == null || currency.equals(targetCurrency)) {
            return price;
        }
        return com.example.Wandr.Utils.CurrencyConverter.convert(price, currency, targetCurrency);
    }
} 