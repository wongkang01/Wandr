package com.example.Wandr.Models;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.android.gms.maps.model.LatLng;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.ObjectMapper;

public class UploadContent {
    private List<Media> medias;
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
    private String uid;


    public UploadContent() {
        medias = new ArrayList<>();
        tags = new HashSet<>();
        currentMediaPosition = 0;
    }

    public void addMediaUrl(String type, String url) {
        if (url != null && type != null) {
            Media media = new Media(url, type);
            medias.add(media);
        }
    }

    public void removeMediaUri(Uri uri) {
        medias.remove(uri);
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    private String getUid() {
        return uid;
    }

    public void addTag(String tag) {
        if (tag != null && !tag.trim().isEmpty()) {
            tags.add(tag.trim());
        }
    }

    public void removeTag(String tag) {
        tags.remove(tag);
    }

    public List<Media> getMedias() {
        return new ArrayList<Media>(medias);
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
        if (position >= 0 && position < medias.size()) {
            this.currentMediaPosition = position;
        }
    }

    public boolean isValid() {
        return !medias.isEmpty() &&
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


    public JSONObject convertToJSON() {
        JSONObject jsonObjectInner = new JSONObject();
        try {
            jsonObjectInner.put("title", title);
            jsonObjectInner.put("description", description);
            jsonObjectInner.put("location", location);
            jsonObjectInner.put("locationLink", "dummy link");
            jsonObjectInner.put("price", price);
            jsonObjectInner.put("thumbnail", "dummy thumbnail");
            JSONArray medias = convertMediasToJsonArray();
            jsonObjectInner.put("status", new JSONObject().put("statusName", "Active"));
            jsonObjectInner.put("createdBy", new JSONObject().put("userUid", uid));
            jsonObjectInner.put("medias", medias);
            return new JSONObject().put("data", jsonObjectInner);
        } catch (JSONException e) {
            return new JSONObject();
        }
    }


    private JSONArray convertMediasToJsonArray() {
        JSONArray jsonArray = new JSONArray();
        for (Media media : medias) {
            try {

                String magicWord = media.getType().substring(0, 5);

                JSONObject json = new JSONObject().put("type", magicWord)
                        .put("url", media.getUrl());
                jsonArray.put(json);
            } catch (Exception e) {
                continue;
            }
        }
        return jsonArray;
    }
} 