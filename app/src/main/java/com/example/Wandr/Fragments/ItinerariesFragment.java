package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Activities.ItineraryPageActivity;
import com.example.Wandr.Adapters.UserItineraryGridAdapter;
import com.example.Wandr.Models.ItineraryItem;
import com.example.Wandr.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ItinerariesFragment extends Fragment {
    private static final String TAG = "ItinerariesFragment";
    private RecyclerView recyclerView;
    private List<ItineraryItem> userItineraries = new ArrayList<>();
    private UserItineraryGridAdapter itineraryGridAdapter;
    private String userId = "550e8400-e29b-41d4-a716-446655440000"; // Default user ID

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_grid_list, container, false);
        
        recyclerView = view.findViewById(R.id.recyclerView);
        setupItineraryGrid();
        
        return view;
    }

    private void setupItineraryGrid() {
        Log.d(TAG, "Setting up itinerary grid");
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        itineraryGridAdapter = new UserItineraryGridAdapter(getContext(), userItineraries, position -> {
            // Navigate to ItineraryPageActivity when an itinerary is clicked
            Intent intent = new Intent(getContext(), ItineraryPageActivity.class);
            intent.putExtra("itinerary_id", userItineraries.get(position).getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(itineraryGridAdapter);
        loadUserItineraries();
    }

    private void loadUserItineraries() {
        try {
            String jsonString = loadJSONFromAsset("sample_responses/itineraries.json");
            if (jsonString == null) {
                Log.e(TAG, "Failed to load itineraries JSON");
                return;
            }

            JSONObject jsonObject = new JSONObject(jsonString);
            JSONArray itineraries = jsonObject.getJSONArray("data");

            userItineraries.clear();
            for (int i = 0; i < itineraries.length(); i++) {
                JSONObject itineraryObject = itineraries.getJSONObject(i);
                JSONObject user = itineraryObject.getJSONObject("user");
                
                if (userId.equals(user.getString("uuid"))) {
                    ItineraryItem item = createItineraryItemFromJson(itineraryObject);
                    userItineraries.add(item);
                }
            }

            if (itineraryGridAdapter != null) {
                itineraryGridAdapter.notifyDataSetChanged();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error loading itineraries: " + e.getMessage());
            e.printStackTrace();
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
            loadUserItineraries();
        }
    }
} 