package com.example.Wandr;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.Wandr.Activities.AuthActivity;
import com.example.Wandr.Activities.MainActivity;
import com.example.Wandr.R;
import com.example.Wandr.Utils.Container;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SplashActivity extends AppCompatActivity {
    private static final String TAG = "SplashActivity";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Updated to use the correct layout resource
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            executor.execute(new Runnable() {
                @Override
                public void run() {
                    FirebaseApp app = FirebaseApp.initializeApp(getBaseContext());
                    DatabaseReference databaseReference = FirebaseDatabase.getInstance(app).getReference("tags");
                    databaseReference.addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            ArrayList<String> tags = new ArrayList<>();
                            for (DataSnapshot tagSnapshot : snapshot.getChildren()) {

                                String tag = tagSnapshot.getValue(String.class);
                                if (tag != null) {
                                    tags.add(tag);
                                }
                            }
                            handler.post(new Runnable() {
                                @Override
                                public void run() {
                                    Gson gson = new Gson();
                                    String json = gson.toJson(tags);
                                    SharedPreferences sharedPreferences = getSharedPreferences("WandrPrefs", MODE_PRIVATE);
                                    SharedPreferences.Editor editor = sharedPreferences.edit();
                                    editor.putString("tags",json );
                                    editor.apply();
                                }
                            });
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Log.e(TAG, "Database error: " + error.getMessage());
                        }
                    });

                }
            });


            // User is authenticated, navigate to MainActivity
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
        } else {
            // User is not authenticated, navigate to LoginActivity
            Intent intent = new Intent(SplashActivity.this, AuthActivity.class);
            startActivity(intent);
        }
        finish();
    }
}
