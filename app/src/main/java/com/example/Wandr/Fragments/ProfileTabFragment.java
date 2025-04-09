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

import com.example.Wandr.Adapters.UserMediaGridAdapter;
import com.example.Wandr.Adapters.UserItineraryGridAdapter;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.ItineraryItem;
import com.example.Wandr.R;
import com.example.Wandr.Activities.UserPostsViewerActivity;
import com.example.Wandr.Activities.ItineraryPageActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ProfileTabFragment extends Fragment {
    private static final String TAG = "ProfileTabFragment";
    private static final String ARG_TAB_POSITION = "tab_position";
    private int tabPosition;
    private RecyclerView recyclerView;
    private List<ActivityItem> userActivities = new ArrayList<>();
    private List<ItineraryItem> userItineraries = new ArrayList<>();
    private UserMediaGridAdapter mediaGridAdapter;
    private UserItineraryGridAdapter itineraryGridAdapter;
    private String userId = "550e8400-e29b-41d4-a716-446655440000"; // Using the UUID from the JSON

    public ProfileTabFragment() {
        // Required empty public constructor
    }

    public static ProfileTabFragment newInstance(int tabPosition) {
        ProfileTabFragment fragment = new ProfileTabFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_TAB_POSITION, tabPosition);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            tabPosition = getArguments().getInt(ARG_TAB_POSITION);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_profile_tab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated called for tab position: " + tabPosition);

        recyclerView = view.findViewById(R.id.recyclerView);
        if (recyclerView == null) {
            Log.e(TAG, "RecyclerView not found in layout");
            return;
        }

        if (tabPosition == 0) { // Activities tab
            setupMediaGrid();
        } else if (tabPosition == 1) { // Itineraries tab
            setupItineraryGrid();
        } else {
            // Handle other tabs
            setupRecyclerView();
        }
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

    private void setupItineraryGrid() {
        Log.d(TAG, "Setting up itinerary grid");
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        itineraryGridAdapter = new UserItineraryGridAdapter(getContext(), userItineraries, position -> {
            ItineraryItem itinerary = userItineraries.get(position);
            Intent intent = new Intent(getContext(), ItineraryPageActivity.class);
            intent.putExtra("itinerary_id", itinerary.getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(itineraryGridAdapter);
        loadUserItineraries();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));
        // Set up adapter for other tabs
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
            Log.e(TAG, "Error loading activities", e);
        }
    }

    private void loadUserItineraries() {
        Log.d(TAG, "Starting to load user itineraries");
        try {
            JSONObject itinerariesData = loadItinerariesFromJson();
            if (itinerariesData == null) {
                Log.e(TAG, "Failed to load itineraries data");
                return;
            }

            JSONArray itineraries = itinerariesData.getJSONArray("data");
            Log.d(TAG, "Total itineraries in JSON: " + itineraries.length());

            userItineraries.clear(); // Clear existing itineraries
            for (int i = 0; i < itineraries.length(); i++) {
                JSONObject itinerary = itineraries.getJSONObject(i);
                JSONObject user = itinerary.getJSONObject("user");
                String userUuid = user.getString("uuid");
                
                Log.d(TAG, String.format("Checking itinerary %d: userUuid=%s, targetUuid=%s", 
                    i, userUuid, userId));

                if (userId.equals(userUuid)) {
                    Log.d(TAG, "Found matching itinerary: " + itinerary.getString("title"));
                    List<String> tags = new ArrayList<>();
                    JSONArray tagsArray = itinerary.getJSONArray("tags");
                    for (int j = 0; j < tagsArray.length(); j++) {
                        tags.add(tagsArray.getString(j));
                    }

                    ItineraryItem itineraryItem = new ItineraryItem(
                        itinerary.getString("itinerary_id"),
                        itinerary.getString("title"),
                        itinerary.getString("description"),
                        itinerary.getDouble("rating"),
                        user.getString("username"),
                        itinerary.getString("thumbnail"),
                        tags.get(0), // Use first tag as location
                        tags,
                        itinerary.getString("price_rage")
                    );
                    userItineraries.add(itineraryItem);
                }
            }

            Log.d(TAG, "Total matching itineraries found: " + userItineraries.size());
            if (userItineraries.isEmpty()) {
                Log.w(TAG, "No itineraries found for user: " + userId);
            }

            if (itineraryGridAdapter != null) {
                itineraryGridAdapter.notifyDataSetChanged();
                Log.d(TAG, "Adapter notified of data change");
            } else {
                Log.e(TAG, "Adapter is null when trying to notify data change");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error loading itineraries", e);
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

    private JSONObject loadItinerariesFromJson() {
        try {
            String jsonData = loadJSONFromAsset("sample_responses/itinerary_by_id.json");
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