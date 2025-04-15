package com.example.Wandr.config;

import com.example.Wandr.R;
import com.example.Wandr.navigation.NavigationItem;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class AppConfig {
    private static final Map<Integer, Integer> SELECTED_ICONS = new HashMap<>();
    private static final Map<Integer, Integer> UNSELECTED_ICONS = new HashMap<>();
    
    static {
        initializeIcons();
    }

    private static final String token = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJLRTFwdDJhcVlZaHRYb05QeE9HVUxYM2ZuNVgyIiwiZW1haWwiOiJ3b25uYXR1bjEwQGdtYWlsLmNvbSJ9.Vetno3kTuQxE_ZxvlVD3qWPYo-iWl0GQ_A9gguacb00";

    public static String getToken() {
        return token;
    }

    private static final String API_URL = "http://34.87.159.201:8080";

    private static void initializeIcons() {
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

    public static String getApiUrl() {
        return API_URL;
    }

    public static Map<Integer, Integer> getSelectedIcons() {
        return new HashMap<>(SELECTED_ICONS);
    }

    public static Map<Integer, Integer> getUnselectedIcons() {
        return new HashMap<>(UNSELECTED_ICONS);
    }
} 