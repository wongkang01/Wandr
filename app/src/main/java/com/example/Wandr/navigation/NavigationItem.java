package com.example.Wandr.navigation;

import com.example.Wandr.R;

public enum NavigationItem {
    HOME(R.id.homePage, 0),
    EXPLORE(R.id.activityPage, 1),
    UPLOAD(R.id.uploadPage, 2),
    SHOP(R.id.shopPage, 3),
    PROFILE(R.id.profilePage, 4);

    private final int menuItemId;
    private final int index;

    NavigationItem(int menuItemId, int index) {
        this.menuItemId = menuItemId;
        this.index = index;
    }

    public int getMenuItemId() {
        return menuItemId;
    }

    public int getIndex() {
        return index;
    }

    public static NavigationItem fromMenuItemId(int menuItemId) {
        for (NavigationItem item : values()) {
            if (item.menuItemId == menuItemId) {
                return item;
            }
        }
        return HOME;
    }

    public static NavigationItem fromIndex(int index) {
        for (NavigationItem item : values()) {
            if (item.index == index) {
                return item;
            }
        }
        return HOME;
    }
} 