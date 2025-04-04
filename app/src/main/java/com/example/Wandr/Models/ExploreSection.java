package com.example.Wandr.Models;

import java.util.List;

public class ExploreSection<T extends ItemInterface> {
    private String title;
    private List<T> items;

    public ExploreSection(String title, List<T> items) {
        this.title = title;
        this.items = items;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<T> getItems() {
        return items;
    }

    public void setItems(List<T> items) {
        this.items = items;
    }
}