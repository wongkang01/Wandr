package com.example.Wandr.Builder;

import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;

import androidx.fragment.app.Fragment;

import com.example.Wandr.Fragments.ActivityPageFragment;
import com.example.Wandr.Fragments.HomePageFragment;
import com.example.Wandr.Fragments.ProfilePageFragment;
import com.example.Wandr.R;
import com.example.Wandr.Fragments.ShopPageFragment;
import com.example.Wandr.Fragments.UploadPageFragment;
import com.example.Wandr.Fragments.UsersPageFragment;

import java.util.HashMap;
import java.util.Map;

public class MainActivityBuilder {
    private int currentFragmentIndex;
    private GestureDetector gestureDetector;
    private boolean isOnUsersPage;
    private boolean doubleBackToExitPressedOnce;
    private Runnable resetDoubleBackToExit;
    private Handler handler;

    private Map<Integer, Integer> selectedIcons;

    private  Map<Integer, Integer> unselectedIcons;

    private Fragment[] fragments;

    private final Fragment usersPageFragment = new UsersPageFragment();

    public MainActivityBuilder() {
        this.currentFragmentIndex = 0;
        this.isOnUsersPage = false;
        this.doubleBackToExitPressedOnce = false;
        this.resetDoubleBackToExit = () -> doubleBackToExitPressedOnce = false;
        this.handler = new Handler(Looper.getMainLooper());
        this.selectedIcons = new HashMap<Integer, Integer>() {{
            put(R.id.homePage, R.drawable.home_48px_filled);
            put(R.id.activityPage, R.drawable.search_48px_filled);
            put(R.id.uploadPage, R.drawable.add_48px_filled);
            put(R.id.shopPage, R.drawable.shopping_cart_48px_filled);
            put(R.id.profilePage, R.drawable.person_48px_filled);
        }};
        this.unselectedIcons = new HashMap<Integer, Integer>() {{
            put(R.id.homePage, R.drawable.home_48px);
            put(R.id.activityPage, R.drawable.search_48px);
            put(R.id.uploadPage, R.drawable.add_48px);
            put(R.id.shopPage, R.drawable.shopping_cart_48px);
            put(R.id.profilePage, R.drawable.person_48px);
        }};
        this.fragments = new Fragment[]{
                new HomePageFragment(),
                new ActivityPageFragment(),
                new UploadPageFragment(),
                new ShopPageFragment(),
                new ProfilePageFragment()
        };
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

    public void setCurrentFragmentIndex(int currentFragmentIndex) {
        this.currentFragmentIndex = currentFragmentIndex;
    }

    public void setGestureDetector(GestureDetector gestureDetector) {
        this.gestureDetector = gestureDetector;
    }

    public void setOnUsersPage(boolean onUsersPage) {
        isOnUsersPage = onUsersPage;
    }

    public void setDoubleBackToExitPressedOnce(boolean doubleBackToExitPressedOnce) {
        this.doubleBackToExitPressedOnce = doubleBackToExitPressedOnce;
    }

    public void setResetDoubleBackToExit(Runnable resetDoubleBackToExit) {
        this.resetDoubleBackToExit = resetDoubleBackToExit;
    }

    public void setHandler(Handler handler) {
        this.handler = handler;
    }

    public void setSelectedIcons(Map<Integer, Integer> selectedIcons) {
        this.selectedIcons = selectedIcons;
    }

    public void setUnselectedIcons(Map<Integer, Integer> unselectedIcons) {
        this.unselectedIcons = unselectedIcons;
    }

    public void setFragments(Fragment[] fragments) {
        this.fragments = fragments;
    }
}
