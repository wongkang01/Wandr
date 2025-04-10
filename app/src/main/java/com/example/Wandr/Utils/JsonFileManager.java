package com.example.Wandr.utils;

import android.content.Context;
import android.util.Log;

import com.example.Wandr.Models.ItineraryItem;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.nio.file.Files;

public class JsonFileManager {
    private static final String TAG = "JsonFileManager";
    private static final String PLANNED_TRIPS_FILE = "planned_trips.json";
    private static final String SAVED_ITINERARIES_FILE = "saved_itineraries.json";
    private static final String USER_ID = "550e8400-e29b-41d4-a716-446655440000"; // Default user ID

    public static void savePlannedTrip(Context context, ItineraryItem itinerary) {
        try {
            // Create or load existing trips
            List<ItineraryItem> trips = loadPlannedTrips(context);
            
            // Add new trip
            trips.add(itinerary);
            
            // Convert to JSON
            JSONObject root = new JSONObject();
            JSONArray tripsArray = new JSONArray();
            
            for (ItineraryItem trip : trips) {
                JSONObject tripJson = new JSONObject();
                tripJson.put("itinerary_id", trip.getId());
                tripJson.put("title", trip.getTitle());
                tripJson.put("description", trip.getDescription());
                tripJson.put("location", trip.getLocation());
                tripJson.put("duration", trip.getDuration());
                tripJson.put("price_range", trip.getPriceRange());
                
                // Add tags
                JSONArray tagsArray = new JSONArray();
                for (String tag : trip.getTags()) {
                    tagsArray.put(tag);
                }
                tripJson.put("tags", tagsArray);
                
                tripsArray.put(tripJson);
            }
            
            root.put("data", tripsArray);
            
            // Save to file
            FileOutputStream fos = context.openFileOutput(PLANNED_TRIPS_FILE, Context.MODE_PRIVATE);
            fos.write(root.toString().getBytes());
            fos.close();
            
            Log.d(TAG, "Successfully saved planned trip: " + itinerary.getTitle());
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Error saving planned trip", e);
        }
    }

    public static List<ItineraryItem> loadPlannedTrips(Context context) {
        List<ItineraryItem> trips = new ArrayList<>();
        try {
            File file = new File(context.getFilesDir(), PLANNED_TRIPS_FILE);
            if (file.exists()) {
                FileInputStream fis = context.openFileInput(PLANNED_TRIPS_FILE);
                BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
                StringBuilder sb = new StringBuilder();
                String line;
                
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                
                JSONObject root = new JSONObject(sb.toString());
                JSONArray tripsArray = root.getJSONArray("data");
                
                for (int i = 0; i < tripsArray.length(); i++) {
                    JSONObject tripJson = tripsArray.getJSONObject(i);
                    
                    String id = tripJson.getString("itinerary_id");
                    String title = tripJson.getString("title");
                    String description = tripJson.getString("description");
                    String location = tripJson.getString("location");
                    String duration = tripJson.getString("duration");
                    String priceRange = tripJson.getString("price_range");
                    
                    // Get tags
                    List<String> tags = new ArrayList<>();
                    JSONArray tagsArray = tripJson.getJSONArray("tags");
                    for (int j = 0; j < tagsArray.length(); j++) {
                        tags.add(tagsArray.getString(j));
                    }
                    
                    ItineraryItem trip = new ItineraryItem(
                        id,
                        title,
                        description,
                        0.0, // Initial rating
                        USER_ID,
                        null, // No thumbnail for planned trips
                        location,
                        tags,
                        priceRange
                    );
                    trip.setDuration(duration);
                    
                    trips.add(trip);
                }
                
                Log.d(TAG, "Successfully loaded " + trips.size() + " planned trips");
            }
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Error loading planned trips", e);
        }
        return trips;
    }

    public static void saveItinerary(Context context, JSONObject itinerary) {
        List<JSONObject> itineraries = getItineraries(context);
        itineraries.add(itinerary);
        
        try {
            JSONArray jsonArray = new JSONArray(itineraries);
            String jsonString = jsonArray.toString();
            
            FileOutputStream fos = context.openFileOutput(SAVED_ITINERARIES_FILE, Context.MODE_PRIVATE);
            fos.write(jsonString.getBytes());
            fos.close();
            
            Log.d(TAG, "Successfully saved itinerary");
        } catch (IOException e) {
            Log.e(TAG, "Error writing itinerary to file", e);
        }
    }

    public static List<JSONObject> getItineraries(Context context) {
        List<JSONObject> itineraries = new ArrayList<>();
        String jsonString = "";
        
        // First, read the file
        try {
            File file = new File(context.getFilesDir(), SAVED_ITINERARIES_FILE);
            if (file.exists()) {
                FileInputStream fis = context.openFileInput(SAVED_ITINERARIES_FILE);
                BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
                StringBuilder sb = new StringBuilder();
                String line;
                
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                jsonString = sb.toString();
            }
        } catch (IOException e) {
            Log.e(TAG, "Error reading itineraries file", e);
            return itineraries;
        }
        
        // Then, parse the JSON
        try {
            if (!jsonString.isEmpty()) {
                JSONArray jsonArray = new JSONArray(jsonString);
                for (int i = 0; i < jsonArray.length(); i++) {
                    itineraries.add(jsonArray.getJSONObject(i));
                }
                Log.d(TAG, "Successfully loaded " + itineraries.size() + " saved itineraries");
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing itineraries JSON", e);
        }
        
        return itineraries;
    }
} 