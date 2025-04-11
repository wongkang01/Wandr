package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Activities.PlanTripActivity;
import com.example.Wandr.Adapters.UserMediaGridAdapter;
import com.example.Wandr.Adapters.UserItineraryGridAdapter;
import com.example.Wandr.Adapters.ItineraryAdapter;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.ItineraryItem;
import com.example.Wandr.R;
import com.example.Wandr.Activities.UserPostsViewerActivity;
import com.example.Wandr.Activities.ItineraryPageActivity;
import com.example.Wandr.Activities.SavedActivitiesViewerActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.Wandr.utils.JsonFileManager;
import com.example.Wandr.Adapters.MyTripsAdapter;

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
    private TextView emptyStateText;
    private List<ActivityItem> userActivities = new ArrayList<>();
    private List<ActivityItem> savedActivities = new ArrayList<>();
    private List<ItineraryItem> userItineraries = new ArrayList<>();
    private UserMediaGridAdapter mediaGridAdapter;
    private UserMediaGridAdapter savedActivitiesAdapter;
    private UserItineraryGridAdapter itineraryGridAdapter;
    private String userId = "550e8400-e29b-41d4-a716-446655440000"; // Using the UUID from the JSON
    private FloatingActionButton fabPlanTrip;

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
        emptyStateText = view.findViewById(R.id.emptyStateText);
        fabPlanTrip = view.findViewById(R.id.fabPlanTrip);

        if (recyclerView == null) {
            Log.e(TAG, "RecyclerView not found in layout");
            return;
        }

        if (emptyStateText == null) {
            Log.e(TAG, "Empty state text not found in layout");
            return;
        }

        if (fabPlanTrip == null) {
            Log.e(TAG, "FAB not found in layout");
            return;
        }

        Log.d(TAG, "Setting up tab: " + tabPosition);
        switch (tabPosition) {
            case 0: // Activities tab
                Log.d(TAG, "Setting up Activities tab, hiding FAB");
                setupMediaGrid();
                fabPlanTrip.setVisibility(View.GONE);
                break;
            case 1: // Itineraries tab
                Log.d(TAG, "Setting up Itineraries tab");
                setupItineraryGrid();
                fabPlanTrip.setVisibility(View.GONE);
                break;
            case 2: // My Trips tab
                Log.d(TAG, "Setting up My Trips tab, showing FAB");
                setupRecyclerView();
                fabPlanTrip.setVisibility(View.VISIBLE);
                setupFabClickListener();
                break;
            case 3: // Saved tab
                Log.d(TAG, "Setting up Saved tab, hiding FAB");
                setupSavedActivitiesGrid();
                fabPlanTrip.setVisibility(View.GONE);
                break;
            default:
                Log.d(TAG, "Setting up other tab, hiding FAB");
                setupRecyclerView();
                fabPlanTrip.setVisibility(View.GONE);
                break;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (tabPosition == 2) { // My Trips tab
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
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        itineraryGridAdapter = new UserItineraryGridAdapter(getContext(), userItineraries, position -> {
            // Navigate to ItineraryPageActivity when an itinerary is clicked
            Intent intent = new Intent(getContext(), ItineraryPageActivity.class);
            intent.putExtra("itinerary_id", userItineraries.get(position).getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(itineraryGridAdapter);
        loadUserItineraries();
    }

    private void setupSavedActivitiesGrid() {
        Log.d(TAG, "Setting up saved activities grid");
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        savedActivitiesAdapter = new UserMediaGridAdapter(getContext(), savedActivities, position -> {
            Intent intent = new Intent(getContext(), SavedActivitiesViewerActivity.class);
            intent.putExtra("user_id", userId);
            intent.putExtra("initial_position", position);
            startActivity(intent);
        });
        recyclerView.setAdapter(savedActivitiesAdapter);
        loadSavedActivities();
    }

    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(layoutManager);
        
        // Load planned trips
        List<ItineraryItem> plannedTrips = JsonFileManager.loadPlannedTrips(getContext());
        Log.d(TAG, "Loaded " + plannedTrips.size() + " planned trips");
        
        if (plannedTrips.isEmpty()) {
            if (emptyStateText != null) {
                emptyStateText.setVisibility(View.VISIBLE);
                emptyStateText.setText("No trips planned yet");
            }
            recyclerView.setAdapter(null); // Clear any existing adapter
        } else {
            if (emptyStateText != null) {
                emptyStateText.setVisibility(View.GONE);
            }
            
            // Create and set up adapter for planned trips using MyTripsAdapter
            MyTripsAdapter adapter = new MyTripsAdapter(plannedTrips, trip -> {
                Intent intent = new Intent(getActivity(), PlanTripActivity.class);
                intent.putExtra("itinerary_id", trip.getId());
                intent.putExtra("trip_title", trip.getTitle());
                intent.putExtra("trip_description", trip.getDescription());
                intent.putExtra("trip_location", trip.getLocation());
                intent.putExtra("trip_duration", trip.getDuration());
                intent.putExtra("trip_price_range", trip.getPriceRange());
                startActivity(intent);
            }, requireContext());
            recyclerView.setAdapter(adapter);
            adapter.notifyDataSetChanged(); // Ensure the adapter updates its view
        }
    }

    private void setupFabClickListener() {
        fabPlanTrip.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), PlanTripActivity.class);
            startActivity(intent);
        });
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
                        activity.getString("location"),
                        activity.getString("thumbnail"),
                        activity.getString("username"),
                        activity.getString("price_range"),
                        tags
                    );
                    userActivities.add(activityItem);
                }
            }

            if (userActivities.isEmpty()) {
                if (emptyStateText != null) {
                    emptyStateText.setVisibility(View.VISIBLE);
                    emptyStateText.setText("No activities found");
                }
            } else {
                if (emptyStateText != null) {
                    emptyStateText.setVisibility(View.GONE);
                }
                mediaGridAdapter.notifyDataSetChanged();
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing activities JSON: " + e.getMessage());
            e.printStackTrace();
            if (emptyStateText != null) {
                emptyStateText.setVisibility(View.VISIBLE);
                emptyStateText.setText("Error loading activities");
            }
        }
    }

    private void loadUserItineraries() {
        try {
            // Load from assets
            String jsonString = loadJSONFromAsset("sample_responses/itineraries.json");
            if (jsonString != null) {
                JSONObject rootObject = new JSONObject(jsonString);
                JSONArray dataArray = rootObject.getJSONArray("data");

                // Clear existing itineraries
                userItineraries.clear();

                // Process all itineraries
                for (int i = 0; i < dataArray.length(); i++) {
                    JSONObject itineraryObject = dataArray.getJSONObject(i);
                    JSONObject userObject = itineraryObject.getJSONObject("user");
                    String itineraryUserId = userObject.getString("uuid");
                    
                    // Only add itineraries that belong to the current user
                    if (itineraryUserId.equals(this.userId)) {
                        ItineraryItem itineraryItem = createItineraryItemFromJson(itineraryObject);
                        userItineraries.add(itineraryItem);
                        Log.d(TAG, "Added user itinerary: " + itineraryItem.getTitle());
                    }
                }

                if (userItineraries.isEmpty()) {
                    Log.w(TAG, "No itineraries found for user: " + this.userId);
                    if (emptyStateText != null) {
                        emptyStateText.setVisibility(View.VISIBLE);
                        emptyStateText.setText("No itineraries yet");
                    }
                } else {
                    if (emptyStateText != null) {
                        emptyStateText.setVisibility(View.GONE);
                    }
                }

                if (itineraryGridAdapter != null) {
                    itineraryGridAdapter.notifyDataSetChanged();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading itineraries", e);
            if (emptyStateText != null) {
                emptyStateText.setVisibility(View.VISIBLE);
                emptyStateText.setText("Error loading itineraries");
            }
        }
    }

    private ItineraryItem createItineraryItemFromJson(JSONObject itineraryObject) throws JSONException {
        String id = itineraryObject.getString("itinerary_id");
        String title = itineraryObject.getString("title");
        String description = itineraryObject.getString("description");
        double rating = itineraryObject.getDouble("rating");
        String username = itineraryObject.getJSONObject("user").getString("username");
        String thumbnail = itineraryObject.optString("thumbnail", null);
        String location = itineraryObject.optString("location", "Location not specified");
        String priceRange = itineraryObject.optString("price_range", "$");

        // Get tags
        List<String> tags = new ArrayList<>();
        JSONArray tagsArray = itineraryObject.getJSONArray("tags");
        for (int j = 0; j < tagsArray.length(); j++) {
            tags.add(tagsArray.getString(j));
        }

        return new ItineraryItem(id, title, description, rating, username, thumbnail, location, tags, priceRange);
    }

    private void loadSavedActivities() {
        Log.d(TAG, "Starting to load saved activities");
        new Thread(() -> {
            try {
                String jsonData = loadJSONFromAsset("sample_responses/activity_by_id.json");
                if (jsonData == null) {
                    Log.e(TAG, "Failed to load JSON data from assets");
                    return;
                }
                Log.d(TAG, "Successfully loaded JSON data");
                JSONObject jsonObject = new JSONObject(jsonData);
                JSONArray activities = jsonObject.getJSONArray("data");
                Log.d(TAG, "Total activities in JSON: " + activities.length());
                
                List<ActivityItem> newSavedActivities = new ArrayList<>();
                
                for (int i = 0; i < activities.length(); i++) {
                    JSONObject activity = activities.getJSONObject(i);
                    
                    // Check if the activity has been saved by the current user
                    if (activity.has("saved_by")) {
                        JSONArray savedBy = activity.getJSONArray("saved_by");
                        boolean isSaved = false;
                        for (int j = 0; j < savedBy.length(); j++) {
                            if (userId.equals(savedBy.getString(j))) {
                                isSaved = true;
                                break;
                            }
                        }

                        if (isSaved) {
                            JSONObject user = activity.getJSONObject("user");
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
                            newSavedActivities.add(activityItem);
                        }
                    }
                }

                Log.d(TAG, "Total saved activities found: " + newSavedActivities.size());
                
                // Update UI on the main thread
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        savedActivities.clear();
                        savedActivities.addAll(newSavedActivities);
                        
                        if (savedActivities.isEmpty()) {
                            Log.w(TAG, "No saved activities found for user: " + userId);
                            if (emptyStateText != null) {
                                emptyStateText.setVisibility(View.VISIBLE);
                            }
                        } else {
                            if (emptyStateText != null) {
                                emptyStateText.setVisibility(View.GONE);
                            }
                        }

                        if (savedActivitiesAdapter != null) {
                            savedActivitiesAdapter.notifyDataSetChanged();
                            Log.d(TAG, "Saved activities adapter notified of data change");
                        } else {
                            Log.e(TAG, "Saved activities adapter is null when trying to notify data change");
                        }
                    });
                }

            } catch (Exception e) {
                Log.e(TAG, "Error loading saved activities", e);
            }
        }).start();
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