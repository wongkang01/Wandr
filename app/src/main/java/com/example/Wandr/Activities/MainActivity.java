package com.example.Wandr.Activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.example.Wandr.Builder.MainActivityBuilder;
import com.example.Wandr.R;
import com.example.Wandr.Utils.SwipeGestureListener;
import com.example.Wandr.databinding.ActivityMainBinding;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity implements SwipeGestureListener.SwipeCallback {

    ActivityMainBinding binding;

    // Builder Design Pattern
    MainActivityBuilder builder = new MainActivityBuilder();
    private GestureDetector gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        String mSharedPrefFile = "com.example.Wandr";
        SharedPreferences mSharedPreferences = getSharedPreferences(mSharedPrefFile, MODE_PRIVATE);
        Log.d("MainActivity", mAuth.getUid() + "");
        if(mAuth.getUid() == null) {
            Intent intent = new Intent(this, LandingActivity.class);
            startActivity(intent);
            finish();
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        gestureDetector = new GestureDetector(this, new SwipeGestureListener(this));
        setupTouchListener();

        showFragment(builder.getFragments()[builder.getCurrentFragmentIndex()], false);
        updateBottomNavigationIcon(builder.getCurrentFragmentIndex());

        // Anonymous class for handling back button press using callback
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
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

        /* Set up bottom navigation */
        binding.bottomNavigationView.setOnItemSelectedListener(item -> {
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

    /**
     * Inner Class
     * Setup touch listener
     */
    private void setupTouchListener() {
        binding.frameLayout.getRootView().setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                v.performClick();
            }
            return gestureDetector.onTouchEvent(event);
        });
    }

    /**
     * Inner Class
     * Update the bottom navigation icon
     * @param fragmentIndex
     */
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
     * Inner Class
     * Show the fragment
     * @param fragment
     * @param animate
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

        // Use add instead of replace to maintain the back stack
        transaction.add(R.id.frameLayout, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    /**
     * Inner Class
     * Navigate to the activity page
     */
    private void showActivityPage() {
        Intent intent = new Intent(this, ActPageActivity.class);
        intent.putExtra("activity_id", "activity_1"); // Add a default activity ID
        startActivity(intent);
    }

    @Override
    public void onSwipeLeft() {
        // If on users page, go back to home
        if (builder.getCurrentFragmentIndex() == 0) {
            showActivityPage();
        }
    }

    @Override
    public void onSwipeRight() {

    }
}