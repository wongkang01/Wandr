package com.example.Wandr.Activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import com.example.Wandr.R;

public class ThemeActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "WandrPrefs";
    private static final String KEY_THEME = "theme";
    private SharedPreferences prefs;
    private RadioGroup themeRadioGroup;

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
        themeRadioGroup = findViewById(R.id.theme_radio_group);

        // Set up radio group listener
        themeRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selectedButton = findViewById(checkedId);
            if (selectedButton != null) {
                String theme = selectedButton.getText().toString();
                saveThemeSetting(theme);
                applyTheme(theme);
                Toast.makeText(this, "Theme changed to " + theme, Toast.LENGTH_SHORT).show();
            }
        });

        // Load saved theme setting
        loadThemeSetting();
    }

    private void saveThemeSetting(String theme) {
        prefs.edit().putString(KEY_THEME, theme).apply();
    }

    private void loadThemeSetting() {
        String savedTheme = prefs.getString(KEY_THEME, "System Default");
        switch (savedTheme) {
            case "Light":
                themeRadioGroup.check(R.id.light_radio);
                break;
            case "Dark":
                themeRadioGroup.check(R.id.dark_radio);
                break;
            case "System Default":
                themeRadioGroup.check(R.id.system_radio);
                break;
            default:
                themeRadioGroup.check(R.id.system_radio);
        }
    }

    private void applyTheme(String theme) {
        switch (theme) {
            case "Light":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case "Dark":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            case "System Default":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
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