package com.example.Wandr.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.airbnb.lottie.LottieAnimationView;
import com.example.Wandr.R;

public class ErrorHandlingPage extends AppCompatActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_error_handling);

        TextView tvErrorTitle = findViewById(R.id.tvErrorTitle);
        TextView tvErrorMessage = findViewById(R.id.tvErrorMessage);


        String errorMessage = intent.getStringExtra("errorMessage");
        if (errorMessage != null) {
            errorMessage = "404";
        }

        switch (errorMessage) {
            case "404":
                tvErrorTitle.setText("Page Not Found");
                tvErrorMessage.setText("The page you are looking for does not exist.");
                break;
            case "500":
                tvErrorTitle.setText("Server Error");
                tvErrorMessage.setText("There was an error on the server. Please try again later.");
                break;
            default:
                tvErrorTitle.setText("Unknown Error");
                tvErrorMessage.setText("An unknown error occurred. Please try again.");
        }
    }
}
