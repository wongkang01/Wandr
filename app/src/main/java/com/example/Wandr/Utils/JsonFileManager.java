package com.example.Wandr.utils;

import android.content.Context;
import android.util.Log;

import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.Day;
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
            
            // Check if this is an update to an existing trip
            boolean isUpdate = false;
            for (int i = 0; i < trips.size(); i++) {
                if (trips.get(i).getId().equals(itinerary.getId())) {
                    trips.set(i, itinerary); // Replace the old trip with the updated one
                    isUpdate = true;
                    Log.d(TAG, "Updating existing trip with ID: " + itinerary.getId());
                    break;
                }
            }
            
            // If it's not an update, add as new trip
            if (!isUpdate) {
                trips.add(itinerary);
                Log.d(TAG, "Adding new trip with ID: " + itinerary.getId());
            }
            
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
                if (trip.getTags() != null) {
                    for (String tag : trip.getTags()) {
                        tagsArray.put(tag);
                    }
                }
                tripJson.put("tags", tagsArray);

                // Add days and activities
                JSONArray daysArray = new JSONArray();
                List<Day> tripDays = trip.getDays();
                if (tripDays != null) {
                    Log.d(TAG, "Saving " + tripDays.size() + " days for trip: " + trip.getTitle());
                    for (int i = 0; i < tripDays.size(); i++) {
                        Day day = tripDays.get(i);
                        JSONObject dayJson = new JSONObject();
                        dayJson.put("title", "Day " + (i + 1));
                        
                        JSONArray activitiesArray = new JSONArray();
                        List<ActivityItem> dayActivities = day.getActivities();
                        if (dayActivities != null) {
                            Log.d(TAG, "Saving " + dayActivities.size() + " activities for Day " + (i + 1));
                            for (ActivityItem activity : dayActivities) {
                                JSONObject activityJson = new JSONObject();
                                activityJson.put("title", activity.getTitle());
                                activityJson.put("description", activity.getDescription());
                                activityJson.put("time", activity.getTime());
                                activityJson.put("location", activity.getLocation());
                                activityJson.put("cost", activity.getPrice());
                                String thumbnail = activity.getThumbnail();
                                if (thumbnail != null) {
                                    activityJson.put("thumbnail", thumbnail);
                                    Log.d(TAG, "Saved thumbnail for activity: " + activity.getTitle());
                                }
                                activitiesArray.put(activityJson);
                            }
                        }
                        dayJson.put("activities", activitiesArray);
                        daysArray.put(dayJson);
                    }
                }
                tripJson.put("days", daysArray);
                tripsArray.put(tripJson);
            }
            
            // Wrap the trips array in a "data" object
            root.put("data", tripsArray);
            
            // Save to file
            FileOutputStream fos = context.openFileOutput(PLANNED_TRIPS_FILE, Context.MODE_PRIVATE);
            fos.write(root.toString().getBytes());
            fos.close();
            
            Log.d(TAG, "Successfully saved planned trips");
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
        try {
            File file = new File(context.getFilesDir(), PLANNED_TRIPS_FILE);
            if (!file.exists()) {
                Log.d(TAG, "No planned trips file exists yet");
                return trips;
            }

            FileInputStream fis = context.openFileInput(PLANNED_TRIPS_FILE);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line);
            }
            reader.close();
            fis.close();

            // Log the loaded JSON content
            Log.d(TAG, "Loaded JSON content: " + content.toString());

            JSONObject root = new JSONObject(content.toString());
            JSONArray tripsArray = root.getJSONArray("data");

            for (int i = 0; i < tripsArray.length(); i++) {
                JSONObject tripJson = tripsArray.getJSONObject(i);
                
                // Load tags first
                List<String> tags = new ArrayList<>();
                JSONArray tagsArray = tripJson.getJSONArray("tags");
                for (int j = 0; j < tagsArray.length(); j++) {
                    tags.add(tagsArray.getString(j));
                }

                // Create new ItineraryItem with required fields
                ItineraryItem trip = new ItineraryItem(
                    tripJson.getString("itinerary_id"),
                    tripJson.getString("title"),
                    tripJson.optString("description", ""),
                    0.0, // Default rating
                    "current_user", // Default username
                    null, // No thumbnail
                    tripJson.getString("location"),
                    tags,
                    tripJson.getString("price_range")
                );

                // Set duration
                trip.setDuration(tripJson.getInt("duration"));

                // Load days and activities
                List<Day> days = new ArrayList<>();
                JSONArray daysArray = tripJson.getJSONArray("days");
                Log.d(TAG, "Loading " + daysArray.length() + " days for trip: " + trip.getTitle());
                
                for (int j = 0; j < daysArray.length(); j++) {
                    JSONObject dayJson = daysArray.getJSONObject(j);
                    Day day = new Day(j + 1);
                    
                    List<ActivityItem> activities = new ArrayList<>();
                    JSONArray activitiesArray = dayJson.getJSONArray("activities");
                    Log.d(TAG, "Loading " + activitiesArray.length() + " activities for Day " + (j + 1));
                    
                    for (int k = 0; k < activitiesArray.length(); k++) {
                        JSONObject activityJson = activitiesArray.getJSONObject(k);
                        String activityId = UUID.randomUUID().toString(); // Generate a unique ID for the activity
                        String title = activityJson.getString("title");
                        String description = activityJson.getString("description");
                        String time = activityJson.getString("time");
                        String location = activityJson.getString("location");
                        double cost = activityJson.getDouble("cost");
                        String thumbnail = activityJson.optString("thumbnail", null);
                        
                        // Create ActivityItem with all required fields
                        ActivityItem activityItem = new ActivityItem(
                            activityId,
                            title,
                            description,
                            0.0, // Default rating
                            cost,
                            "current_user", // Default username
                            thumbnail,
                            location,
                            time,
                            new ArrayList<>() // Empty tags list for now
                        );
                        activities.add(activityItem);
                    }
                    day.setActivities(activities);
                    days.add(day);
                }
                trip.setDays(days);
                trips.add(trip);
                
                Log.d(TAG, "Successfully loaded trip: " + trip.getTitle());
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