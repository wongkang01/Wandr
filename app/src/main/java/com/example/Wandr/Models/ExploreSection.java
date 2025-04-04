package com.example.Wandr.Models;

import java.util.List;

public class ExploreSection<T extends ItemInterface> {
    private String title;
    private List<ActivityItem> activities;

    public ExploreSection(String title, List<ActivityItem> activities) {
        this.title = title;
        this.activities = activities;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
  
    public List<ActivityItem> getActivities() {
        return activities;
    }

    public void setActivities(List<ActivityItem> activities) {
        this.activities = activities;
    }
}