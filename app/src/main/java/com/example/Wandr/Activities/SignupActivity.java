package com.example.Wandr.Activities;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.Wandr.API.API;
import com.example.Wandr.R;

import com.example.Wandr.Utils.Container;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SignupActivity extends AppCompatActivity {
    private final String TAG = "SignupActivity";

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
        firstNameField = findViewById(R.id.etFirstName);
        lastNameField = findViewById(R.id.etLastName);
        phoneField = findViewById(R.id.etPhone);
        emailField = findViewById(R.id.etEmail);
        passwordField = findViewById(R.id.etPassword);
        signUpButton = findViewById(R.id.btnSignUp);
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
        String userName = lastNameField.getText().toString().trim() + " " + firstNameField.getText().toString().trim();
        Container<String> userUid = new Container<>();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Sign in success, update UI with the signed-in user's information
                        FirebaseUser user = mAuth.getCurrentUser();
                        userUid.set(user.getUid());
                        Toast.makeText(this, "Account created firebase", Toast.LENGTH_SHORT).show();

                        JSONObject jsonObjectInner = new JSONObject();
                        JSONObject jsonOb = new JSONObject();
                        try {
                            jsonObjectInner.put("userUid", user.getUid());
                            jsonObjectInner.put("userName", userName);
                            jsonObjectInner.put("email", email);
                            jsonObjectInner.put("bio", "");
                            jsonObjectInner.put("status", new JSONObject().put("statusId", 62));
                            jsonOb.put("data", jsonObjectInner);
                        }catch (Exception e) {
                            Log.d("Failed to create JSON", e.toString());
                        }

                        Log.d(TAG, "Payload: " + jsonOb.toString());

                        API api = new API();
                        ExecutorService executor = Executors.newSingleThreadExecutor();
                        Handler handler = new Handler(Looper.getMainLooper());

                        executor.execute(new Runnable() {
                            @Override
                            public void run() {
                                boolean is_created = api.createUser(jsonOb);
                                if (!is_created) {
                                    Log.d(TAG, "User creation failed");
                                    FirebaseUser user = mAuth.getCurrentUser();
                                    user.delete().addOnCompleteListener(task -> {
                                        if(task.isSuccessful()) {
                                            handler.post(new Runnable() {
                                                @Override
                                                public void run() {
                                                    Log.d(TAG, "User account deleted successfully");
                                                    Toast.makeText(getBaseContext(), "Success", Toast.LENGTH_LONG).show();
                                                    Intent intent = new Intent(SignupActivity.this, AuthActivity.class);
                                                    startActivity(intent);
                                                    finish();
                                                }
                                            });
                                        }
                                    });
                                } else {
                                    handler.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            Log.d("User created successfully", "User created successfully");
                                            Intent intent = new Intent(SignupActivity.this, AuthActivity.class);
                                            startActivity(intent);
                                            finish();
                                        }
                                    });
                                }
                            }
                        });
                    } else {
                        // If sign in fails, display a message to the user.
                        Toast.makeText(SignupActivity.this, "Authentication failed.",
                                Toast.LENGTH_SHORT).show();

                        Log.e("SignupActivity", "createUserWithEmail:failure", task.getException());
                        Intent intent = new Intent(SignupActivity.this, AuthActivity.class);
                        startActivity(intent);
                        finish();
                    }
                });

        // Display success message
        // Navigate to login screen
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
//        executor.shutdown();
        // Clean up resources if needed
    }
}