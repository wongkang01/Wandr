package com.example.Wandr;

import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.Wandr.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    ActivityMainBinding binding;
    private GestureDetector gestureDetector;

    private int currentFragmentIndex = 0;

    private final Fragment[] fragments = {
            new HomePageFragment(),
            new ActivityPageFragment(),
            new UploadPageFragment(),
            new ShopPageFragment(),
            new ProfilePageFragment()
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        replaceFragment(fragments[currentFragmentIndex], false, false);

        binding.bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.homePage) {
                currentFragmentIndex = 0;
                replaceFragment(fragments[currentFragmentIndex], false, false);
            } else if (item.getItemId() == R.id.activityPage) {
                currentFragmentIndex = 1;
                replaceFragment(fragments[currentFragmentIndex], false, false);
            } else if (item.getItemId() == R.id.uploadPage) {
                currentFragmentIndex = 2;
                replaceFragment(fragments[currentFragmentIndex], false, false);
            } else if (item.getItemId() == R.id.shopPage) {
                currentFragmentIndex = 3;
                replaceFragment(fragments[currentFragmentIndex], false, false);
            } else if (item.getItemId() == R.id.profilePage) {
                currentFragmentIndex = 4;
                replaceFragment(fragments[currentFragmentIndex], false, false);
            }
            return true;
        });

        // implements SwipeGestureListener
        gestureDetector = new GestureDetector(this, new SwipeGestureListener() {
            @Override
            public void onSwipeLeft() {
                if (currentFragmentIndex < fragments.length - 1) {
                    currentFragmentIndex++;
                    replaceFragment(fragments[currentFragmentIndex], true, true);  // Use animation for swipe
                    // Update the icon at navbar
                    updateBottomNavigation();
                }
            }

            @Override
            public void onSwipeRight() {
                if (currentFragmentIndex > 0) {
                    currentFragmentIndex--;
                    replaceFragment(fragments[currentFragmentIndex], false, true);  // Use animation for swipe

                    updateBottomNavigation();
                }
            }
        });

        // Set up touch listener for the frame layout to detect swipes
        binding.frameLayout.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                // Only consume the event if the gesture detector handles it
                boolean handled = gestureDetector.onTouchEvent(event);
                return handled;
            }
        });
    }

    private void updateBottomNavigation() {
        int[] menuItems = {
                R.id.homePage,
                R.id.activityPage,
                R.id.uploadPage,
                R.id.shopPage,
                R.id.profilePage
        };

        if (currentFragmentIndex >= 0 && currentFragmentIndex < menuItems.length) {
            binding.bottomNavigationView.setSelectedItemId(menuItems[currentFragmentIndex]);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return gestureDetector.onTouchEvent(event) || super.onTouchEvent(event);
    }

    private void replaceFragment(Fragment fragment, boolean swipeRight, boolean animate) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();

        if (animate) {
            if (swipeRight) {
                fragmentTransaction.setCustomAnimations(
                        R.anim.slide_in_right,
                        R.anim.slide_out_left
                );
            } else {
                fragmentTransaction.setCustomAnimations(
                        R.anim.slide_in_left,
                        R.anim.slide_out_right
                );
            }
        }

        fragmentTransaction.replace(R.id.frameLayout, fragment);
        fragmentTransaction.commit();
    }
}