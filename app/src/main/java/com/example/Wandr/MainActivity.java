package com.example.Wandr;

import android.annotation.SuppressLint;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.example.Wandr.Builder.MainActivityBuilder;
import com.example.Wandr.Utils.SwipeGestureListener;
import com.example.Wandr.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity implements SwipeGestureListener.SwipeCallback {

    ActivityMainBinding binding;
    MainActivityBuilder builder = new MainActivityBuilder();
    private GestureDetector gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        gestureDetector = new GestureDetector(this, new SwipeGestureListener(this));
        setupTouchListener();



        showFragment(builder.getFragments()[builder.getCurrentFragmentIndex()], false);
        updateBottomNavigationIcon(builder.getCurrentFragmentIndex());


        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if(builder.isOnUsersPage()) {
                    showHomeFragment();
                    return;
                }
                if (builder.isDoubleBackToExitPressedOnce()) {
                    finish();
                    return;
                }

                builder.setDoubleBackToExitPressedOnce(true);
                Toast.makeText(MainActivity.this, "Press again to exit", Toast.LENGTH_SHORT).show();

                builder.getHandler().postDelayed(builder.getResetDoubleBackToExit(), 2000);
            }
        });
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0); // Only apply top padding
            return insets;
        });

        // Bottom navigation setup
        binding.bottomNavigationView.setOnItemSelectedListener(item -> {
            if (builder.isOnUsersPage()) {
                showHomeFragment();
            }

            if (item.getItemId() == R.id.homePage) {
                builder.setCurrentFragmentIndex(0);
            } else if (item.getItemId() == R.id.activityPage) {
                builder.setCurrentFragmentIndex(1);
            } else if (item.getItemId() == R.id.uploadPage) {
                builder.setCurrentFragmentIndex(2);
            } else if (item.getItemId() == R.id.shopPage) {
                builder.setCurrentFragmentIndex(3);
            } else if (item.getItemId() == R.id.profilePage) {
                builder.setCurrentFragmentIndex(4);
            }

            updateBottomNavigationIcon(builder.getCurrentFragmentIndex());
            showFragment(builder.getFragments()[builder.getCurrentFragmentIndex()], false);
            return true;
        });
    }

    private void setupTouchListener() {
        binding.frameLayout.getRootView().setOnTouchListener((v, event) -> {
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
                icon = AppCompatResources.getDrawable(this, builder.getSelectedIcons().get(itemId));
            } else {
                icon = AppCompatResources.getDrawable(this, builder.getUnselectedIcons().get(itemId));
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
            if (builder.isOnUsersPage()) {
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
        if (!builder.isOnUsersPage() && builder.getCurrentFragmentIndex() == 0) {
            // Hide bottom navigation
            binding.bottomNavigationView.setVisibility(View.GONE);
            builder.setOnUsersPage(true);

            // Show users fragment with animation
            showFragment(builder.getUsersPageFragment(), true);
        }
    }

    /**
     * Navigate back to the home fragment
     */
    private void showHomeFragment() {
        if (builder.isOnUsersPage()) {
            // Show bottom navigation
            binding.bottomNavigationView.setVisibility(View.VISIBLE);
            builder.setOnUsersPage(false);
            builder.setCurrentFragmentIndex(0);

            // Show home fragment with animation
            showFragment(builder.getFragments()[0], true);
            binding.bottomNavigationView.setSelectedItemId(R.id.homePage);
        }
    }

    // SwipeGestureListener.SwipeCallback implementation
    @Override
    public void onSwipeRight() {
        // If on home page, show users page
        if (builder.isOnUsersPage()) {
            showHomeFragment();
        }
    }

    @Override
    public void onSwipeLeft() {
        // If on users page, go back to home
        if (builder.getCurrentFragmentIndex() == 0 && !builder.isOnUsersPage()) {
            showUsersPage();
        }
    }


    private boolean onTouch(View v, MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP) {
            v.performClick();
        }
        return gestureDetector.onTouchEvent(event);
    }
}