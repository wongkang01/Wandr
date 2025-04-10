package com.example.Wandr.Activities;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Adapters.TimelineAdapter;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.Day;
import com.example.Wandr.Models.ItineraryItem;
import com.example.Wandr.R;
import com.example.Wandr.utils.JsonFileManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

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

public class PlanTripActivity extends AppCompatActivity {
    private TextInputEditText etTitle;
    private TextInputEditText etLocation;
    private TextInputEditText etDescription;
    private TextInputEditText etDuration;
    private TextInputEditText etTotalCost;
    private ChipGroup cgTags;
    private RecyclerView rvTimeline;
    private TimelineAdapter timelineAdapter;
    private List<Day> days;
    private List<String> tags;
    public static final int REQUEST_CODE_ADD_ACTIVITY = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("PlanTripActivity", "onCreate called");
        
        // Set content view first
        setContentView(R.layout.activity_plan_trip);
        Log.d("PlanTripActivity", "Content view set");

        // Initialize views
        initViews();
        Log.d("PlanTripActivity", "Views initialized");

        // Setup timeline adapter
        days = new ArrayList<>();
        timelineAdapter = new TimelineAdapter(this, days);
        rvTimeline.setLayoutManager(new LinearLayoutManager(this));
        rvTimeline.setAdapter(timelineAdapter);
        Log.d("PlanTripActivity", "Timeline adapter setup complete");

        // Initialize tags list
        tags = new ArrayList<>();
        Log.d("PlanTripActivity", "Tags list initialized");

        // Setup click listeners
        setupClickListeners();
        Log.d("PlanTripActivity", "Click listeners setup complete");

        // Check if we're editing an existing trip
        Intent intent = getIntent();
        Log.d("PlanTripActivity", "Received intent: " + (intent != null ? "not null" : "null"));
        
        if (intent != null) {
            String itineraryId = intent.getStringExtra("itinerary_id");
            Log.d("PlanTripActivity", "Received itinerary_id: " + itineraryId);
            
            if (itineraryId != null) {
                // We're editing an existing trip, load the data
                Log.d("PlanTripActivity", "Loading itinerary with ID: " + itineraryId);
                
                // Post the load operation to ensure views are properly initialized
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (etTitle != null && etDescription != null && etLocation != null && 
                        etDuration != null && etTotalCost != null && cgTags != null) {
                        loadItinerary(itineraryId);
                    } else {
                        Log.e("PlanTripActivity", "Views not initialized properly, retrying in 100ms");
                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            if (etTitle != null && etDescription != null && etLocation != null && 
                                etDuration != null && etTotalCost != null && cgTags != null) {
                                loadItinerary(itineraryId);
                            } else {
                                Log.e("PlanTripActivity", "Views still not initialized after retry");
                                Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show();
                            }
                        }, 100);
                    }
                });
            } else {
                // We're creating a new trip, initialize with default values
                Log.d("PlanTripActivity", "Creating new trip");
                addDay(); // Add a default day
                updateDuration();
            }
        } else {
            Log.e("PlanTripActivity", "Intent is null");
        }
    }

    private void initViews() {
        Log.d("PlanTripActivity", "Initializing views...");
        
        etTitle = findViewById(R.id.etTitle);
        etLocation = findViewById(R.id.etLocation);
        etDescription = findViewById(R.id.etDescription);
        etDuration = findViewById(R.id.etDuration);
        etTotalCost = findViewById(R.id.etTotalCost);
        cgTags = findViewById(R.id.cgTags);
        rvTimeline = findViewById(R.id.rvTimeline);

        Log.d("PlanTripActivity", "Views initialized: " +
            "etTitle=" + (etTitle != null) +
            ", etLocation=" + (etLocation != null) +
            ", etDescription=" + (etDescription != null) +
            ", etDuration=" + (etDuration != null) +
            ", etTotalCost=" + (etTotalCost != null) +
            ", cgTags=" + (cgTags != null) +
            ", rvTimeline=" + (rvTimeline != null));

        ImageButton btnBack = findViewById(R.id.btnBack);
        MaterialButton btnAddTag = findViewById(R.id.btnAddTag);
        MaterialButton btnAddDay = findViewById(R.id.btnAddDay);
        MaterialButton btnSave = findViewById(R.id.btnSave);

        Log.d("PlanTripActivity", "Buttons initialized: " +
            "btnBack=" + (btnBack != null) +
            ", btnAddTag=" + (btnAddTag != null) +
            ", btnAddDay=" + (btnAddDay != null) +
            ", btnSave=" + (btnSave != null));

        btnBack.setOnClickListener(v -> finish());
        btnAddTag.setOnClickListener(v -> showAddTagDialog());
        btnAddDay.setOnClickListener(v -> addDay());
        btnSave.setOnClickListener(v -> saveItinerary());
    }

    private void setupClickListeners() {
        // Tag removal
        cgTags.setOnCheckedChangeListener((group, checkedId) -> {
            Chip chip = group.findViewById(checkedId);
            if (chip != null) {
                group.removeView(chip);
                tags.remove(chip.getText().toString());
            }
        });
    }

    private void showAddTagDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_tag, null);
        EditText etTag = dialogView.findViewById(R.id.etTag);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Add Tag")
                .setView(dialogView)
                .setPositiveButton("Add", (dialog, which) -> {
                    String tag = etTag.getText().toString().trim();
                    if (!TextUtils.isEmpty(tag) && !tags.contains(tag)) {
                        addTag(tag);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addTag(String tag) {
        tags.add(tag);
        Chip chip = new Chip(this);
        chip.setText(tag);
        chip.setCloseIconVisible(true);
        chip.setCheckable(true);
        cgTags.addView(chip);
    }

    private void addDay() {
        int dayNumber = days.size() + 1;
        Day day = new Day(dayNumber, new ArrayList<>());
        days.add(day);
        timelineAdapter.notifyItemInserted(days.size() - 1);
        updateDuration();
    }

    private void updateDuration() {
        etDuration.setText(String.format("%d day%s", days.size(), days.size() != 1 ? "s" : ""));
    }

    private double calculateTotalCost() {
        double totalCost = 0.0;
        for (Day day : days) {
            for (ActivityItem activity : day.getActivities()) {
                totalCost += activity.getPrice();
            }
        }
        return totalCost;
    }

    private void updateTotalCost() {
        double totalCost = calculateTotalCost();
        etTotalCost.setText(String.format("$%.2f", totalCost));
    }

    private void loadItinerary(String itineraryId) {
        Log.d("PlanTripActivity", "Loading itinerary with ID: " + itineraryId);
        
        new Thread(() -> {
            try {
                // Read the planned_trips.json file using application context
                InputStream is = getApplicationContext().getAssets().open("planned_trips.json");
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                StringBuilder sb = new StringBuilder();
                String line;
                
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                
                String jsonContent = sb.toString();
                Log.d("PlanTripActivity", "Content of planned_trips.json: " + jsonContent);
                
                JSONObject root = new JSONObject(jsonContent);
                JSONArray tripsArray = root.getJSONArray("data");
                
                // Find the specific trip by itinerary_id
                JSONObject selectedTripJson = null;
                for (int i = 0; i < tripsArray.length(); i++) {
                    JSONObject tripJson = tripsArray.getJSONObject(i);
                    if (tripJson.getString("itinerary_id").equals(itineraryId)) {
                        selectedTripJson = tripJson;
                        break;
                    }
                }
                
                if (selectedTripJson != null) {
                    Log.d("PlanTripActivity", "Found trip in JSON: " + selectedTripJson.toString(2));
                    
                    // Parse the data
                    String title = selectedTripJson.getString("title");
                    String description = selectedTripJson.getString("description");
                    String location = selectedTripJson.getString("location");
                    String duration = selectedTripJson.getString("duration");
                    String priceRange = selectedTripJson.getString("price_range");
                    JSONArray tagsArray = selectedTripJson.getJSONArray("tags");
                    
                    // Update UI on main thread
                    runOnUiThread(() -> {
                        try {
                            // Ensure views are initialized
                            if (etTitle == null || etDescription == null || etLocation == null || 
                                etDuration == null || etTotalCost == null || cgTags == null) {
                                Log.e("PlanTripActivity", "Views not initialized properly");
                                return;
                            }
                            
                            Log.d("PlanTripActivity", "Setting UI values: " +
                                "title=" + title +
                                ", description=" + description +
                                ", location=" + location +
                                ", duration=" + duration +
                                ", priceRange=" + priceRange);
                            
                            etTitle.setText(title);
                            etDescription.setText(description);
                            etLocation.setText(location);
                            etDuration.setText(duration);
                            etTotalCost.setText(priceRange);
                            
                            // Clear existing tags
                            cgTags.removeAllViews();
                            tags.clear();
                            
                            // Add tags
                            for (int i = 0; i < tagsArray.length(); i++) {
                                addTag(tagsArray.getString(i));
                            }
                            
                            // Load days if they exist
                            if (selectedTripJson.has("days")) {
                                JSONArray daysArray = selectedTripJson.getJSONArray("days");
                                days.clear();
                                for (int i = 0; i < daysArray.length(); i++) {
                                    JSONObject dayJson = daysArray.getJSONObject(i);
                                    Day day = new Day(i + 1, new ArrayList<>());
                                    days.add(day);
                                }
                                timelineAdapter.notifyDataSetChanged();
                            } else {
                                // Add a default day if no days exist
                                addDay();
                            }
                            
                            Log.d("PlanTripActivity", "UI updated with trip data");
                        } catch (JSONException e) {
                            Log.e("PlanTripActivity", "Error setting UI values: " + e.getMessage());
                            runOnUiThread(() -> Toast.makeText(this, "Error loading trip data", Toast.LENGTH_SHORT).show());
                        }
                    });
                } else {
                    Log.e("PlanTripActivity", "Trip not found in planned_trips.json with ID: " + itineraryId);
                    runOnUiThread(() -> Toast.makeText(this, "Error loading trip data", Toast.LENGTH_SHORT).show());
                }
            } catch (IOException | JSONException e) {
                Log.e("PlanTripActivity", "Error loading trip data: " + e.getMessage());
                runOnUiThread(() -> Toast.makeText(this, "Error loading trip data", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void saveItinerary() {
        // Validate required fields
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String location = etLocation.getText().toString().trim();

        if (title.isEmpty()) {
            showError(etTitle, "Title is required");
            return;
        }

        if (description.isEmpty()) {
            showError(etDescription, "Description is required");
            return;
        }

        if (location.isEmpty()) {
            showError(etLocation, "Location is required");
            return;
        }

        // Calculate total cost
        double totalCost = calculateTotalCost();

        // Create new itinerary
        ItineraryItem itinerary = new ItineraryItem(
                UUID.randomUUID().toString(),
                title,
                description,
                0.0, // Initial rating
                "traveler123", // TODO: Get actual username
                null, // TODO: Add thumbnail
                location,
                tags,
                String.format("$%.2f", totalCost)
        );

        // Set duration
        itinerary.setDuration(String.format("%d day%s", days.size(), days.size() != 1 ? "s" : ""));

        // Save itinerary to storage
        saveItineraryToStorage(itinerary);

        Toast.makeText(this, "Itinerary saved!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void saveItineraryToStorage(ItineraryItem itinerary) {
        try {
            // Save using savePlannedTrip instead of saveItinerary
            JsonFileManager.savePlannedTrip(this, itinerary);
            Log.d("PlanTripActivity", "Successfully saved itinerary: " + itinerary.getTitle());
        } catch (Exception e) {
            Log.e("PlanTripActivity", "Error saving itinerary: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(this, "Error saving itinerary", Toast.LENGTH_SHORT).show();
        }
    }

    private void showError(TextInputEditText editText, String error) {
        View parent = (View) editText.getParent();
        while (parent != null && !(parent instanceof TextInputLayout)) {
            parent = (View) parent.getParent();
        }
        
        if (parent instanceof TextInputLayout) {
            TextInputLayout layout = (TextInputLayout) parent;
            layout.setError(error);
            editText.requestFocus();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_ADD_ACTIVITY && resultCode == RESULT_OK && data != null) {
            ActivityItem selectedActivity = (ActivityItem) data.getSerializableExtra("selected_activity");
            int dayNumber = data.getIntExtra("day_number", 1) - 1; // Convert to 0-based index
            
            if (dayNumber >= 0 && dayNumber < days.size()) {
                Day day = days.get(dayNumber);
                day.getActivities().add(selectedActivity);
                timelineAdapter.notifyItemChanged(dayNumber);
                updateTotalCost();
            }
        }
    }
} 