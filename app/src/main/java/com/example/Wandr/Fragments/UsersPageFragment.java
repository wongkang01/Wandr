package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Activities.PlanTripActivity;
import com.example.Wandr.Activities.UserPostsViewerActivity;
import com.example.Wandr.Adapters.UserMediaGridAdapter;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class UsersPageFragment extends Fragment {
    private static final String TAG = "UsersPageFragment";
    private RecyclerView rvMediaGrid;
    private List<ActivityItem> userActivities = new ArrayList<>();
    private UserMediaGridAdapter mediaGridAdapter;
    private String userId = "550e8400-e29b-41d4-a716-446655440000"; // Using the UUID from the JSON
    private FloatingActionButton fabPlanTrip;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate called");
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        Log.d(TAG, "onAttach called");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                           @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView called");
        View view = inflater.inflate(R.layout.fragment_user_media_grid, container, false);

        initViews(view);
        loadUserActivities();

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated called");
    }

    @Override
    public void onStart() {
        super.onStart();
        Log.d(TAG, "onStart called");
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called");
    }

    private void initViews(View view) {
        Log.d(TAG, "Initializing views");
        rvMediaGrid = view.findViewById(R.id.rvMediaGrid);
        fabPlanTrip = view.findViewById(R.id.fabPlanTrip);
        
        if (rvMediaGrid == null) {
            Log.e(TAG, "RecyclerView not found in layout");
            return;
        }

        rvMediaGrid.setLayoutManager(new GridLayoutManager(getContext(), 3));
        mediaGridAdapter = new UserMediaGridAdapter(getContext(), userActivities, position -> {
            ActivityItem activity = userActivities.get(position);
            Intent intent = new Intent(getActivity(), UserPostsViewerActivity.class);
            intent.putExtra("user_id", userId);
            intent.putExtra("initial_position", position);
            startActivity(intent);
        });
        rvMediaGrid.setAdapter(mediaGridAdapter);

        // Set up FAB click listener
        fabPlanTrip.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), PlanTripActivity.class);
            startActivity(intent);
        });

        Log.d(TAG, "Views initialized successfully");
    }

    private void loadUserActivities() {
        Log.d(TAG, "Starting to load user activities");
        try {
            JSONObject activitiesData = loadActivitiesFromJson();
            if (activitiesData == null) {
                Log.e(TAG, "Failed to load activities data");
                Toast.makeText(getContext(), "Failed to load activities", Toast.LENGTH_SHORT).show();
                return;
            }

            JSONArray activities = activitiesData.getJSONArray("data");
            Log.d(TAG, "Total activities in JSON: " + activities.length());

            userActivities.clear(); // Clear existing activities
            Set<String> addedActivityIds = new HashSet<>();

            for (int i = 0; i < activities.length(); i++) {
                JSONObject activity = activities.getJSONObject(i);
                JSONObject user = activity.getJSONObject("user");
                String userUuid = user.getString("uuid");

                Log.d(TAG, String.format("Checking activity %d: userUuid=%s, targetUuid=%s",
                    i, userUuid, userId));

                if (userId.equals(userUuid)) {
                    String activityId = activity.getString("activity_id");

                    // Skip if we've already added this activity
                    if (addedActivityIds.contains(activityId)) {
                        Log.d(TAG, "Skipping duplicate activity ID: " + activityId);
                        continue;
                    }

                    addedActivityIds.add(activityId);
                    Log.d(TAG, "Found matching activity: " + activity.getString("title"));

                    List<String> tags = new ArrayList<>();
                    JSONArray tagsArray = activity.getJSONArray("tags");
                    for (int j = 0; j < tagsArray.length(); j++) {
                        tags.add(tagsArray.getString(j));
                    }

                    ActivityItem activityItem = new ActivityItem(
                        activityId,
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

            Log.d(TAG, "Total unique matching activities found: " + userActivities.size());
            if (userActivities.isEmpty()) {
                Log.w(TAG, "No activities found for user: " + userId);
                Toast.makeText(getContext(), "No activities found", Toast.LENGTH_SHORT).show();
            }

            if (mediaGridAdapter != null) {
                mediaGridAdapter.notifyDataSetChanged();
                Log.d(TAG, "Adapter notified of data change");
            } else {
                Log.e(TAG, "Adapter is null when trying to notify data change");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error loading activities", e);
            Toast.makeText(getContext(), "Error loading activities: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private JSONObject loadActivitiesFromJson() {
        try {
            String jsonData = loadJSONFromAsset("sample_responses/activities.json");
            if (jsonData == null) {
                Log.e(TAG, "Failed to load JSON data from assets");
                return null;
            }
            Log.d(TAG, "Successfully loaded JSON data");
            return new JSONObject(jsonData);
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing JSON data", e);
            return null;
        }
    }

    private String loadJSONFromAsset(String filename) {
        String json = null;
        try {
            InputStream is = getContext().getAssets().open(filename);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
            Log.d(TAG, "Successfully read JSON file: " + filename);
        } catch (IOException ex) {
            Log.e(TAG, "Error reading JSON file: " + filename, ex);
        }
        return json;
    }
}