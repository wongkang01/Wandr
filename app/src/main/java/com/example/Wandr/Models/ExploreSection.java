package com.example.Wandr.Models;

import java.util.List;

public class ExploreSection {
    private String title;
    private List<ActivityItem> items;

    public ExploreSection(String title, List<ActivityItem> items) {
        this.title = title;
        this.items = items;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<ActivityItem> getItems() {
        return items;
    }

    public void setItems(List<ActivityItem> items) {
        this.items = items;
    }
} 