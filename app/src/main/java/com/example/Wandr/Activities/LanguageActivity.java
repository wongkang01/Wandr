package com.example.Wandr.Activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import com.example.Wandr.R;
import com.example.Wandr.SplashActivity;
import com.example.Wandr.core.SettingsBaseActivity;

import java.util.Locale;

public class LanguageActivity extends SettingsBaseActivity {
    private static final String PREFS_NAME = "WandrPrefs";
    private static final String KEY_LANGUAGE = "language";
    private SharedPreferences prefs;
    private RadioGroup languageRadioGroup;
    private String selectedLanguage;

    @Override
    protected void initializeViews() {
        setContentView(R.layout.activity_language);
        rootView = findViewById(android.R.id.content);

        // Initialize SharedPreferences
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.language);
        }

        // Initialize views
        languageRadioGroup = findViewById(R.id.languageRadioGroup);

        // Load current language
        loadCurrentLanguage();

        // Set up radio group listener
        setupRadioGroupListener();
    }

    private void saveLanguageSetting(String language) {
        prefs.edit().putString(KEY_LANGUAGE, language).apply();
        
        // Get the locale based on the selected language
        Locale locale;
        switch (language) {
            case "Español":
                locale = new Locale("es");
                break;
            case "Français":
                locale = new Locale("fr");
                break;
            case "Deutsch":
                locale = new Locale("de");
                break;
            case "Italiano":
                locale = new Locale("it");
                break;
            default:
                locale = new Locale("en");
        }

        // Set the locale
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());

        // Show toast message
        Toast.makeText(this, getString(R.string.language_changed, language), Toast.LENGTH_SHORT).show();

        // Restart the app
        Intent intent = new Intent(this, SplashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void loadCurrentLanguage() {
        // Load saved language from SharedPreferences
        String savedLanguage = prefs.getString(KEY_LANGUAGE, "English");
        selectedLanguage = savedLanguage;

        // Set the appropriate radio button based on saved language
        switch (savedLanguage) {
            case "English":
                languageRadioGroup.check(R.id.englishRadio);
                break;
            case "Español":
                languageRadioGroup.check(R.id.spanishRadio);
                break;
            case "Français":
                languageRadioGroup.check(R.id.frenchRadio);
                break;
            case "Deutsch":
                languageRadioGroup.check(R.id.germanRadio);
                break;
            default:
                languageRadioGroup.check(R.id.englishRadio);
        }
    }

    private void setupRadioGroupListener() {
        languageRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selectedButton = findViewById(checkedId);
            if (selectedButton != null) {
                String language = selectedButton.getText().toString();
                saveLanguageSetting(language);
            }
        });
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