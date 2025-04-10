package com.example.Wandr.Adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.Wandr.Fragments.UploadActivityFragment;
import com.example.Wandr.Fragments.UploadItineraryFragment;

public class UploadPagerAdapter extends FragmentStateAdapter {
    private static final int TAB_COUNT = 2;
    private static final int CONTENT_TAB = 0;
    private static final int ITINERARY_TAB = 1;

    public UploadPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case CONTENT_TAB:
                return new UploadActivityFragment();
            case ITINERARY_TAB:
                return new UploadItineraryFragment();
            default:
                return new UploadActivityFragment();
        }
    }

    @Override
    public int getItemCount() {
        return TAB_COUNT;
    }
}