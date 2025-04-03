package com.example.Wandr.navigation;

import android.graphics.drawable.Drawable;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.example.Wandr.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.Map;

public class MainNavigationManager implements NavigationManager {
    private final AppCompatActivity activity;
    private final BottomNavigationView bottomNavigationView;
    private final Map<Integer, Integer> selectedIcons;
    private final Map<Integer, Integer> unselectedIcons;
    private NavigationListener navigationListener;
    private boolean isOnUsersPage;
    private boolean doubleBackToExitPressedOnce;
    private final Runnable resetDoubleBackToExit;

    public MainNavigationManager(AppCompatActivity activity, 
                               BottomNavigationView bottomNavigationView,
                               Map<Integer, Integer> selectedIcons,
                               Map<Integer, Integer> unselectedIcons) {
        this.activity = activity;
        this.bottomNavigationView = bottomNavigationView;
        this.selectedIcons = selectedIcons;
        this.unselectedIcons = unselectedIcons;
        this.resetDoubleBackToExit = () -> doubleBackToExitPressedOnce = false;
    }

    @Override
    public void navigate(Fragment fragment, boolean animate) {
        FragmentTransaction transaction = activity.getSupportFragmentManager().beginTransaction();

        if (animate) {
            if (isOnUsersPage) {
                transaction.setCustomAnimations(
                    R.anim.slide_in_right,
                    R.anim.slide_out_left
                );
            } else {
                transaction.setCustomAnimations(
                    R.anim.slide_in_left,
                    R.anim.slide_out_right
                );
            }
        }

        transaction.replace(R.id.frameLayout, fragment);
        transaction.commit();
    }

    @Override
    public void updateBottomNavigationIcon(int fragmentIndex) {
        int[] itemIds = {R.id.homePage, R.id.activityPage, R.id.uploadPage, R.id.shopPage, R.id.profilePage};
        for (int i = 0; i < itemIds.length; i++) {
            int itemId = itemIds[i];
            Drawable icon = AppCompatResources.getDrawable(activity, 
                i == fragmentIndex ? selectedIcons.get(itemId) : unselectedIcons.get(itemId));
            bottomNavigationView.getMenu().findItem(itemId).setIcon(icon);
        }
    }

    @Override
    public void handleBackPress() {
        if (doubleBackToExitPressedOnce) {
            activity.finish();
            return;
        }

        doubleBackToExitPressedOnce = true;
        Toast.makeText(activity, "Press again to exit", Toast.LENGTH_SHORT).show();

        activity.getWindow().getDecorView().postDelayed(resetDoubleBackToExit, 2000);
        
        if (navigationListener != null) {
            navigationListener.onBackPressed();
        }
    }

    @Override
    public void setOnNavigationListener(NavigationListener listener) {
        this.navigationListener = listener;
    }

    public void setOnUsersPage(boolean onUsersPage) {
        this.isOnUsersPage = onUsersPage;
    }
} 