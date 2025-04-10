package com.example.Wandr.Models;

import android.net.Uri;

import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UploadContent {
    private List<Uri> mediaUris;
    private Set<String> tags;
    private String title;
    private String description;
    private String location;
    private String music;
    private int currentMediaPosition;
    private LatLng latLng;
    private double[] priceRange;
    private double price;
    private String currency = "USD";


    public UploadContent() {
        mediaUris = new ArrayList<>();
        tags = new HashSet<>();
        currentMediaPosition = 0;
    }

    public void addMediaUri(Uri uri) {
        if (uri != null) {
            mediaUris.add(uri);
        }
    }

    public void removeMediaUri(Uri uri) {
        mediaUris.remove(uri);
    }

    public void addTag(String tag) {
        if (tag != null && !tag.trim().isEmpty()) {
            tags.add(tag.trim());
        }
    }

    public void removeTag(String tag) {
        tags.remove(tag);
    }

    public List<Uri> getMediaUris() {
        return new ArrayList<>(mediaUris);
    }

    public Set<String> getTags() {
        return new HashSet<>(tags);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public String getMusic() {
        return music;
    }

    public void setMusic(String music) {
        this.music = music;
    }

    public int getCurrentMediaPosition() {
        return currentMediaPosition;
    }

    public void setCurrentMediaPosition(int position) {
        if (position >= 0 && position < mediaUris.size()) {
            this.currentMediaPosition = position;
        }
    }

    public boolean isValid() {
        return !mediaUris.isEmpty() &&
               title != null && !title.trim().isEmpty() &&
               description != null && !description.trim().isEmpty();
    }

    public LatLng getLatLng() {
        return latLng;
    }

    public void setLatLng(LatLng latLng) {
        this.latLng = latLng;
    }

//    public double[] getPriceRange() {
//        return priceRange;
//    }
//
//    public void setPriceRange(double[] priceRange) {
//        this.priceRange = priceRange;
//    }

    public void setPrice(double price) {
        this.price = price;
    }

    // Replace getPriceRange() with getPrice()
    public double getPrice() {
        return price;
    }
    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getCurrency() {
        return currency;
    }
} 