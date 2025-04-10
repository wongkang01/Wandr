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
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class JsonFileManager {
    private static final String TAG = "JsonFileManager";
    private static final String PLANNED_TRIPS_FILE = "planned_trips.json";
    private static final String SAVED_ITINERARIES_FILE = "saved_itineraries.json";
    private static final String USER_ID = "550e8400-e29b-41d4-a716-446655440000"; // Default user ID

    public static void savePlannedTrip(Context context, ItineraryItem itinerary) {
        try {
            // Log the file path
            File file = new File(context.getFilesDir(), PLANNED_TRIPS_FILE);
            Log.d(TAG, "Saving planned trip to: " + file.getAbsolutePath());
            
            // Create or load existing trips
            List<ItineraryItem> trips = loadPlannedTrips(context);
            Log.d(TAG, "Current number of trips: " + trips.size());
            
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
            
            // Log the JSON content before saving
            Log.d(TAG, "Saving JSON content: " + root.toString(2));
            
            // Save to file
            FileOutputStream fos = context.openFileOutput(PLANNED_TRIPS_FILE, Context.MODE_PRIVATE);
            fos.write(root.toString().getBytes());
            fos.close();
            
            Log.d(TAG, "Successfully saved planned trip: " + itinerary.getTitle());
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Error saving planned trip", e);
        }
    }

    private static boolean verifyAssetsFile(Context context) {
        try {
            String[] assets = context.getAssets().list("");
            Log.d(TAG, "Available assets: " + String.join(", ", assets));
            
            for (String asset : assets) {
                if (asset.equals(PLANNED_TRIPS_FILE)) {
                    Log.d(TAG, "Found planned_trips.json in assets");
                    return true;
                }
            }
            Log.d(TAG, "planned_trips.json not found in assets");
            return false;
        } catch (IOException e) {
            Log.e(TAG, "Error checking assets: " + e.getMessage());
            return false;
        }
    }

    public static List<ItineraryItem> loadPlannedTrips(Context context) {
        List<ItineraryItem> trips = new ArrayList<>();
        Log.d(TAG, "Starting loadPlannedTrips");
        
        // First try to load from saved file
        try {
            File file = new File(context.getFilesDir(), PLANNED_TRIPS_FILE);
            Log.d(TAG, "Checking for planned_trips.json at: " + file.getAbsolutePath());
            Log.d(TAG, "File exists: " + file.exists());
            
            if (file.exists()) {
                Log.d(TAG, "Found planned_trips.json in app data directory");
                FileInputStream fis = context.openFileInput(PLANNED_TRIPS_FILE);
                BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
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
                    ItineraryItem trip = createItineraryItemFromJson(tripJson);
                    trips.add(trip);
                }
                
                Log.d(TAG, "Loaded " + trips.size() + " trips from planned_trips.json");
            } else {
                Log.d(TAG, "planned_trips.json not found in app data directory");
            }
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Error reading planned_trips.json: " + e.getMessage(), e);
        }
        
        // If no saved trips, load from assets
        if (trips.isEmpty()) {
            try {
                Log.d(TAG, "Attempting to load from assets/planned_trips.json");
                
                // List all available assets
                String[] assets = context.getAssets().list("");
                Log.d(TAG, "Available assets: " + String.join(", ", assets));
                
                // Check if planned_trips.json exists in assets
                boolean found = false;
                for (String asset : assets) {
                    if (asset.equals(PLANNED_TRIPS_FILE)) {
                        found = true;
                        break;
                    }
                }
                
                if (!found) {
                    Log.e(TAG, "planned_trips.json not found in assets directory");
                    return trips;
                }
                
                InputStream is = context.getAssets().open(PLANNED_TRIPS_FILE);
                Log.d(TAG, "Successfully opened assets/planned_trips.json");
                
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                StringBuilder sb = new StringBuilder();
                String line;
                
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                
                String jsonContent = sb.toString();
                Log.d(TAG, "Content of assets/planned_trips.json: " + jsonContent);
                
                JSONObject root = new JSONObject(jsonContent);
                JSONArray tripsArray = root.getJSONArray("data");
                
                for (int i = 0; i < tripsArray.length(); i++) {
                    JSONObject tripJson = tripsArray.getJSONObject(i);
                    ItineraryItem trip = createItineraryItemFromJson(tripJson);
                    trips.add(trip);
                }
                
                Log.d(TAG, "Loaded " + trips.size() + " trips from assets/planned_trips.json");
            } catch (IOException e) {
                Log.e(TAG, "Error reading assets/planned_trips.json: " + e.getMessage(), e);
                e.printStackTrace();
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing assets/planned_trips.json: " + e.getMessage(), e);
                e.printStackTrace();
            } catch (Exception e) {
                Log.e(TAG, "Unexpected error loading from assets: " + e.getMessage(), e);
                e.printStackTrace();
            }
        }
        
        Log.d(TAG, "Finished loadPlannedTrips with " + trips.size() + " trips");
        return trips;
    }

    private static ItineraryItem createItineraryItemFromJson(JSONObject json) throws JSONException {
        String id = json.optString("itinerary_id", UUID.randomUUID().toString());
        String title = json.getString("title");
        String description = json.getString("description");
        String location = json.optString("location", "");
        String duration = json.optString("duration", "");
        String priceRange = json.optString("price_range", "$");
        
        // Set default values for required fields
        double rating = json.optDouble("rating", 0.0);
        String username = json.optString("username", "system");
        String thumbnail = json.optString("thumbnail", null);
        
        // Handle tags
        List<String> tags = new ArrayList<>();
        if (json.has("tags")) {
            JSONArray tagsArray = json.getJSONArray("tags");
            for (int i = 0; i < tagsArray.length(); i++) {
                tags.add(tagsArray.getString(i));
            }
        }
        
        try {
            ItineraryItem item = new ItineraryItem(id, title, description, rating, username, thumbnail, location, tags, priceRange);
            item.setDuration(duration);
            return item;
        } catch (IllegalArgumentException e) {
            Log.e(TAG, "Error creating ItineraryItem: " + e.getMessage());
            Log.d(TAG, "JSON content: " + json.toString(2));
            throw new JSONException("Failed to create ItineraryItem: " + e.getMessage());
        }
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

    private static String getAvailableAssets(Context context) {
        try {
            StringBuilder sb = new StringBuilder();
            String[] assets = context.getAssets().list("");
            if (assets != null) {
                for (String asset : assets) {
                    sb.append(asset).append(", ");
                }
            }
            return sb.toString();
        } catch (IOException e) {
            return "Error listing assets: " + e.getMessage();
        }
    }
} 