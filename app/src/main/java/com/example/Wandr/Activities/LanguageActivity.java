package com.example.Wandr.Activities;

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
            case "Spanish":
                locale = new Locale("es");
                break;
            case "French":
                locale = new Locale("fr");
                break;
            case "German":
                locale = new Locale("de");
                break;
            case "Italian":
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

        // Recreate the activity to apply the changes
        recreate();
    }

    private void loadLanguageSetting() {
        String savedLanguage = prefs.getString(KEY_LANGUAGE, "English");
        switch (savedLanguage) {
            case "English":
                languageRadioGroup.check(R.id.englishRadio);
                break;
            case "Spanish":
                languageRadioGroup.check(R.id.spanishRadio);
                break;
            case "French":
                languageRadioGroup.check(R.id.frenchRadio);
                break;
            case "German":
                languageRadioGroup.check(R.id.germanRadio);
                break;
            default:
                languageRadioGroup.check(R.id.englishRadio);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupRadioGroupListener() {
        languageRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selectedButton = findViewById(checkedId);
            if (selectedButton != null) {
                String language = selectedButton.getText().toString();
                saveLanguageSetting(language);
                Toast.makeText(this, "Language changed to " + language, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCurrentLanguage() {
        // Implementation of loadCurrentLanguage method
    }
} 