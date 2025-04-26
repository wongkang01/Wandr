package com.example.Wandr.Activities;

import android.content.pm.PackageManager;
import android.util.Log;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;

import com.example.Wandr.R;
import com.example.Wandr.core.SettingsBaseActivity;

public class AboutActivity extends SettingsBaseActivity {
    private static final String TAG = "AboutActivity";
    private Toolbar toolbar;
    private TextView versionText;
    private TextView descriptionText;
    private TextView featuresText;

    @Override
    protected void initializeViews() {
        setContentView(R.layout.activity_about);
        rootView = findViewById(android.R.id.content);

        // Initialize views
        toolbar = findViewById(R.id.toolbar);
        versionText = findViewById(R.id.version_text);
        descriptionText = findViewById(R.id.description_text);
        featuresText = findViewById(R.id.features_text);

        // Setup toolbar
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setTitle(R.string.about);
        }

        // Set version
        try {
            String versionName = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            versionText.setText(getString(R.string.version_format, versionName));
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Error getting version name", e);
            versionText.setText(R.string.version_format);
        }

        // Set description and features
        descriptionText.setText(R.string.about_description);
        featuresText.setText(R.string.about_features);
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