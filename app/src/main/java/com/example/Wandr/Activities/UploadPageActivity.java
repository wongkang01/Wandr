package com.example.Wandr.Activities;

import android.os.Bundle;

import androidx.viewpager2.widget.ViewPager2;

import com.example.Wandr.Adapters.UploadPagerAdapter;
import com.example.Wandr.R;
import com.example.Wandr.core.BaseActivity;
import com.example.Wandr.databinding.ActivityUploadPageBinding;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class UploadPageActivity extends BaseActivity {
    private ActivityUploadPageBinding binding;
    private UploadPagerAdapter pagerAdapter;

    @Override
    protected void initializeViews() {
        binding = ActivityUploadPageBinding.inflate(getLayoutInflater());
        rootView = binding.getRoot();
        setContentView(rootView);

        setupBackButton();
        setupViewPager();
        setupTabLayout();
    }

    @Override
    protected void setupWindowInsets() {
        setupSystemBars(rootView);
    }

    private void setupBackButton() {
        binding.backButton.setOnClickListener(v -> finish());
    }

    private void setupViewPager() {
        pagerAdapter = new UploadPagerAdapter(this);
        binding.viewPager.setAdapter(pagerAdapter);
    }

    private void setupTabLayout() {
        // Connect TabLayout with ViewPager2
        new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) -> {
            if (position == 0) {
                tab.setText("Activity");
            } else {
                tab.setText("Itinerary");
            }
        }).attach();
    }
}