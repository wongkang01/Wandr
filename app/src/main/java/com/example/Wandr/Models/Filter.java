package com.example.Wandr.Models;

import android.os.Bundle;
import java.io.Serializable;

public class Filter implements Serializable {
    public enum SortBy implements Serializable {
        PRICE_HIGH,
        PRICE_LOW,
        RATING_HIGH,
        NONE, RATING_LOW
    }

    private float minPrice;
    private float maxPrice;
    private float minRating;
    private String hours;
    private SortBy sortBy;

    public Filter() {
        // Default values
        this.minPrice = 0;
        this.maxPrice = 100000;
        this.minRating = 0;
        this.hours = "Any";
        this.sortBy = SortBy.PRICE_HIGH; // Default sorting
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

    public SortBy getSortBy() {
        return sortBy;
    }

    public void setSortBy(SortBy sortBy) {
        this.sortBy = sortBy;
    }

    public static Filter fromBundle(Bundle bundle) {
        Filter filter = new Filter();
        filter.setMinPrice(bundle.getFloat("minPrice", 0));
        filter.setMaxPrice(bundle.getFloat("maxPrice", 1000));
        filter.setMinRating(bundle.getFloat("minRating", 0));
        filter.setHours(bundle.getString("hours", "Any"));
        
        String sortBy = bundle.getString("sortBy", "PRICE_HIGH");
        try {
            filter.setSortBy(SortBy.valueOf(sortBy));
        } catch (IllegalArgumentException e) {
            filter.setSortBy(SortBy.PRICE_HIGH);
        }
        
        return filter;
    }

    public Bundle toBundle() {
        Bundle bundle = new Bundle();
        bundle.putFloat("minPrice", minPrice);
        bundle.putFloat("maxPrice", maxPrice);
        bundle.putFloat("minRating", minRating);
        bundle.putString("hours", hours);
        bundle.putString("sortBy", sortBy.name());
        return bundle;
    }
} 