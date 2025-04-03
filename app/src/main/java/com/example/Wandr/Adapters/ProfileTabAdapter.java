package com.example.Wandr.Adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.Wandr.Fragments.ProfileTabFragment;

public class ProfileTabAdapter extends FragmentStateAdapter {

    public ProfileTabAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // Create a new fragment instance based on position
        return ProfileTabFragment.newInstance(position);
    }

    @Override
    public int getItemCount() {
        // Return the number of tabs
        return 4;
    }
} 