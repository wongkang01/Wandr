package com.example.Wandr.Activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;

import com.example.Wandr.R;
import com.example.Wandr.core.SettingsBaseActivity;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class PrivacyActivity extends SettingsBaseActivity {
    private SwitchMaterial profileSwitch;
    private SwitchMaterial locationSwitch;
    private SwitchMaterial activitySwitch;
    private SwitchMaterial socialSwitch;

    @Override
    protected void initializeViews() {
        setContentView(R.layout.activity_privacy);
        rootView = findViewById(android.R.id.content);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.privacy);
        }

        // Initialize switches
        profileSwitch = findViewById(R.id.profileSwitch);
        locationSwitch = findViewById(R.id.locationSwitch);
        activitySwitch = findViewById(R.id.activitySwitch);
        socialSwitch = findViewById(R.id.socialSwitch);

        // Set up switch listeners
        setupSwitchListeners();
    }

    private void setupSwitchListeners() {
        // Load current privacy settings
        SharedPreferences prefs = getSharedPreferences("WandrPrefs", MODE_PRIVATE);
        profileSwitch.setChecked(prefs.getBoolean("profile_visibility", true));
        locationSwitch.setChecked(prefs.getBoolean("location_sharing", false));
        activitySwitch.setChecked(prefs.getBoolean("activity_visibility", true));
        socialSwitch.setChecked(prefs.getBoolean("social_privacy", true));

        // Set up listeners
        profileSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            savePrivacySetting("profile_visibility", isChecked);
            Toast.makeText(this, "Profile visibility " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        locationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            savePrivacySetting("location_sharing", isChecked);
            Toast.makeText(this, "Location sharing " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        activitySwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            savePrivacySetting("activity_visibility", isChecked);
            Toast.makeText(this, "Activity visibility " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        socialSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            savePrivacySetting("social_privacy", isChecked);
            Toast.makeText(this, "Social privacy " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });
    }

    private void savePrivacySetting(String key, boolean value) {
        SharedPreferences.Editor editor = getSharedPreferences("WandrPrefs", MODE_PRIVATE).edit();
        editor.putBoolean(key, value);
        editor.apply();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 