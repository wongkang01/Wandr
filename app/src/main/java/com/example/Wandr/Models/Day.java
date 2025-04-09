package com.example.Wandr.Models;

import java.util.ArrayList;
import java.util.List;

public class Day {
    private int dayNumber;
    private List<ActivityItem> activities;

    public Day(int dayNumber, List<ActivityItem> activities) {
        this.dayNumber = dayNumber;
        this.activities = activities != null ? activities : new ArrayList<>();
    }

    public int getDayNumber() {
        return dayNumber;
    }

    public void setDayNumber(int dayNumber) {
        this.dayNumber = dayNumber;
    }

    public List<ActivityItem> getActivities() {
        return activities;
    }

    public void setActivities(List<ActivityItem> activities) {
        this.activities = activities;
    }

    public void addActivity(ActivityItem activity) {
        activities.add(activity);
    }

    public void removeActivity(ActivityItem activity) {
        activities.remove(activity);
    }
} 