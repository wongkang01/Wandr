package com.example.Wandr.Activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.Wandr.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthActivity extends AppCompatActivity {

    SharedPreferences mSharedPreferences;
    private TextView noAccountTextView;
    private Button continueButton;
    private EditText emailField, passwordField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        // Initialize Firebase Auth
        FirebaseAuth mAuth = FirebaseAuth.getInstance();

        String sharedPrefFile = "com.example.Wandr";
        mSharedPreferences = getSharedPreferences(sharedPrefFile, MODE_PRIVATE);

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

                if (email.isEmpty()) {
                    emailField.setError("Email is required");
                    return;
                }
                if (password.isEmpty()) {
                    passwordField.setError("Password is required");
                    return;
                }
                mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(AuthActivity.this, task -> {
                    if (task.isSuccessful()) {
                        // Sign in success, update UI with the signed-in user's information
                        Log.d("AuthActivity", "signInWithEmail:success");
                        FirebaseUser user = mAuth.getCurrentUser();
                        SharedPreferences.Editor sharedPreferencesEditor = mSharedPreferences.edit();
                        sharedPreferencesEditor.putString("email", email);
                        sharedPreferencesEditor.putString("display_name", user.getDisplayName());
                        sharedPreferencesEditor.putString("uid", user.getUid());
                        sharedPreferencesEditor.apply();

                        Intent intent = new Intent(AuthActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        // If sign in fails, display a message to the user.
                        Log.e("AuthActivity", "signInWithEmail:failure", task.getException());
                        Toast.makeText(AuthActivity.this, "Authentication failed.",
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }
}