package com.example.Wandr.navigation;

import android.graphics.drawable.Drawable;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.Wandr.R;
import com.example.Wandr.config.AppConfig;
import com.google.android.material.navigation.NavigationBarView;

import java.util.Map;

public class MainNavigationManager implements NavigationManager {
    private final Map<Integer, Integer> selectedIcons;
    private final Map<Integer, Integer> unselectedIcons;
    private NavigationListener navigationListener;
    private final AppConfig appConfig;

    public MainNavigationManager(AppConfig appConfig) {
        this.appConfig = appConfig;
        this.selectedIcons = appConfig.getSelectedIcons();
        this.unselectedIcons = appConfig.getUnselectedIcons();
    }

    @Override
    public void navigate(Fragment fragment, boolean animate) {
        FragmentTransaction transaction = appConfig.getActivity().getSupportFragmentManager().beginTransaction();

        if (animate) {
            if (appConfig.isOnHomePage()) {
                transaction.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left);
            } else {
                transaction.setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_right);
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
            Drawable icon = AppCompatResources.getDrawable(appConfig.getActivity(), i == fragmentIndex ? selectedIcons.get(itemId) : unselectedIcons.get(itemId));
            appConfig.getBottomNavigationView().getMenu().findItem(itemId).setIcon(icon);
        }
    }

    @Override
    public void handleBackPress() {
        if (appConfig.isDoubleBackToExitPressedOnce()) {
            appConfig.getActivity().finish();
            return;
        }

        appConfig.setDoubleBackToExitPressedOnce(true);
        Toast.makeText(appConfig.getActivity(), "Press again to exit", Toast.LENGTH_SHORT).show();
        Runnable resetDoubleBackToExit = () -> appConfig.setDoubleBackToExitPressedOnce(false);

        appConfig.getActivity().getWindow().getDecorView().postDelayed(resetDoubleBackToExit, appConfig.BACK_PRESS_DELAY);

        if (navigationListener != null) {
            navigationListener.onBackPressed();
        }
    }
} 