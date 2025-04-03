package com.example.Wandr.Strategies;

import android.graphics.drawable.Drawable;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.example.Wandr.Builder.MainActivityBuilder;
import com.example.Wandr.R;

public class MainNavigationStrategy implements NavigationStrategy {
    private final AppCompatActivity activity;
    private final MainActivityBuilder builder;

    public MainNavigationStrategy(AppCompatActivity activity, MainActivityBuilder builder) {
        this.activity = activity;
        this.builder = builder;
    }

    @Override
    public void navigate(Fragment fragment, boolean animate) {
        FragmentTransaction transaction = activity.getSupportFragmentManager().beginTransaction();

        if (animate) {
            if (builder.isOnUsersPage()) {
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
            Drawable icon;
            if (i == fragmentIndex) {
                icon = AppCompatResources.getDrawable(activity, builder.getSelectedIcons().get(itemId));
            } else {
                icon = AppCompatResources.getDrawable(activity, builder.getUnselectedIcons().get(itemId));
            }
            builder.getBottomNavigationView().getMenu().findItem(itemId).setIcon(icon);
        }
    }

    @Override
    public void handleBackPress() {
        if (builder.isDoubleBackToExitPressedOnce()) {
            activity.finish();
            return;
        }

        builder.setDoubleBackToExitPressedOnce(true);
        Toast.makeText(activity, "Press again to exit", Toast.LENGTH_SHORT).show();

        builder.getHandler().postDelayed(builder.getResetDoubleBackToExit(), 2000);
    }
} 