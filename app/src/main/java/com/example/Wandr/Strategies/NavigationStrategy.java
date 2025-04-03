package com.example.Wandr.Strategies;

import androidx.fragment.app.Fragment;

public interface NavigationStrategy {
    void navigate(Fragment fragment, boolean animate);
    void updateBottomNavigationIcon(int fragmentIndex);
    void handleBackPress();
} 