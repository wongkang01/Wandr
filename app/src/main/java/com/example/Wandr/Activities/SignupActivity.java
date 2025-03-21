package com.example.Wandr.Activities;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.Wandr.R;

public class SignupActivity extends AppCompatActivity {

    private EditText firstNameField;
    private EditText lastNameField;
    private EditText phoneField;
    private EditText emailField;
    private EditText passwordField;
    private Button signUpButton;
    private TextView existingAccountTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signup_page);

        // Initialize views
        firstNameField = findViewById(R.id.firstNameField);
        lastNameField = findViewById(R.id.lastNameField);
        phoneField = findViewById(R.id.phoneField);
        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);
        signUpButton = findViewById(R.id.signUpButton);
        existingAccountTextView = findViewById(R.id.existingAccountTextView);

        // Set up click listeners
        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateFields()) {
                    createAccount();
                }
            }
        });

        existingAccountTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to AuthActivity for login
                Intent intent = new Intent(SignupActivity.this, AuthActivity.class);
                intent.putExtra("MODE", "LOGIN");
                startActivity(intent);
                finish();
            }
        });
    }

    private boolean validateFields() {
        String firstName = firstNameField.getText().toString().trim();
        String lastName = lastNameField.getText().toString().trim();
        String phone = phoneField.getText().toString().trim();
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        // Simple validation
        if (firstName.isEmpty()) {
            firstNameField.setError("First name is required");
            return false;
        }

        if (lastName.isEmpty()) {
            lastNameField.setError("Last name is required");
            return false;
        }

        if (phone.isEmpty()) {
            phoneField.setError("Phone number is required");
            return false;
        }

        if (email.isEmpty()) {
            emailField.setError("Email is required");
            return false;
        }

        if (password.isEmpty()) {
            passwordField.setError("Password is required");
            return false;
        } else if (password.length() < 8) {
            passwordField.setError("Password must be at least 8 characters");
            return false;
        }

        return true;
    }

    private void createAccount() {
        // Display success message
        Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show();

        // Navigate to login screen
        Intent intent = new Intent(SignupActivity.this, AuthActivity.class);
        intent.putExtra("MODE", "LOGIN");
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        // Add slide animation if you have the animations defined
        try {
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        } catch (Exception e) {
            // Fallback if animations aren't defined
        }
    }
}