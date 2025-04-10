package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Activities.UserPostsViewerActivity;
import com.example.Wandr.Adapters.UserMediaGridAdapter;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ActivitiesFragment extends Fragment {
    private static final String TAG = "ActivitiesFragment";
    private RecyclerView recyclerView;
    private TextView emptyStateText;
    private List<ActivityItem> userActivities = new ArrayList<>();
    private UserMediaGridAdapter mediaGridAdapter;
    private String userId = "550e8400-e29b-41d4-a716-446655440000"; // Default user ID

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_grid_list, container, false);
        
        recyclerView = view.findViewById(R.id.recyclerView);
        setupMediaGrid();
        
        return view;
    }

    private void setupMediaGrid() {
        Log.d(TAG, "Setting up media grid");
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        mediaGridAdapter = new UserMediaGridAdapter(getContext(), userActivities, position -> {
            // Navigate to UserPostsViewerActivity when a post is clicked
            Intent intent = new Intent(getContext(), UserPostsViewerActivity.class);
            intent.putExtra("user_id", userId);
            intent.putExtra("initial_position", position);
            startActivity(intent);
        });
        recyclerView.setAdapter(mediaGridAdapter);
        loadUserActivities();
    }

    private void loadUserActivities() {
        Log.d(TAG, "Starting to load user activities");
        try {
            JSONObject activitiesData = loadActivitiesFromJson();
            if (activitiesData == null) {
                Log.e(TAG, "Failed to load activities data");
                return;
            }

            JSONArray activities = activitiesData.getJSONArray("data");
            Log.d(TAG, "Total activities in JSON: " + activities.length());

            userActivities.clear(); // Clear existing activities
            for (int i = 0; i < activities.length(); i++) {
                JSONObject activity = activities.getJSONObject(i);
                JSONObject user = activity.getJSONObject("user");
                String userUuid = user.getString("uuid");
                
                Log.d(TAG, String.format("Checking activity %d: userUuid=%s, targetUuid=%s", 
                    i, userUuid, userId));

                if (userId.equals(userUuid)) {
                    Log.d(TAG, "Found matching activity: " + activity.getString("title"));
                    List<String> tags = new ArrayList<>();
                    JSONArray tagsArray = activity.getJSONArray("tags");
                    for (int j = 0; j < tagsArray.length(); j++) {
                        tags.add(tagsArray.getString(j));
                    }

                    ActivityItem activityItem = new ActivityItem(
                        activity.getString("activity_id"),
                        activity.getString("title"),
                        activity.getString("description"),
                        activity.getDouble("rating"),
                        activity.getDouble("price"),
                        user.getString("username"),
                        activity.getString("thumbnail"),
                        activity.getString("location"),
                        "10:00 AM", // Default time for now
                        tags
                    );
                    userActivities.add(activityItem);
                }
            }

            Log.d(TAG, "Total matching activities found: " + userActivities.size());
            if (userActivities.isEmpty()) {
                Log.w(TAG, "No activities found for user: " + userId);
            }

            if (mediaGridAdapter != null) {
                mediaGridAdapter.notifyDataSetChanged();
                Log.d(TAG, "Adapter notified of data change");
            } else {
                Log.e(TAG, "Adapter is null when trying to notify data change");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error loading activities: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private JSONObject loadActivitiesFromJson() {
        try {
            String jsonString = loadJSONFromAsset("sample_responses/activities.json");
            if (jsonString != null) {
                return new JSONObject(jsonString);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing activities JSON: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    private String loadJSONFromAsset(String filename) {
        String json;
        try {
            InputStream is = getContext().getAssets().open(filename);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            Log.e(TAG, "Error loading JSON from assets", ex);
            return null;
        }
        return json;
    }

    public void setUserId(String userId) {
        this.userId = userId;
        if (isAdded()) {
            loadUserActivities();
        }
    }
} 