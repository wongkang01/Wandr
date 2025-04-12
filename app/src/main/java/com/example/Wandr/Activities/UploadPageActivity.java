package com.example.Wandr.Activities;

import android.os.Bundle;
import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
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
    protected void setupSystemBars(View view) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });
    }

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