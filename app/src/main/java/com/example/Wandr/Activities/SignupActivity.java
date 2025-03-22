package com.example.Wandr.Activities;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.example.Wandr.R;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SignupActivity extends AppCompatActivity {

    SharedPreferences mPreferences;

    private EditText firstNameField;
    private EditText lastNameField;
    private EditText phoneField;
    private EditText emailField;
    private EditText passwordField;
    private Button signUpButton;
    private TextView existingAccountTextView;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signup_page);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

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
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Sign in success, update UI with the signed-in user's information
                        FirebaseUser user = mAuth.getCurrentUser();

                        SharedPreferences.Editor preferencesEditor = mPreferences.edit();
                        preferencesEditor.putString("firstName", firstNameField.getText().toString());
                        preferencesEditor.putString("lastName", lastNameField.getText().toString());
                        preferencesEditor.putString("email", user.getEmail());
                        preferencesEditor.putString("uid", user.getUid());
                        preferencesEditor.apply();
                        Toast.makeText(SignupActivity.this, "Account created successfully!", Toast.LENGTH_LONG).show();
                    } else {
                        // If sign in fails, display a message to the user.
                        Toast.makeText(SignupActivity.this, "Authentication failed.",
                                Toast.LENGTH_SHORT).show();

                        Log.e("SignupActivity", "createUserWithEmail:failure", task.getException());

                    }
                });

        // Display success message
        Toast.makeText(this, "Account created successfully!", Toast.LENGTH_LONG).show();

        // Navigate to login screen
        Intent intent = new Intent(SignupActivity.this, AuthActivity.class);
        startActivity(intent);
        finish();
    }
}