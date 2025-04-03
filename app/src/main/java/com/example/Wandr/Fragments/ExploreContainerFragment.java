package com.example.Wandr.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.Wandr.R;

public class ExploreContainerFragment extends Fragment {
    private static final String CURRENT_FRAGMENT_TAG = "current_fragment";
    private Fragment currentFragment;

    public ExploreContainerFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                           Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore_container, container, false);

        // Set the initial fragment (Activities)
        if (savedInstanceState == null) {
            setFragment(new ExplorePageFragment());
        } else {
            currentFragment = getChildFragmentManager().getFragment(savedInstanceState, CURRENT_FRAGMENT_TAG);
        }

        return view;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (currentFragment != null) {
            getChildFragmentManager().putFragment(outState, CURRENT_FRAGMENT_TAG, currentFragment);
        }
    }

    public void switchToActivities() {
        setFragment(new ExplorePageFragment());
    }

    public void switchToItineraries() {
        setFragment(new ItineraryExplorePageFragment());
    }

    private void setFragment(Fragment fragment) {
        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        transaction.replace(R.id.explore_container, fragment);
        transaction.commit();
        currentFragment = fragment;
    }
} 