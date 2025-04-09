package com.example.Wandr.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;

import androidx.activity.OnBackPressedCallback;
import androidx.fragment.app.Fragment;

import com.example.Wandr.R;
import com.example.Wandr.config.AppConfig;
import com.example.Wandr.core.BaseActivity;
import com.example.Wandr.Fragments.*;
import com.example.Wandr.navigation.MainNavigationManager;
import com.example.Wandr.navigation.NavigationItem;
import com.example.Wandr.navigation.NavigationListener;
import com.example.Wandr.navigation.NavigationManager;
import com.example.Wandr.utils.SwipeGestureListener;
import com.example.Wandr.databinding.ActivityMainBinding;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends BaseActivity implements SwipeGestureListener.SwipeCallback, NavigationListener {
    private ActivityMainBinding binding;
    private NavigationManager navigationManager;
    private GestureDetector gestureDetector;
    private NavigationItem currentItem;

    @Override
    protected void initializeViews() {
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        rootView = binding.getRoot();
        setContentView(rootView);

        if (!isUserAuthenticated()) {
            navigateToLanding();
            return;
        }

        setupNavigation();
        setupGestureDetector();
        setupBackButtonHandler();
        setupBottomNavigation();
    }

    @Override
    protected void setupWindowInsets() {
        setupSystemBars(rootView);
    }

    private boolean isUserAuthenticated() {
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        return mAuth.getUid() != null;
    }

    private void navigateToLanding() {
        Intent intent = new Intent(this, LandingActivity.class);
        startActivity(intent);
        finish();
    }

    private void setupNavigation() {
        AppConfig appConfig = new AppConfig(this, binding.bottomNavigationView);
        appConfig.setOnHomePage(true);
        navigationManager = new MainNavigationManager(appConfig);
        currentItem = NavigationItem.HOME;
        navigationManager.navigate(createFragment(currentItem.getIndex()), true);
        navigationManager.updateBottomNavigationIcon(currentItem.getIndex());
    }

    private void setupGestureDetector() {
        gestureDetector = new GestureDetector(this, new SwipeGestureListener(this));
        binding.frameLayout.getRootView().setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                v.performClick();
            }
            return gestureDetector.onTouchEvent(event);
        });
    }

    private void setupBackButtonHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                navigationManager.handleBackPress();
            }
        });
    }

    private void setupBottomNavigation() {
        binding.bottomNavigationView.setOnItemSelectedListener(item -> {
            NavigationItem newItem = NavigationItem.fromMenuItemId(item.getItemId());
            if (newItem != currentItem) {
                currentItem = newItem;
                navigationManager.navigate(createFragment(newItem.getIndex()), true);
                navigationManager.updateBottomNavigationIcon(newItem.getIndex());
            }
            return true;
        });
    }

    @Override
    public void onSwipeLeft() {
        if (currentItem != NavigationItem.HOME) {
            NavigationItem nextItem = NavigationItem.fromIndex(currentItem.getIndex() + 1);
            if (nextItem != currentItem) {
                currentItem = nextItem;
                navigationManager.navigate(createFragment(nextItem.getIndex()), true);
                navigationManager.updateBottomNavigationIcon(nextItem.getIndex());
            }
        }
    }

    @Override
    public void onSwipeRight() {
        // If we're on HomePageFragment, let the fragment handle the swipe
        if (currentItem == NavigationItem.HOME) {
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.frameLayout);
            if (currentFragment instanceof HomePageFragment) {
                ((HomePageFragment) currentFragment).onSwipeRight();
                return;
            }
        }

        // Otherwise handle navigation between bottom nav items
        if (currentItem != NavigationItem.HOME) {
            NavigationItem prevItem = NavigationItem.fromIndex(currentItem.getIndex() - 1);
            if (prevItem != currentItem) {
                currentItem = prevItem;
                navigationManager.navigate(createFragment(prevItem.getIndex()), true);
                navigationManager.updateBottomNavigationIcon(prevItem.getIndex());
            }
        }
    }

    @Override
    public void onFragmentChanged(int newFragmentIndex) {
        currentItem = NavigationItem.fromIndex(newFragmentIndex);
    }

    /**
     * Creates a fragment based on the provided index
     *
     * @param index The index of the fragment to create
     * @return The created fragment
     */
    private Fragment createFragment(int index) {
        switch (index) {
            case 0:
                return new HomePageFragment();
            case 1:
                return new ExploreContainerFragment();
            case 2:
                return new UploadPageFragment();
            case 3:
                return new ShopPageFragment();
            case 4:
                return new ProfilePageFragment();
            default:
                return new HomePageFragment();
        }
    }
}