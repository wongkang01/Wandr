package com.example.Wandr.config;

import androidx.appcompat.app.AppCompatActivity;

import com.example.Wandr.R;
import com.example.Wandr.navigation.NavigationItem;
import com.google.android.material.navigation.NavigationBarView;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class AppConfig {
    private final Map<Integer, Integer> SELECTED_ICONS = new HashMap<>();
    private final Map<Integer, Integer> UNSELECTED_ICONS = new HashMap<>();
    private final AppCompatActivity activity;
    private final NavigationBarView bottomNavigationView;
    private boolean doubleBackToExitPressedOnce;
    private boolean isOnHomePage;
    public AppConfig(AppCompatActivity activity, NavigationBarView bottomNavigationView) {
        this.activity = activity;
        this.bottomNavigationView = bottomNavigationView;
        this.isOnHomePage = false;
        this.doubleBackToExitPressedOnce = false;
        initializeIcons();
    }


    private void initializeIcons() {
        // Home
        SELECTED_ICONS.put(NavigationItem.HOME.getMenuItemId(), R.drawable.home_48px_filled);
        UNSELECTED_ICONS.put(NavigationItem.HOME.getMenuItemId(), R.drawable.home_48px);

        // Activity
        SELECTED_ICONS.put(NavigationItem.EXPLORE.getMenuItemId(), R.drawable.search_48px_filled);
        UNSELECTED_ICONS.put(NavigationItem.EXPLORE.getMenuItemId(), R.drawable.search_48px);

        // Upload
        SELECTED_ICONS.put(NavigationItem.UPLOAD.getMenuItemId(), R.drawable.add_48px_filled);
        UNSELECTED_ICONS.put(NavigationItem.UPLOAD.getMenuItemId(), R.drawable.add_48px);

        // Shop
        SELECTED_ICONS.put(NavigationItem.SHOP.getMenuItemId(), R.drawable.shopping_cart_48px_filled);
        UNSELECTED_ICONS.put(NavigationItem.SHOP.getMenuItemId(), R.drawable.shopping_cart_48px);

        // Profile
        SELECTED_ICONS.put(NavigationItem.PROFILE.getMenuItemId(), R.drawable.person_48px_filled);
        UNSELECTED_ICONS.put(NavigationItem.PROFILE.getMenuItemId(), R.drawable.person_48px);
    }

    public Map<Integer, Integer> getSelectedIcons() {
        return new HashMap<>(SELECTED_ICONS);
    }

    public Map<Integer, Integer> getUnselectedIcons() {
        return new HashMap<>(UNSELECTED_ICONS);
    }

    public final int BACK_PRESS_DELAY = 2000;

    public boolean isOnHomePage() {
        return isOnHomePage;
    }

    public void setOnHomePage(boolean onHomePage) {
        this.isOnHomePage = onHomePage;
    }

    public void setDoubleBackToExitPressedOnce(boolean doubleBackToExitPressedOnce) {
        this.doubleBackToExitPressedOnce = doubleBackToExitPressedOnce;
    }

    public boolean isDoubleBackToExitPressedOnce() {
        return doubleBackToExitPressedOnce;
    }

    public NavigationBarView getBottomNavigationView() {
        return bottomNavigationView;
    }
    public AppCompatActivity getActivity() {
        return activity;
    }

} 