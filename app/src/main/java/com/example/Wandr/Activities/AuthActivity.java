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
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthActivity extends AppCompatActivity {

    private SharedPreferences mSharedPreferences;
    private TextView noAccountTextView;
    private Button continueButton;
    private EditText emailField;
    private EditText passwordField;
    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        String sharedPrefFile = "com.example.Wandr";
        mSharedPreferences = getSharedPreferences(sharedPrefFile, MODE_PRIVATE);

        // Initialize views
        noAccountTextView = findViewById(R.id.noAccountTextView);
        continueButton = findViewById(R.id.continueButton);
        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);

        // Set click listeners
        setupClickListeners();
    }

    private void setupClickListeners() {
        noAccountTextView.setOnClickListener(v -> {
            Intent intent = new Intent(AuthActivity.this, SignupActivity.class);
            startActivity(intent);
            finish();
        });

        continueButton.setOnClickListener(v -> handleSignIn());
    }

    private void handleSignIn() {
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        if (!validateInput(email, password)) {
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        handleSignInSuccess(email);
                    } else {
                        handleSignInFailure(task.getException());
                    }
                });
    }

    private boolean validateInput(String email, String password) {
        if (email.isEmpty()) {
            emailField.setError("Email is required");
            return false;
        }
        if (password.isEmpty()) {
            passwordField.setError("Password is required");
            return false;
        }
        return true;
    }

    private void handleSignInSuccess(String email) {
        Log.d("AuthActivity", "signInWithEmail:success");
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            FirebaseApp.initializeApp(this);
            saveUserPreferences(email, user);
            navigateToMainActivity();
        }
    }

    private void saveUserPreferences(String email, FirebaseUser user) {
        SharedPreferences.Editor editor = mSharedPreferences.edit();
        editor.putString("email", email);
        editor.putString("display_name", user.getDisplayName());
        editor.putString("uid", user.getUid());
        editor.apply();
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(AuthActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void handleSignInFailure(Exception exception) {
        Log.e("AuthActivity", "signInWithEmail:failure", exception);
        Toast.makeText(AuthActivity.this, "Authentication failed.",
                Toast.LENGTH_SHORT).show();
    }
}