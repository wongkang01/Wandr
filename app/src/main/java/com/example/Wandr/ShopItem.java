package com.example.wandr;

public class ShopItem {
    private String title;
    private String description;
    private double price;
    private int iconResourceId;

    public ShopItem(String title, String description, double price, int iconResourceId) {
        this.title = title;
        this.description = description;
        this.price = price;
        this.iconResourceId = iconResourceId;       
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public int getIconResourceId() {
        return iconResourceId;
    }
} 