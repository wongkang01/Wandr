package com.example.Wandr.Activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;

import com.example.Wandr.R;
import com.example.Wandr.core.SettingsBaseActivity;
import com.google.android.material.button.MaterialButton;

public class EditProfileActivity extends SettingsBaseActivity {
    private EditText etName;
    private EditText etEmail;
    private EditText etPhone;
    private MaterialButton btnSave;

    @Override
    protected void initializeViews() {
        setContentView(R.layout.activity_edit_profile);
        rootView = findViewById(android.R.id.content);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.edit_profile);
        }

        // Initialize views
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.email_edit_text);
        etPhone = findViewById(R.id.bio_edit_text);
        btnSave = findViewById(R.id.btnSave);

        // Load current profile data
        loadProfileData();

        // Set up save button
        setupSaveButton();
    }

    public void onChangePhotoClick(View view) {
        // TODO: Implement image picker
        Toast.makeText(this, "Image picker will be implemented", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private boolean validateInputs() {
        boolean isValid = true;
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String bio = etPhone.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Name is required");
            isValid = false;
        } else {
            etName.setError(null);
        }

        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            isValid = false;
        } else {
            etEmail.setError(null);
        }

        if (bio.isEmpty()) {
            etPhone.setError("Bio is required");
            isValid = false;
        } else {
            etPhone.setError(null);
        }

        return isValid;
    }

    private void loadProfileData() {
        // TODO: Implement loading profile data from backend or SharedPreferences
        // For now, using placeholder data
        String currentName = "John Doe";
        String currentEmail = "john.doe@example.com";
        String currentBio = "Travel enthusiast and adventure seeker";

        etName.setText(currentName);
        etEmail.setText(currentEmail);
        etPhone.setText(currentBio);
    }

    private void setupSaveButton() {
        btnSave.setOnClickListener(v -> {
            if (validateInputs()) {
                // TODO: Implement profile update logic
                Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
} 