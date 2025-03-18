package com.example.Wandr.interfaces;

import com.example.Wandr.model.ActivityModel;

public interface ActivityLoader {
    /**
     * Interface for loading activity data
     */
    void loadActivity(ActivityModel activity);

    /**
     * Interface method for handling activity actions
     */
    void onActivityAction(String actionType, ActivityModel activity);
}