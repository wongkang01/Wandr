package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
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

import java.util.ArrayList;
import java.util.List;

public class MyTripsFragment extends Fragment implements MyTripsAdapter.OnTripClickListener {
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
            plannedTrips.clear();
            plannedTrips.addAll(JsonFileManager.loadPlannedTrips(getContext()));
            adapter.notifyDataSetChanged();
            
            // Update empty state visibility
            if (plannedTrips.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                emptyStateText.setVisibility(View.VISIBLE);
                emptyStateText.setText("No trips planned yet");
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                emptyStateText.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void onTripClick(ItineraryItem trip) {
        Intent intent = new Intent(getContext(), PlanTripActivity.class);
        intent.putExtra("trip_id", trip.getId());
        intent.putExtra("trip_title", trip.getTitle());
        intent.putExtra("trip_description", trip.getDescription());
        intent.putExtra("trip_location", trip.getLocation());
        intent.putExtra("trip_duration", trip.getDuration());
        intent.putExtra("trip_price_range", trip.getPriceRange());
        intent.putExtra("trip_tags", trip.getTags().toArray(new String[0]));
        startActivity(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPlannedTrips();
    }
} 