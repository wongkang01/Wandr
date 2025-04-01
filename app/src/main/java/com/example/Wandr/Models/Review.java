package com.example.Wandr.Models;

public class Review {
    private String reviewerName;
    private float rating;
    private String reviewText;
    private String date;

    public Review(String reviewerName, float rating, String reviewText, String date) {
        this.reviewerName = reviewerName;
        this.rating = rating;
        this.reviewText = reviewText;
        this.date = date;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public float getRating() {
        return rating;
    }

    public String getReviewText() {
        return reviewText;
    }

    public String getDate() {
        return date;
    }
} 