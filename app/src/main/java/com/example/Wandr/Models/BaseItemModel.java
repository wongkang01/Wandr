package com.example.Wandr.Models;

import java.util.ArrayList;
import java.util.Objects;

public abstract class BaseItemModel implements ItemInterface {
    protected String id;
    protected String title;
    protected String description;
    protected String thumbnail;
    protected User owner;
    protected ArrayList<String> tags;
    protected double rating;
    protected double price;

    protected BaseItemModel() {
        this.tags = new ArrayList<>();
    }

    protected void validateId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty");
        }
        this.id = id.trim();
    }

    protected void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        this.title = title.trim();
    }

    protected void validateDescription(String description) {
        if (description == null) {
            throw new IllegalArgumentException("Description cannot be null");
        }
        this.description = description;
    }

    protected void validateRating(double rating) {
        if (rating < 0 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 0 and 5");
        }
        this.rating = rating;
    }

    protected void validatePrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.price = price;
    }

    protected void validateOwner(User owner) {
        if (owner == null) {
            throw new IllegalArgumentException("Owner cannot be null");
        }
        this.owner = owner;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public String getThumbnail() {
        return thumbnail;
    }

    @Override
    public User getOwner() {
        return owner;
    }

    @Override
    public ArrayList<String> getTags() {
        return new ArrayList<>(tags);
    }

    @Override
    public double getRating() {
        return rating;
    }

    @Override
    public double getPrice() {
        return price;
    }

    protected void setTags(ArrayList<String> tags) {
        if (tags == null) {
            throw new IllegalArgumentException("Tags list cannot be null");
        }
        this.tags = new ArrayList<>(tags);
    }

    protected void addTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            throw new IllegalArgumentException("Tag cannot be null or empty");
        }
        this.tags.add(tag.trim());
    }

    protected void removeTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            throw new IllegalArgumentException("Tag cannot be null or empty");
        }
        this.tags.remove(tag.trim());
    }

    protected void clearTags() {
        this.tags.clear();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseItemModel that = (BaseItemModel) o;
        return Double.compare(that.rating, rating) == 0 &&
               Double.compare(that.price, price) == 0 &&
               Objects.equals(id, that.id) &&
               Objects.equals(title, that.title) &&
               Objects.equals(description, that.description) &&
               Objects.equals(thumbnail, that.thumbnail) &&
               Objects.equals(owner, that.owner) &&
               Objects.equals(tags, that.tags);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, description, thumbnail, owner, tags, rating, price);
    }
} 