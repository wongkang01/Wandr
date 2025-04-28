package com.example.Wandr.navigation;

import androidx.fragment.app.Fragment;

public interface NavigationManager {
    void navigate(Fragment fragment, boolean animate);
    void updateBottomNavigationIcon(int fragmentIndex);
    void handleBackPress();
    void setOnNavigationListener(NavigationListener listener);
} 