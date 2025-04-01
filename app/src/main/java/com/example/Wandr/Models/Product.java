package com.example.Wandr.Models;

import java.util.ArrayList;
import java.util.List;

public class Product {
    private String id;
    private String name;
    private double price;
    private String description;
    private float rating;
    private String imageUrl;
    private List<String> imageUrls;
    private String category;

    public Product() {
        // Required empty constructor for Firebase
        imageUrls = new ArrayList<>();
    }

    public Product(String name, double price, String imageUrl, String description, String category) {
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;
        this.description = description;
        this.category = category;
        this.rating = 0.0f;
        this.imageUrls = new ArrayList<>();
        if (imageUrl != null) {
            this.imageUrls.add(imageUrl);
        }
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

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
        if (imageUrl != null && !imageUrls.contains(imageUrl)) {
            imageUrls.add(imageUrl);
        }
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
        if (!imageUrls.isEmpty()) {
            this.imageUrl = imageUrls.get(0);
        }
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void addImageUrl(String imageUrl) {
        if (imageUrl != null && !imageUrls.contains(imageUrl)) {
            imageUrls.add(imageUrl);
        }
    }

    public String getFormattedPrice() {
        return String.format("$%.2f", price);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return name.equals(product.name) && 
               category.equals(product.category);
    }

    @Override
    public int hashCode() {
        return name.hashCode() + category.hashCode();
    }
} 