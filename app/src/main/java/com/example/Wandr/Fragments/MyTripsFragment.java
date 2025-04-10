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

import com.example.Wandr.Activities.PlanTripActivity;
import com.example.Wandr.Adapters.MyTripsAdapter;
import com.example.Wandr.Models.ItineraryItem;
import com.example.Wandr.R;
import com.example.Wandr.utils.JsonFileManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MyTripsFragment extends Fragment implements MyTripsAdapter.OnTripClickListener {
    private static final String TAG = "MyTripsFragment";
    private RecyclerView recyclerView;
    private MyTripsAdapter adapter;
    private List<ItineraryItem> plannedTrips;
    private TextView emptyStateText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_trips, container, false);
        
        recyclerView = view.findViewById(R.id.my_trips_recycler_view);
        emptyStateText = view.findViewById(R.id.empty_state_text);
        
        // Set up RecyclerView with GridLayoutManager
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 2);
        recyclerView.setLayoutManager(layoutManager);
        
        plannedTrips = new ArrayList<>();
        adapter = new MyTripsAdapter(plannedTrips, this);
        recyclerView.setAdapter(adapter);
        
        loadPlannedTrips();
        
        return view;
    }

    private void loadPlannedTrips() {
        if (getContext() != null) {
            Log.d(TAG, "Loading planned trips...");
            plannedTrips.clear();
            
            try {
                // Read directly from assets
                InputStream is = getContext().getAssets().open("planned_trips.json");
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                StringBuilder sb = new StringBuilder();
                String line;
                
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                
                String jsonContent = sb.toString();
                Log.d(TAG, "Content of planned_trips.json: " + jsonContent);
                
                JSONObject root = new JSONObject(jsonContent);
                JSONArray tripsArray = root.getJSONArray("data");
                
                for (int i = 0; i < tripsArray.length(); i++) {
                    JSONObject tripJson = tripsArray.getJSONObject(i);
                    ItineraryItem trip = new ItineraryItem(
                        tripJson.optString("itinerary_id", UUID.randomUUID().toString()),
                        tripJson.getString("title"),
                        tripJson.getString("description"),
                        0.0, // default rating
                        "system", // default username
                        null, // no thumbnail
                        tripJson.optString("location", ""),
                        tripJson.has("tags") ? jsonArrayToList(tripJson.getJSONArray("tags")) : new ArrayList<>(),
                        tripJson.optString("price_range", "$")
                    );
                    trip.setDuration(tripJson.optString("duration", ""));
                    plannedTrips.add(trip);
                }
                
                Log.d(TAG, "Loaded " + plannedTrips.size() + " trips from assets");
            } catch (IOException | JSONException e) {
                Log.e(TAG, "Error loading trips from assets: " + e.getMessage());
                e.printStackTrace();
            }
            
            adapter.notifyDataSetChanged();
            
            // Update empty state visibility
            if (plannedTrips.isEmpty()) {
                Log.d(TAG, "No trips found, showing empty state");
                recyclerView.setVisibility(View.GONE);
                emptyStateText.setVisibility(View.VISIBLE);
                emptyStateText.setText("No trips planned yet");
            } else {
                Log.d(TAG, "Showing " + plannedTrips.size() + " trips");
                recyclerView.setVisibility(View.VISIBLE);
                emptyStateText.setVisibility(View.GONE);
            }
        } else {
            Log.e(TAG, "Context is null, cannot load trips");
        }
    }
    
    private List<String> jsonArrayToList(JSONArray jsonArray) throws JSONException {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < jsonArray.length(); i++) {
            list.add(jsonArray.getString(i));
        }
        return list;
    }

    @Override
    public void onTripClick(ItineraryItem trip) {
        try {
            // Read the planned_trips.json file
            InputStream is = getContext().getAssets().open("planned_trips.json");
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder sb = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            
            String jsonContent = sb.toString();
            Log.d(TAG, "Content of planned_trips.json: " + jsonContent);
            
            JSONObject root = new JSONObject(jsonContent);
            JSONArray tripsArray = root.getJSONArray("data");
            
            // Find the specific trip by itinerary_id
            JSONObject selectedTripJson = null;
            for (int i = 0; i < tripsArray.length(); i++) {
                JSONObject tripJson = tripsArray.getJSONObject(i);
                if (tripJson.getString("itinerary_id").equals(trip.getId())) {
                    selectedTripJson = tripJson;
                    break;
                }
            }
            
            if (selectedTripJson != null) {
                Log.d(TAG, "Found trip in JSON: " + selectedTripJson.toString(2));
                
                Intent intent = new Intent(getContext(), PlanTripActivity.class);
                intent.putExtra("itinerary_id", selectedTripJson.getString("itinerary_id"));
                intent.putExtra("trip_title", selectedTripJson.getString("title"));
                intent.putExtra("trip_description", selectedTripJson.getString("description"));
                intent.putExtra("trip_location", selectedTripJson.getString("location"));
                intent.putExtra("trip_duration", selectedTripJson.getString("duration"));
                intent.putExtra("trip_price_range", selectedTripJson.getString("price_range"));
                
                // Handle tags
                JSONArray tagsArray = selectedTripJson.getJSONArray("tags");
                String[] tags = new String[tagsArray.length()];
                for (int i = 0; i < tagsArray.length(); i++) {
                    tags[i] = tagsArray.getString(i);
                }
                intent.putExtra("trip_tags", tags);
                
                Log.d(TAG, "Starting PlanTripActivity with data: " +
                    "id=" + selectedTripJson.getString("itinerary_id") +
                    ", title=" + selectedTripJson.getString("title") +
                    ", description=" + selectedTripJson.getString("description") +
                    ", location=" + selectedTripJson.getString("location") +
                    ", duration=" + selectedTripJson.getString("duration") +
                    ", price_range=" + selectedTripJson.getString("price_range"));
                
                startActivity(intent);
            } else {
                Log.e(TAG, "Trip not found in planned_trips.json with ID: " + trip.getId());
            }
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Error loading trip data: " + e.getMessage());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPlannedTrips();
    }
} 