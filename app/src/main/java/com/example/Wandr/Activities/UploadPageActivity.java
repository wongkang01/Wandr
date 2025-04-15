package com.example.Wandr.Activities;

import android.os.Bundle;
import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.Wandr.Fragments.UploadActivityFragment;
import com.example.Wandr.R;
import com.example.Wandr.core.BaseActivity;
import com.example.Wandr.databinding.ActivityUploadPageBinding;

public class UploadPageActivity extends BaseActivity {
    private ActivityUploadPageBinding binding;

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
        loadUploadFragment();
    }

    @Override
    protected void setupWindowInsets() {
        setupSystemBars(rootView);
    }

    private void setupBackButton() {
        binding.backButton.setOnClickListener(v -> finish());
    }

    private void loadUploadFragment() {
        // Replace the container with the upload activity fragment
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, new UploadActivityFragment())
                .commit();
    }
}