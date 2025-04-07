package com.example.Wandr.Activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import com.example.Wandr.R;
import com.example.Wandr.core.SettingsBaseActivity;

public class ThemeActivity extends SettingsBaseActivity {
    private static final String PREFS_NAME = "WandrPrefs";
    private static final String KEY_THEME = "theme";
    private SharedPreferences prefs;
    private RadioGroup radioGroup;
    private String selectedTheme;

    @Override
    protected void initializeViews() {
        setContentView(R.layout.activity_theme);
        rootView = findViewById(android.R.id.content);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.theme);
        }

        // Initialize views
        radioGroup = findViewById(R.id.radioGroup);

        // Load current theme
        loadCurrentTheme();

        // Set up radio group listener
        setupRadioGroupListener();
    }

    private void saveThemeSetting(String theme) {
        prefs.edit().putString(KEY_THEME, theme).apply();
    }

    private void loadThemeSetting() {
        String savedTheme = prefs.getString(KEY_THEME, "Light");
        selectedTheme = savedTheme;
        radioGroup.check(savedTheme.equals("Dark") ? R.id.dark_mode : R.id.light_mode);
    }

    private void applyTheme(String theme) {
        if (theme.equals("Dark")) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }

    private void setupRadioGroupListener() {
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selectedButton = findViewById(checkedId);
            if (selectedButton != null) {
                String theme = selectedButton.getText().toString();
                saveThemeSetting(theme);
                applyTheme(theme);
                Toast.makeText(this, "Theme changed to " + theme, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCurrentTheme() {
        SharedPreferences prefs = getSharedPreferences("WandrPrefs", MODE_PRIVATE);
        String savedTheme = prefs.getString("theme", "Light");
        radioGroup.check(savedTheme.equals("Dark") ? R.id.dark_mode : R.id.light_mode);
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