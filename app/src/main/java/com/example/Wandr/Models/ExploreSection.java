package com.example.Wandr.Models;

import java.util.ArrayList;
import java.util.List;

public class ExploreSection {
    private String title;
    private List<ActivityItem> items;

    public ExploreSection(String title) {
        this.title = title;
        this.items = new ArrayList<>();
    }

    public ExploreSection(String title, List<ActivityItem> items) {
        this.title = title;
        this.items = items;
    }

    public String getTitle() {
        return title;
    }

    public List<ActivityItem> getItems() {
        return items;
    }

    public void addItem(ActivityItem item) {
        this.items.add(item);
    }
}