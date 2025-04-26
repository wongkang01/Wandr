package com.example.Wandr.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.Wandr.R;

public class LandingActivity extends AppCompatActivity implements View.OnClickListener {
    private CardView googleSignupButton;
    private CardView signupButton;
    private TextView loginTextButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_landing);

        // Initialize views
        googleSignupButton = findViewById(R.id.googleSignupButton);
        signupButton = findViewById(R.id.signupButton);
        loginTextButton = findViewById(R.id.loginTextButton);

        // Set up click listeners
        googleSignupButton.setOnClickListener(this);
        signupButton.setOnClickListener(this);
        loginTextButton.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        int viewId = view.getId();

        if (viewId == R.id.googleSignupButton) {
            // Google sign up
            Toast.makeText(this, "Google Sign up selected", Toast.LENGTH_SHORT).show();
            // Open SignUpActivity for Google signup
            Intent intent = new Intent(LandingActivity.this, SignupActivity.class);
            startActivity(intent);
            finish();
        } else if (viewId == R.id.signupButton) {
            // Email sign up
            Intent intent = new Intent(LandingActivity.this, SignupActivity.class);
            startActivity(intent);
            finish();
        } else if (viewId == R.id.loginTextButton) {
            // Login
            openAuthScreen("LOGIN");
        }
    }

    private void openAuthScreen(String mode) {
        try {
            Intent intent = new Intent(LandingActivity.this, AuthActivity.class);
            intent.putExtra("MODE", mode);
            startActivity(intent);
            finish();
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        } catch (Exception e) {
            Log.d("Error", "Error opening auth screen: " + e.getMessage());
            Toast.makeText(this, "Error opening auth screen: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }
}