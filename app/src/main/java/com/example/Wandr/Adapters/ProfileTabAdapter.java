package com.example.Wandr.Adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.Wandr.Fragments.ActivitiesFragment;
import com.example.Wandr.Fragments.ItinerariesFragment;
import com.example.Wandr.Fragments.MyTripsFragment;
import com.example.Wandr.Fragments.SavedFragment;

public class ProfileTabAdapter extends FragmentStateAdapter {
    private final boolean showAllTabs;

    public ProfileTabAdapter(@NonNull FragmentActivity fragmentActivity, boolean showAllTabs) {
        super(fragmentActivity);
        this.showAllTabs = showAllTabs;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (!showAllTabs) {
            // Only Activities and Itineraries for other users
            switch (position) {
                case 0:
                    return new ActivitiesFragment();
                case 1:
                default:
                    return new ItinerariesFragment();
            }
        } else {
            // All tabs for user's own profile
            switch (position) {
                case 0:
                    return new ActivitiesFragment();
                case 1:
                    return new ItinerariesFragment();
                case 2:
                    return new MyTripsFragment();
                case 3:
                default:
                    return new SavedFragment();
            }
        }
    }

    @Override
    public int getItemCount() {
        return showAllTabs ? 4 : 2; // 4 tabs for user's profile, 2 tabs for other users
    }
} 