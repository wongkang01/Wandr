package com.example.Wandr.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.Wandr.R;

public class AuthActivity extends AppCompatActivity {

    private TextView noAccountTextView;
    private Button continueButton;
    private EditText emailField, passwordField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        // Find the "Don't have an account" text view
        noAccountTextView = findViewById(R.id.noAccountTextView);
        continueButton = findViewById(R.id.continueButton);
        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);

        // Set click listener to go back to landing page
        noAccountTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate back to LandingActivity
                Intent intent = new Intent(AuthActivity.this, SignupActivity.class);
                startActivity(intent);
                finish(); // Close the AuthActivity
            }
        });

        continueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailField.getText().toString().trim();
                String password = passwordField.getText().toString().trim();

                if (!email.isEmpty() && !password.isEmpty()) {
//                    AuthManager.getInstance().login(email, password);
                    // Navigate to MainActivity
                    Intent intent = new Intent(AuthActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        });
    }
}