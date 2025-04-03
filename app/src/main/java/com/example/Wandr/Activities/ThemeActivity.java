package com.example.Wandr.Activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import com.example.Wandr.R;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class ThemeActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "WandrPrefs";
    private static final String KEY_THEME = "theme";
    private SharedPreferences prefs;
    private SwitchMaterial darkModeSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_theme);

        // Initialize SharedPreferences
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Theme");
        }

        // Initialize views
        darkModeSwitch = findViewById(R.id.dark_mode_switch);

        // Set up switch listener
        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            String theme = isChecked ? "Dark" : "Light";
            saveThemeSetting(theme);
            applyTheme(theme);
            Toast.makeText(this, "Theme changed to " + theme, Toast.LENGTH_SHORT).show();
        });

        // Load saved theme setting
        loadThemeSetting();
    }

    private void saveThemeSetting(String theme) {
        prefs.edit().putString(KEY_THEME, theme).apply();
    }

    private void loadThemeSetting() {
        String savedTheme = prefs.getString(KEY_THEME, "Light");
        darkModeSwitch.setChecked(savedTheme.equals("Dark"));
    }

    private void applyTheme(String theme) {
        if (theme.equals("Dark")) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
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