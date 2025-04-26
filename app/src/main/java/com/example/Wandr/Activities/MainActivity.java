package com.example.Wandr.Activities;

import android.content.Intent;
import android.view.GestureDetector;

import androidx.activity.OnBackPressedCallback;
import androidx.fragment.app.Fragment;

import com.example.Wandr.Fragments.ExploreContainerFragment;
import com.example.Wandr.Fragments.HomePageFragment;
import com.example.Wandr.Fragments.ProfilePageFragment;
import com.example.Wandr.Fragments.ShopPageFragment;
import com.example.Wandr.Fragments.UploadActivityFragment;
import com.example.Wandr.R;
import com.example.Wandr.config.AppConfig;
import com.example.Wandr.config.AppConfigNew;
import com.example.Wandr.core.BaseActivity;
import com.example.Wandr.databinding.ActivityMainBinding;
import com.example.Wandr.navigation.MainNavigationManager;
import com.example.Wandr.navigation.NavigationItem;
import com.example.Wandr.navigation.NavigationListener;
import com.example.Wandr.navigation.NavigationManager;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends BaseActivity implements NavigationListener {
    private ActivityMainBinding binding;
    private NavigationManager navigationManager;
    private NavigationItem currentItem;
    private final AppConfigNew appConfig = AppConfigNew.builder().initDefaults().build();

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
        navigationManager = new MainNavigationManager(
            this,
            binding.bottomNavigationView,
            appConfig.getSelectedIcons(),
            appConfig.getUnselectedIcons()
        );
        navigationManager.setOnNavigationListener(this);
        currentItem = NavigationItem.HOME;
        navigationManager.navigate(createFragment(currentItem.getIndex()), false);
        navigationManager.updateBottomNavigationIcon(currentItem.getIndex());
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
            int itemId = item.getItemId();

            // Special case for upload button
            if (itemId == R.id.uploadPage) {
                // Launch UploadPageActivity
                Intent intent = new Intent(this, UploadPageActivity.class);
                startActivity(intent);
                return false;
            }

            // Normal fragment navigation for other items
            NavigationItem newItem = NavigationItem.fromMenuItemId(itemId);
            if (newItem != currentItem) {
                currentItem = newItem;
                navigationManager.navigate(createFragment(newItem.getIndex()), false);
                navigationManager.updateBottomNavigationIcon(newItem.getIndex());
            }
            return true;
        });
    }

    @Override
    public void onFragmentChanged(int newFragmentIndex) {
        currentItem = NavigationItem.fromIndex(newFragmentIndex);
    }

    /**
     * Creates a fragment based on the provided index
     * @param index The index of the fragment to create
     * @return The created fragment
     */
    private Fragment createFragment(int index) {
        switch (index) {
            case 0: return new HomePageFragment();
            case 1: return new ExploreContainerFragment();
            case 2: return new UploadActivityFragment();
            case 3: return new ShopPageFragment();
            case 4: return new ProfilePageFragment();
            default: return new HomePageFragment();
        }
    }
}