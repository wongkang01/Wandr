package com.example.Wandr.Activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;

import com.example.Wandr.R;
import com.example.Wandr.core.SettingsBaseActivity;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class NotificationsActivity extends SettingsBaseActivity {
    private static final String PREFS_NAME = "WandrPrefs";
    private SharedPreferences prefs;
    private SwitchMaterial pushNotificationsSwitch;
    private SwitchMaterial emailNotificationsSwitch;
    private SwitchMaterial tripUpdatesSwitch;
    private SwitchMaterial socialUpdatesSwitch;
    private SwitchMaterial marketingNotificationsSwitch;

    @Override
    protected void initializeViews() {
        setContentView(R.layout.activity_notifications);
        rootView = findViewById(android.R.id.content);

        // Initialize SharedPreferences
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.notifications);
        }

        // Initialize views
        initViews();
        loadNotificationSettings();
    }

    private void initViews() {
        pushNotificationsSwitch = findViewById(R.id.push_notifications_switch);
        emailNotificationsSwitch = findViewById(R.id.email_notifications_switch);
        tripUpdatesSwitch = findViewById(R.id.trip_updates_switch);
        socialUpdatesSwitch = findViewById(R.id.social_updates_switch);
        marketingNotificationsSwitch = findViewById(R.id.marketing_notifications_switch);

        // Set up switch listeners
        pushNotificationsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> 
            saveNotificationSetting("push_notifications", isChecked));
        
        emailNotificationsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> 
            saveNotificationSetting("email_notifications", isChecked));
        
        tripUpdatesSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> 
            saveNotificationSetting("trip_updates", isChecked));
        
        socialUpdatesSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> 
            saveNotificationSetting("social_updates", isChecked));
        
        marketingNotificationsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> 
            saveNotificationSetting("marketing_notifications", isChecked));
    }

    private void saveNotificationSetting(String key, boolean value) {
        prefs.edit().putBoolean(key, value).apply();
    }

    private void loadNotificationSettings() {
        pushNotificationsSwitch.setChecked(prefs.getBoolean("push_notifications", true));
        emailNotificationsSwitch.setChecked(prefs.getBoolean("email_notifications", true));
        tripUpdatesSwitch.setChecked(prefs.getBoolean("trip_updates", true));
        socialUpdatesSwitch.setChecked(prefs.getBoolean("social_updates", true));
        marketingNotificationsSwitch.setChecked(prefs.getBoolean("marketing_notifications", false));
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 