package com.example.Wandr.Models;

import android.os.Bundle;

public class Filter {
    private float minPrice;
    private float maxPrice;
    private float minRating;
    private String hours;

    public Filter() {
        // Default values
        this.minPrice = 0;
        this.maxPrice = 1000;
        this.minRating = 0;
        this.hours = "Any";
    }

    public float getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(float minPrice) {
        this.minPrice = minPrice;
    }

    public float getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(float maxPrice) {
        this.maxPrice = maxPrice;
    }

    public float getMinRating() {
        return minRating;
    }

    public void setMinRating(float minRating) {
        this.minRating = minRating;
    }

    public String getHours() {
        return hours;
    }

    public void setHours(String hours) {
        this.hours = hours;
    }

    public static Filter fromBundle(Bundle bundle) {
        Filter filter = new Filter();
        filter.setMinPrice(bundle.getFloat("minPrice", 0));
        filter.setMaxPrice(bundle.getFloat("maxPrice", 1000));
        
        String rating = bundle.getString("rating", "Any");
        switch (rating) {
            case "4.5 ★":
                filter.setMinRating(4.5f);
                break;
            case "4.0 ★":
                filter.setMinRating(4.0f);
                break;
            case "3.5 ★":
                filter.setMinRating(3.5f);
                break;
            default:
                filter.setMinRating(0);
                break;
        }
        
        filter.setHours(bundle.getString("hours", "Any"));
        return filter;
    }

    public Bundle toBundle() {
        Bundle bundle = new Bundle();
        bundle.putFloat("minPrice", minPrice);
        bundle.putFloat("maxPrice", maxPrice);
        bundle.putFloat("minRating", minRating);
        bundle.putString("hours", hours);
        return bundle;
    }
} 