package com.example.Wandr.utils;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class JsonFileManager {
    private static final String TAG = "JsonFileManager";
    private static final String ITINERARIES_FILE = "itineraries.json";

    public static void saveItinerary(Context context, JSONObject itinerary) {
        try {
            JSONArray itineraries = loadItineraries(context);
            itineraries.put(itinerary);

            File file = new File(context.getFilesDir(), ITINERARIES_FILE);
            Log.d(TAG, "Saving itinerary to: " + file.getAbsolutePath());
            
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(itineraries.toString().getBytes(StandardCharsets.UTF_8));
            fos.close();
            
            Log.d(TAG, "Successfully saved itinerary. Total itineraries: " + itineraries.length());
        } catch (IOException e) {
            Log.e(TAG, "Error saving itinerary", e);
        } catch (JSONException e) {
            Log.e(TAG, "Error creating JSON array", e);
        }
    }

    public static JSONArray loadItineraries(Context context) {
        try {
            File file = new File(context.getFilesDir(), ITINERARIES_FILE);
            Log.d(TAG, "Loading itineraries from: " + file.getAbsolutePath());
            
            if (!file.exists()) {
                Log.d(TAG, "Itineraries file does not exist, creating new one");
                return new JSONArray();
            }

            FileInputStream fis = new FileInputStream(file);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
            fis.close();

            String jsonString = sb.toString();
            if (jsonString.isEmpty()) {
                Log.d(TAG, "Empty itineraries file, returning new JSON array");
                return new JSONArray();
            }

            JSONArray itineraries = new JSONArray(jsonString);
            Log.d(TAG, "Successfully loaded " + itineraries.length() + " itineraries");
            return itineraries;
        } catch (IOException e) {
            Log.e(TAG, "Error loading itineraries", e);
            return new JSONArray();
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing itineraries JSON", e);
            return new JSONArray();
        }
    }

    public static List<JSONObject> getItineraries(Context context) {
        List<JSONObject> itineraries = new ArrayList<>();
        try {
            JSONArray jsonArray = loadItineraries(context);
            for (int i = 0; i < jsonArray.length(); i++) {
                itineraries.add(jsonArray.getJSONObject(i));
            }
            Log.d(TAG, "Retrieved " + itineraries.size() + " itineraries");
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing itineraries", e);
        }
        return itineraries;
    }
} 