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
import com.example.Wandr.Utils.JsonFileManager;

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
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 1);
        recyclerView.setLayoutManager(layoutManager);
        
        plannedTrips = new ArrayList<>();
        adapter = new MyTripsAdapter(plannedTrips, this, requireContext());
        recyclerView.setAdapter(adapter);
        
        loadPlannedTrips();
        
        return view;
    }

    private void loadPlannedTrips() {
        if (getContext() != null) {
            Log.d(TAG, "Loading planned trips...");
            plannedTrips.clear();
            
            try {
                // Load trips from internal storage using JsonFileManager
                List<ItineraryItem> trips = JsonFileManager.loadPlannedTrips(getContext());
                Log.d(TAG, "Loaded " + trips.size() + " trips from storage");
                
                plannedTrips.addAll(trips);
                
                // Update UI
                if (plannedTrips.isEmpty()) {
                    emptyStateText.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    emptyStateText.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.notifyDataSetChanged();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error loading planned trips: " + e.getMessage());
                e.printStackTrace();
                emptyStateText.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }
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
            // Get all planned trips
            List<ItineraryItem> trips = JsonFileManager.loadPlannedTrips(getContext());
            
            // Find the specific trip by ID
            ItineraryItem selectedTrip = null;
            for (ItineraryItem t : trips) {
                if (t.getId().equals(trip.getId())) {
                    selectedTrip = t;
                    break;
                }
            }
            
            if (selectedTrip != null) {
                Log.d(TAG, "Found trip: " + selectedTrip.getTitle());
                
                Intent intent = new Intent(getContext(), PlanTripActivity.class);
                intent.putExtra("itinerary_id", selectedTrip.getId());
                intent.putExtra("trip_title", selectedTrip.getTitle());
                intent.putExtra("trip_description", selectedTrip.getDescription());
                intent.putExtra("trip_location", selectedTrip.getLocation());
                intent.putExtra("trip_duration", selectedTrip.getDuration());
                intent.putExtra("trip_price_range", selectedTrip.getPriceRange());
                
                // Handle tags
                String[] tags = selectedTrip.getTags().toArray(new String[0]);
                intent.putExtra("trip_tags", tags);
                
                Log.d(TAG, "Starting PlanTripActivity with data: " +
                    "id=" + selectedTrip.getId() +
                    ", title=" + selectedTrip.getTitle() +
                    ", description=" + selectedTrip.getDescription() +
                    ", location=" + selectedTrip.getLocation() +
                    ", duration=" + selectedTrip.getDuration() +
                    ", price_range=" + selectedTrip.getPriceRange());
                
                startActivity(intent);
            } else {
                Log.e(TAG, "Trip not found with ID: " + trip.getId());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading trip data: " + e.getMessage());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPlannedTrips();
    }
} 