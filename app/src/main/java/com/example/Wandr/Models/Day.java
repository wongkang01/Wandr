package com.example.Wandr.Models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Day implements Serializable {
    private int dayNumber;
    private List<ActivityItem> activities;

    public Day(int dayNumber) {
        this.dayNumber = dayNumber;
        this.activities = new ArrayList<>();
    }

    public Day(int dayNumber, List<ActivityItem> activities) {
        this.dayNumber = dayNumber;
        this.activities = activities != null ? new ArrayList<>(activities) : new ArrayList<>();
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
        this.activities = activities != null ? new ArrayList<>(activities) : new ArrayList<>();
    }

    public void addActivity(ActivityItem activity) {
        if (activities == null) {
            activities = new ArrayList<>();
        }
        activities.add(activity);
    }

    public void removeActivity(ActivityItem activity) {
        if (activities != null) {
            activities.remove(activity);
        }
    }
} 