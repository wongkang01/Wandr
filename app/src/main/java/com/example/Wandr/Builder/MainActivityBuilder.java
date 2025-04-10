package com.example.Wandr.Builder;

import android.os.Handler;
import android.os.Looper;
import androidx.fragment.app.Fragment;
import com.example.Wandr.Fragments.*;
import com.example.Wandr.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.HashMap;
import java.util.Map;

public class MainActivityBuilder {
    private int currentFragmentIndex;
    private boolean isOnUsersPage;
    private boolean doubleBackToExitPressedOnce;
    private Runnable resetDoubleBackToExit;
    private Handler handler;
    private Map<Integer, Integer> selectedIcons;
    private Map<Integer, Integer> unselectedIcons;
    private Fragment[] fragments;
    private final Fragment usersPageFragment;
    private BottomNavigationView bottomNavigationView;

    public MainActivityBuilder() {
        this.currentFragmentIndex = 0;
        this.isOnUsersPage = false;
        this.doubleBackToExitPressedOnce = false;
        this.resetDoubleBackToExit = () -> doubleBackToExitPressedOnce = false;
        this.handler = new Handler(Looper.getMainLooper());
        this.selectedIcons = initializeSelectedIcons();
        this.unselectedIcons = initializeUnselectedIcons();
        this.fragments = initializeFragments();
        this.usersPageFragment = new UsersPageFragment();
    }

    private Map<Integer, Integer> initializeSelectedIcons() {
        Map<Integer, Integer> icons = new HashMap<>();
        icons.put(R.id.homePage, R.drawable.home_48px_filled);
        icons.put(R.id.activityPage, R.drawable.search_48px_filled);
        icons.put(R.id.uploadPage, R.drawable.add_48px_filled);
        icons.put(R.id.shopPage, R.drawable.shopping_cart_48px_filled);
        icons.put(R.id.profilePage, R.drawable.person_48px_filled);
        return icons;
    }

    private Map<Integer, Integer> initializeUnselectedIcons() {
        Map<Integer, Integer> icons = new HashMap<>();
        icons.put(R.id.homePage, R.drawable.home_48px);
        icons.put(R.id.activityPage, R.drawable.search_48px);
        icons.put(R.id.uploadPage, R.drawable.add_48px);
        icons.put(R.id.shopPage, R.drawable.shopping_cart_48px);
        icons.put(R.id.profilePage, R.drawable.person_48px);
        return icons;
    }

    private Fragment[] initializeFragments() {
        return new Fragment[]{
            new HomePageFragment(),
            new ExplorePageFragment(),
            new UploadActivityFragment(),
            new ShopPageFragment(),
            new ProfilePageFragment()
        };
    }

    public MainActivityBuilder setBottomNavigationView(BottomNavigationView view) {
        this.bottomNavigationView = view;
        return this;
    }

    public BottomNavigationView getBottomNavigationView() {
        return bottomNavigationView;
    }

    public int getCurrentFragmentIndex() {
        return currentFragmentIndex;
    }

    public boolean isOnUsersPage() {
        return isOnUsersPage;
    }

    public boolean isDoubleBackToExitPressedOnce() {
        return doubleBackToExitPressedOnce;
    }

    public Runnable getResetDoubleBackToExit() {
        return resetDoubleBackToExit;
    }

    public Handler getHandler() {
        return handler;
    }

    public Map<Integer, Integer> getSelectedIcons() {
        return selectedIcons;
    }

    public Map<Integer, Integer> getUnselectedIcons() {
        return unselectedIcons;
    }

    public Fragment[] getFragments() {
        return fragments;
    }

    public Fragment getUsersPageFragment() {
        return usersPageFragment;
    }

    public MainActivityBuilder setCurrentFragmentIndex(int index) {
        this.currentFragmentIndex = index;
        return this;
    }

    public MainActivityBuilder setOnUsersPage(boolean onUsersPage) {
        this.isOnUsersPage = onUsersPage;
        return this;
    }

    public MainActivityBuilder setDoubleBackToExitPressedOnce(boolean pressed) {
        this.doubleBackToExitPressedOnce = pressed;
        return this;
    }
}
