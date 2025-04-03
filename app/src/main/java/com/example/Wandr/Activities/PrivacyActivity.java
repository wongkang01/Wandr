package com.example.Wandr.Activities;

import android.os.Bundle;
import android.widget.CompoundButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.Wandr.R;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class PrivacyActivity extends AppCompatActivity {
    private SwitchMaterial profileVisibilitySwitch;
    private SwitchMaterial locationSharingSwitch;
    private SwitchMaterial activityVisibilitySwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_privacy);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Privacy Settings");
        }

        // Initialize views
        profileVisibilitySwitch = findViewById(R.id.profile_visibility_switch);
        locationSharingSwitch = findViewById(R.id.location_sharing_switch);
        activityVisibilitySwitch = findViewById(R.id.activity_visibility_switch);

        // Set up switch listeners
        profileVisibilitySwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // TODO: Implement profile visibility logic
            savePrivacySetting("profile_visibility", isChecked);
        });

        locationSharingSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // TODO: Implement location sharing logic
            savePrivacySetting("location_sharing", isChecked);
        });

        activityVisibilitySwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // TODO: Implement activity visibility logic
            savePrivacySetting("activity_visibility", isChecked);
        });

        // Load saved privacy settings
        loadPrivacySettings();
    }

    private void savePrivacySetting(String key, boolean value) {
        // TODO: Implement saving privacy settings to SharedPreferences or backend
    }

    private void loadPrivacySettings() {
        // TODO: Implement loading privacy settings from SharedPreferences or backend
        // For now, set default values
        profileVisibilitySwitch.setChecked(true);
        locationSharingSwitch.setChecked(false);
        activityVisibilitySwitch.setChecked(true);
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 