package com.example.Wandr.Activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.Wandr.R;
import com.google.android.material.textfield.TextInputLayout;

public class EditProfileActivity extends AppCompatActivity {
    private ImageView profileImage;
    private TextInputLayout nameLayout, emailLayout, bioLayout;
    private EditText nameEditText, emailEditText, bioEditText;
    private Button saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Edit Profile");
        }

        // Initialize views
        profileImage = findViewById(R.id.profile_image);
        nameLayout = findViewById(R.id.name_layout);
        emailLayout = findViewById(R.id.email_layout);
        bioLayout = findViewById(R.id.bio_layout);
        nameEditText = findViewById(R.id.name_edit_text);
        emailEditText = findViewById(R.id.email_edit_text);
        bioEditText = findViewById(R.id.bio_edit_text);
        saveButton = findViewById(R.id.save_button);

        // TODO: Replace with actual user data from your backend/SharedPreferences
        // For now, using placeholder data
        String currentUsername = "johndoe"; // Replace with actual username
        String currentEmail = "john.doe@example.com"; // Replace with actual email
        String currentBio = "Travel enthusiast and adventure seeker"; // Replace with actual bio

        // Pre-fill the fields with current user data
        nameEditText.setText(currentUsername);
        emailEditText.setText(currentEmail);
        bioEditText.setText(currentBio);

        saveButton.setOnClickListener(v -> {
            if (validateInputs()) {
                // TODO: Implement profile update logic
                Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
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
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String bio = bioEditText.getText().toString().trim();

        if (name.isEmpty()) {
            nameLayout.setError("Username is required");
            isValid = false;
        } else {
            nameLayout.setError(null);
        }

        if (email.isEmpty()) {
            emailLayout.setError("Email is required");
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError("Please enter a valid email");
            isValid = false;
        } else {
            emailLayout.setError(null);
        }

        return isValid;
    }
} 