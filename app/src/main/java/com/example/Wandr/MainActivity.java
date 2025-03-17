package com.example.Wandr;

import android.annotation.SuppressLint;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.Wandr.databinding.ActivityMainBinding;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements SwipeGestureListener.SwipeCallback {

    ActivityMainBinding binding;
    private GestureDetector gestureDetector;

    private int currentFragmentIndex = 0;
    private boolean isOnUsersPage = false;
    private boolean doubleBackToExitPressedOnce = false;
    private final Runnable resetDoubleBackToExit = () -> doubleBackToExitPressedOnce = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Map<Integer, Integer> selectedIcons = new HashMap<Integer, Integer>() {{
        put(R.id.homePage, R.drawable.home_48px_filled);
        put(R.id.activityPage, R.drawable.search_48px_filled);
        put(R.id.uploadPage, R.drawable.add_48px_filled);
        put(R.id.shopPage, R.drawable.shopping_cart_48px_filled);
        put(R.id.profilePage, R.drawable.person_48px_filled);
    }};

    private final Map<Integer, Integer> unselectedIcons = new HashMap<Integer, Integer>() {{
        put(R.id.homePage, R.drawable.home_48px);
        put(R.id.activityPage, R.drawable.search_48px);
        put(R.id.uploadPage, R.drawable.add_48px);
        put(R.id.shopPage, R.drawable.shopping_cart_48px);
        put(R.id.profilePage, R.drawable.person_48px);
    }};

    private final Fragment[] fragments = {
            new HomePageFragment(),
            new ActivityPageFragment(),
            new UploadPageFragment(),
            new ShopPageFragment(),
            new ProfilePageFragment()
    };

    private final Fragment usersPageFragment = new UsersPageFragment();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        gestureDetector = new GestureDetector(this, new SwipeGestureListener(this));
        setupTouchListener();

        showFragment(fragments[currentFragmentIndex], false);
        updateBottomNavigationIcon(currentFragmentIndex);


        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if(isOnUsersPage) {
                    showHomeFragment();
                    return;
                }
                if (doubleBackToExitPressedOnce) {
                    finish();
                    return;
                }

                doubleBackToExitPressedOnce = true;
                Toast.makeText(MainActivity.this, "Press again to exit", Toast.LENGTH_SHORT).show();

                handler.postDelayed(resetDoubleBackToExit, 2000);
            }
        });

        // Bottom navigation setup
        binding.bottomNavigationView.setOnItemSelectedListener(item -> {
            if (isOnUsersPage) {
                showHomeFragment();
            }

            if (item.getItemId() == R.id.homePage) {
                currentFragmentIndex = 0;
            } else if (item.getItemId() == R.id.activityPage) {
                currentFragmentIndex = 1;
            } else if (item.getItemId() == R.id.uploadPage) {
                currentFragmentIndex = 2;
            } else if (item.getItemId() == R.id.shopPage) {
                currentFragmentIndex = 3;
            } else if (item.getItemId() == R.id.profilePage) {
                currentFragmentIndex = 4;
            }

            updateBottomNavigationIcon(currentFragmentIndex);
            showFragment(fragments[currentFragmentIndex], false);
            return true;
        });
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupTouchListener() {
        binding.frameLayout.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                v.performClick();
            }
            return gestureDetector.onTouchEvent(event);
        });
    }

    private void updateBottomNavigationIcon(int fragmentIndex) {
        int[] itemIds = {R.id.homePage, R.id.activityPage, R.id.uploadPage, R.id.shopPage, R.id.profilePage};
        for (int i = 0; i < itemIds.length; i++) {
            int itemId = itemIds[i];
            Drawable icon;
            if (i == fragmentIndex) {
                icon = AppCompatResources.getDrawable(this, selectedIcons.get(itemId));
            } else {
                icon = AppCompatResources.getDrawable(this, unselectedIcons.get(itemId));
            }
            binding.bottomNavigationView.getMenu().findItem(itemId).setIcon(icon);
        }
    }

    /**
     * Show a fragment with optional slide animation
     */
    private void showFragment(Fragment fragment, boolean animate) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();

        if (animate) {
            if (isOnUsersPage) {
                // Animation for returning from users page
                transaction.setCustomAnimations(
                        R.anim.slide_in_right,
                        R.anim.slide_out_left
                );
            } else {
                // Animation for going to users page
                transaction.setCustomAnimations(
                        R.anim.slide_in_left,
                        R.anim.slide_out_right
                );
            }
        }

        transaction.replace(R.id.frameLayout, fragment);
        transaction.commit();
    }

    /**
     * Navigate to the users page
     */
    private void showUsersPage() {
        if (!isOnUsersPage && currentFragmentIndex == 0) {
            // Hide bottom navigation
            binding.bottomNavigationView.setVisibility(View.GONE);
            isOnUsersPage = true;

            // Show users fragment with animation
            showFragment(usersPageFragment, true);
        }
    }

    /**
     * Navigate back to the home fragment
     */
    private void showHomeFragment() {
        if (isOnUsersPage) {
            // Show bottom navigation
            binding.bottomNavigationView.setVisibility(View.VISIBLE);
            isOnUsersPage = false;
            currentFragmentIndex = 0;

            // Show home fragment with animation
            showFragment(fragments[0], true);
            binding.bottomNavigationView.setSelectedItemId(R.id.homePage);
        }
    }

    // SwipeGestureListener.SwipeCallback implementation
    @Override
    public void onSwipeRight() {
        // If on home page, show users page
        if (isOnUsersPage) {
            showHomeFragment();
        }
    }

    @Override
    public void onSwipeLeft() {
        // If on users page, go back to home
        if (currentFragmentIndex == 0 && !isOnUsersPage) {
            showUsersPage();
        }
    }
}