package com.example.Wandr.Activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Adapters.ActivitiesAdapter;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class AddActivitiesActivity extends AppCompatActivity {
    private RecyclerView rvActivities;
    private ActivitiesAdapter activitiesAdapter;
    private List<ActivityItem> activities;
    private List<ActivityItem> filteredActivities;
    private ImageButton btnBack;
    private TextInputLayout searchLayout;
    private TextInputEditText etSearch;
    private int dayNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_activities);

        // Get day number from intent
        dayNumber = getIntent().getIntExtra("day_number", 1);

        // Initialize views
        rvActivities = findViewById(R.id.rvActivities);
        btnBack = findViewById(R.id.btnBack);
        searchLayout = findViewById(R.id.searchLayout);
        etSearch = findViewById(R.id.etSearch);

        // Setup RecyclerView
        activities = new ArrayList<>();
        filteredActivities = new ArrayList<>();
        activitiesAdapter = new ActivitiesAdapter(filteredActivities, true); // true for selection mode
        rvActivities.setLayoutManager(new LinearLayoutManager(this));
        rvActivities.setAdapter(activitiesAdapter);

        // Load activities
        loadActivities();

        // Setup click listeners
        btnBack.setOnClickListener(v -> finish());

        // Setup search functionality
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterActivities(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Handle activity selection
        activitiesAdapter.setOnActivitySelectedListener(activity -> {
            // Return the selected activity to the previous activity
            setResult(RESULT_OK, getIntent().putExtra("selected_activity", activity));
            finish();
        });
    }

    private void filterActivities(String query) {
        filteredActivities.clear();
        if (query.isEmpty()) {
            filteredActivities.addAll(activities);
        } else {
            String lowerQuery = query.toLowerCase();
            for (ActivityItem activity : activities) {
                if (activity.getTitle().toLowerCase().contains(lowerQuery) ||
                    activity.getDescription().toLowerCase().contains(lowerQuery) ||
                    activity.getLocation().toLowerCase().contains(lowerQuery)) {
                    filteredActivities.add(activity);
                }
            }
        }
        activitiesAdapter.notifyDataSetChanged();
    }

    private void loadActivities() {
        try {
            // Read JSON file from assets
            InputStream is = getAssets().open("sample_responses/activities.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, StandardCharsets.UTF_8);

            // Parse JSON
            JSONObject jsonObject = new JSONObject(json);
            JSONArray dataArray = jsonObject.getJSONArray("data");

            // Convert JSON to ActivityItem objects
            for (int i = 0; i < dataArray.length(); i++) {
                JSONObject activityObj = dataArray.getJSONObject(i);
                String id = activityObj.getString("activity_id");
                String title = activityObj.getString("title");
                String description = activityObj.getString("description");
                double rating = activityObj.getDouble("rating");
                double price = activityObj.getDouble("price");
                String username = activityObj.getJSONObject("user").getString("username");
                String thumbnail = activityObj.getString("thumbnail");
                String location = activityObj.getString("location");
                String time = "10:00 AM"; // Default time since it's not in the JSON

                // Get tags
                List<String> tags = new ArrayList<>();
                JSONArray tagsArray = activityObj.getJSONArray("tags");
                for (int j = 0; j < tagsArray.length(); j++) {
                    tags.add(tagsArray.getString(j));
                }

                // Create and add activity
                ActivityItem activity = new ActivityItem(
                    id,
                    title,
                    description,
                    rating,
                    price,
                    username,
                    thumbnail,
                    location,
                    time,
                    tags
                );
                activities.add(activity);
            }

            // Initialize filtered list with all activities
            filteredActivities.addAll(activities);
            activitiesAdapter.notifyDataSetChanged();

        } catch (IOException | JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading activities", Toast.LENGTH_SHORT).show();
        }
    }
} 