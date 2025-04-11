package com.example.Wandr.Activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.example.Wandr.R;
import com.example.Wandr.SplashActivity;
import com.example.Wandr.core.SettingsBaseActivity;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;

import java.util.concurrent.Executor;

public class SettingsActivity extends SettingsBaseActivity {
    private static final String PREFS_NAME = "WandrPrefs";
    private static final String KEY_BIOMETRIC_ENABLED = "biometric_enabled";
    private SwitchMaterial biometricSwitch;
    private SharedPreferences prefs;
    private Toolbar toolbar;

    @Override
    protected void initializeViews() {
        setContentView(R.layout.activity_settings);
        rootView = findViewById(android.R.id.content);

        // Initialize toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.settings);
        }

        // Initialize SharedPreferences
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Initialize views
        initViews();
        initSettingsOptions();
        setupBiometricSwitch();
    }

    private void initViews() {
        // Initialize biometric switch
        biometricSwitch = findViewById(R.id.biometricSwitch);
    }

    private void setupBiometricSwitch() {
        // Check if biometrics are available
        BiometricManager biometricManager = BiometricManager.from(this);
        boolean canAuthenticate = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS;

        if (!canAuthenticate) {
            biometricSwitch.setEnabled(false);
            Toast.makeText(this, "Biometric authentication is not available on this device", Toast.LENGTH_SHORT).show();
            return;
        }

        // Set initial state from preferences
        boolean isBiometricEnabled = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false);
        biometricSwitch.setChecked(isBiometricEnabled);

        biometricSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Show biometric prompt to enable
                showBiometricPrompt(true);
            } else {
                // Disable biometric authentication
                prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, false).apply();
                Toast.makeText(this, "Biometric authentication disabled", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showBiometricPrompt(boolean enable) {
        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt biometricPrompt = new BiometricPrompt(this, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        if (enable) {
                            prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, true).apply();
                            Toast.makeText(SettingsActivity.this, "Biometric authentication enabled", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        biometricSwitch.setChecked(false);
                        Toast.makeText(SettingsActivity.this, "Authentication error: " + errString, Toast.LENGTH_SHORT).show();
                    }
                });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Enable Biometric Authentication")
                .setSubtitle("Use your biometric to authenticate")
                .setNegativeButtonText("Cancel")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .build();

        biometricPrompt.authenticate(promptInfo);
    }

    private void initSettingsOptions() {
        // Initialize click listeners for settings options
        TextView btnEditProfile = findViewById(R.id.btnEditProfile);
        TextView btnChangePassword = findViewById(R.id.btnChangePassword);
        TextView btnPrivacySettings = findViewById(R.id.btnPrivacySettings);
        TextView btnNotifications = findViewById(R.id.btnNotifications);
        TextView btnLanguage = findViewById(R.id.btnLanguage);
        TextView btnTheme = findViewById(R.id.btnTheme);
        TextView btnAbout = findViewById(R.id.btnAbout);
        TextView btnHelp = findViewById(R.id.btnHelp);
        TextView btnTerms = findViewById(R.id.btnTerms);
        TextView btnLogout = findViewById(R.id.btnLogout);

        // Set up click listeners for each option
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });

        btnChangePassword.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, ChangePasswordActivity.class);
            startActivity(intent);
        });

        btnPrivacySettings.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, PrivacyActivity.class);
            startActivity(intent);
        });

        btnNotifications.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, NotificationsActivity.class);
            startActivity(intent);
        });

        btnLanguage.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, LanguageActivity.class);
            startActivity(intent);
        });

        btnTheme.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, ThemeActivity.class);
            startActivity(intent);
        });

        btnAbout.setOnClickListener(v -> {
            startActivity(new Intent(this, AboutActivity.class));
        });

        btnHelp.setOnClickListener(v -> {
            startActivity(new Intent(this, HelpActivity.class));
        });

        btnTerms.setOnClickListener(v -> {
            startActivity(new Intent(this, TermsActivity.class));
        });

        btnLogout.setOnClickListener(v -> logout());
    }

    private void logout() {
        // Sign out from Firebase Auth
        FirebaseAuth.getInstance().signOut();

        // Clear any saved preferences or cached data if needed
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_BIOMETRIC_ENABLED, false);
        // Add other preferences that should be cleared
        editor.apply();

        // Display logout message
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        // Navigate to login screen and clear back stack
        Intent intent = new Intent(this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}