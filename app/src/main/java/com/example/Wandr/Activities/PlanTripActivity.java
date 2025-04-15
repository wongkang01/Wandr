package com.example.Wandr.Activities;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.API.API;
import com.example.Wandr.Adapters.TimelineAdapter;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.Day;
import com.example.Wandr.Models.ItineraryItem;
import com.example.Wandr.R;
import com.example.Wandr.Utils.JsonFileManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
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
    private MaterialButton btnDelete;
    private MaterialButton btnPublish;
    private String currentItineraryId;
    private Dialog dialog;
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
            currentItineraryId = intent.getStringExtra("itinerary_id");
            Log.d("PlanTripActivity", "Received itinerary_id: " + currentItineraryId);
            
            if (currentItineraryId != null) {
                // We're editing an existing trip, show delete button
                btnDelete.setVisibility(View.VISIBLE);
                // Load the data
                Log.d("PlanTripActivity", "Loading itinerary with ID: " + currentItineraryId);
                
                // Post the load operation to ensure views are properly initialized
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (etTitle != null && etDescription != null && etLocation != null && 
                        etDuration != null && etTotalCost != null && cgTags != null) {
                        loadItinerary(currentItineraryId);
                    } else {
                        Log.e("PlanTripActivity", "Views not initialized properly, retrying in 100ms");
                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            if (etTitle != null && etDescription != null && etLocation != null && 
                                etDuration != null && etTotalCost != null && cgTags != null) {
                                loadItinerary(currentItineraryId);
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
        btnDelete = findViewById(R.id.btnDelete);
        btnPublish = findViewById(R.id.btnPublish);

        Log.d("PlanTripActivity", "Views initialized: " +
            "etTitle=" + (etTitle != null) +
            ", etLocation=" + (etLocation != null) +
            ", etDescription=" + (etDescription != null) +
            ", etDuration=" + (etDuration != null) +
            ", etTotalCost=" + (etTotalCost != null) +
            ", cgTags=" + (cgTags != null) +
            ", rvTimeline=" + (rvTimeline != null) +
            ", btnDelete=" + (btnDelete != null) +
            ", btnPublish=" + (btnPublish != null));

        ImageButton btnBack = findViewById(R.id.btnBack);
        MaterialButton btnAddTag = findViewById(R.id.btnAddTag);
        MaterialButton btnAddDay = findViewById(R.id.btnAddDay);
        MaterialButton btnSave = findViewById(R.id.btnSave);

        Log.d("PlanTripActivity", "Buttons initialized: " +
            "btnBack=" + (btnBack != null) +
            ", btnAddTag=" + (btnAddTag != null) +
            ", btnAddDay=" + (btnAddDay != null) +
            ", btnSave=" + (btnSave != null) +
            ", btnDelete=" + (btnDelete != null) +
            ", btnPublish=" + (btnPublish != null));

        btnBack.setOnClickListener(v -> finish());
        btnAddTag.setOnClickListener(v -> showAddTagDialog());
        btnAddDay.setOnClickListener(v -> addDay());
        btnSave.setOnClickListener(v -> saveItinerary());
        btnPublish.setOnClickListener(v -> publishItinerary());
        btnDelete.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Trip")
                .setMessage("Are you sure you want to delete this trip? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteTrip();
                })
                .setNegativeButton("Cancel", null)
                .show();
        });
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
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_tag, null);
        builder.setView(dialogView);
        builder.setTitle("Add Tags");

        LinearLayout tagsContainer = dialogView.findViewById(R.id.tagsContainer);
        API api = new API();
        SharedPreferences prefs = getSharedPreferences("WandrPrefs", Activity.MODE_PRIVATE);
        ArrayList<String> predefinedTags = api.getTags(prefs);

        for (String tag : predefinedTags) {
            // Inflate the custom layout
            View buttonView = getLayoutInflater().inflate(R.layout.item_tag_button, tagsContainer, false);
            MaterialButton button = buttonView.findViewById(R.id.tagButton);

            // Set the text
            button.setText(tag);

            // Set initial state
            if (tags.contains(tag)) {
                button.setSelected(true);
                button.setBackgroundColor(getResources().getColor(R.color.SecondaryBlue));
                button.setStrokeColor(ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
                button.setTextColor(getResources().getColor(R.color.PrimaryBlue));
            } else {
                button.setSelected(false);
                button.setBackgroundColor(getResources().getColor(R.color.White));
                button.setStrokeColor(ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
                button.setTextColor(getResources().getColor(R.color.SecondaryText));
            }

            // Set the click listener
            button.setOnClickListener(v -> {
                if (button.isSelected()) {
                    // Deselect the button
                    button.setSelected(false);
                    button.setBackgroundColor(getResources().getColor(R.color.White));
                    button.setStrokeColor(ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
                    button.setTextColor(getResources().getColor(R.color.SecondaryText));
                    removeTag(tag);
                } else {
                    // Select the button
                    button.setSelected(true);
                    button.setBackgroundColor(getResources().getColor(R.color.SecondaryBlue));
                    button.setStrokeColor(ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
                    button.setTextColor(getResources().getColor(R.color.PrimaryBlue));
                    addTag(tag);
                }
            });

            // Add the button to the layout
            tagsContainer.addView(buttonView);
        }

        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        dialog = builder.create();
        dialog.show();
    }

    private void addTag(String tag) {
        tags.add(tag);
        Chip chip = new Chip(this);
        chip.setText(tag);
        chip.setCloseIconVisible(true);
        chip.setCheckable(true);
        cgTags.addView(chip);
    }

    private void removeTag(String tag) {
        tags.remove(tag);
        // Find and remove the chip with the matching text
        for (int i = 0; i < cgTags.getChildCount(); i++) {
            View child = cgTags.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                if (chip.getText().toString().equals(tag)) {
                    cgTags.removeView(chip);
                    break;
                }
            }
        }
    }

    private void addDay() {
        int dayNumber = days.size() + 1;
        Day day = new Day(dayNumber, new ArrayList<>());
        days.add(day);
        timelineAdapter.notifyItemInserted(days.size() - 1);
        updateDuration();
    }

    private void updateDuration() {
        int numDays = days.size();
        etDuration.setText(String.format("%d day%s", numDays, numDays != 1 ? "s" : ""));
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

    public void updateTotalCost() {
        double totalCost = calculateTotalCost();
        etTotalCost.setText(String.format("$%.2f", totalCost));
    }

    private void loadItinerary(String itineraryId) {
        Log.d("PlanTripActivity", "Loading itinerary with ID: " + itineraryId);
        
        // Create a new thread for file reading and JSON parsing
        new Thread(() -> {
            try {
                // Get all planned trips
                List<ItineraryItem> trips = JsonFileManager.loadPlannedTrips(this);
                Log.d("PlanTripActivity", "Loaded " + trips.size() + " trips from storage");

                // Find the matching itinerary
                ItineraryItem selectedTrip = null;
                for (ItineraryItem trip : trips) {
                    if (trip.getId().equals(itineraryId)) {
                        selectedTrip = trip;
                        break;
                    }
                }

                if (selectedTrip != null) {
                    Log.d("PlanTripActivity", "Found matching trip: " + selectedTrip.getTitle());
                    
                    // Extract data from the itinerary
                    final String title = selectedTrip.getTitle();
                    final String description = selectedTrip.getDescription();
                    final String location = selectedTrip.getLocation();
                    final int duration = selectedTrip.getDuration();
                    final String priceRange = selectedTrip.getPriceRange();
                    final List<String> tagsList = selectedTrip.getTags();
                    
                    // Process days array before the lambda
                    final List<Day> finalDays = new ArrayList<>();
                    
                    // Convert days and activities
                    List<Day> itineraryDays = selectedTrip.getDays();
                    if (itineraryDays != null && !itineraryDays.isEmpty()) {
                        for (int i = 0; i < itineraryDays.size(); i++) {
                            Day itineraryDay = itineraryDays.get(i);
                            List<ActivityItem> activities = new ArrayList<>();
                            
                            // Convert activities
                            if (itineraryDay.getActivities() != null) {
                                for (ActivityItem activity : itineraryDay.getActivities()) {
                                    ActivityItem newActivity = new ActivityItem(
                                        UUID.randomUUID().toString(),
                                        activity.getTitle(),
                                        activity.getDescription(),
                                        0.0, // Default rating
                                        activity.getPrice(),
                                        "current_user", // Default username
                                        activity.getThumbnail(),
                                        activity.getLocation(),
                                        activity.getTime(),
                                        new ArrayList<>() // Empty tags list
                                    );
                                    activities.add(newActivity);
                                }
                            }
                            
                            Day day = new Day(i + 1, activities);
                            finalDays.add(day);
                        }
                    }
                    
                    // If no days were loaded, add a default day
                    if (finalDays.isEmpty()) {
                        Day defaultDay = new Day(1, new ArrayList<>());
                        finalDays.add(defaultDay);
                    }

                    // Update UI on the main thread
                    runOnUiThread(() -> {
                        try {
                            // Set the values in the UI
                            if (etTitle != null) {
                                etTitle.setText(title);
                                Log.d("PlanTripActivity", "Set title: " + title);
                            }
                            if (etDescription != null) {
                                etDescription.setText(description);
                                Log.d("PlanTripActivity", "Set description: " + description);
                            }
                            if (etLocation != null) {
                                etLocation.setText(location);
                                Log.d("PlanTripActivity", "Set location: " + location);
                            }
                            if (etDuration != null) {
                                etDuration.setText(String.format("%d day%s", duration, duration != 1 ? "s" : ""));
                                Log.d("PlanTripActivity", "Set duration: " + duration);
                            }
                            if (etTotalCost != null) {
                                etTotalCost.setText(priceRange);
                                Log.d("PlanTripActivity", "Set price range: " + priceRange);
                            }
                            if (cgTags != null) {
                                cgTags.removeAllViews();
                                for (String tag : tagsList) {
                                    Chip chip = new Chip(this);
                                    chip.setText(tag);
                                    chip.setClickable(false);
                                    chip.setCheckable(false);
                                    cgTags.addView(chip);
                                }
                                Log.d("PlanTripActivity", "Added " + tagsList.size() + " tags");
                            }

                            // Update days list
                            days.clear();
                            days.addAll(finalDays);
                            timelineAdapter.notifyDataSetChanged();
                            Log.d("PlanTripActivity", "Updated days list with " + days.size() + " days");

                        } catch (Exception e) {
                            Log.e("PlanTripActivity", "Error updating UI: " + e.getMessage());
                            e.printStackTrace();
                            Toast.makeText(this, "Error loading trip data", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    Log.e("PlanTripActivity", "No trip found with ID: " + itineraryId);
                    runOnUiThread(() -> Toast.makeText(this, "Trip not found", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                Log.e("PlanTripActivity", "Error loading itinerary: " + e.getMessage());
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error loading trip", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void saveItinerary() {
        // Validate required fields
        if (etTitle.getText().toString().trim().isEmpty()) {
            etTitle.setError("Trip title is required");
            return;
        }

        if (etDescription.getText().toString().trim().isEmpty()) {
            etDescription.setError("Trip description is required");
            return;
        }

        // Get all tags from the ChipGroup
        tags.clear();
        for (int i = 0; i < cgTags.getChildCount(); i++) {
            Chip chip = (Chip) cgTags.getChildAt(i);
            tags.add(chip.getText().toString());
        }

        // Create new ItineraryItem or update existing one
        String tripId = currentItineraryId != null ? currentItineraryId : UUID.randomUUID().toString();
        ItineraryItem newTrip = new ItineraryItem(
            tripId,
            etTitle.getText().toString().trim(),
            etDescription.getText().toString().trim(),
            0.0, // Default rating
            "current_user", // TODO: Replace with actual user
            null, // No thumbnail yet
            etLocation.getText().toString().trim(),
            new ArrayList<>(tags), // Create a new copy of the tags list
            etTotalCost.getText().toString().trim()
        );
        newTrip.setDuration(days.size()); // Set duration as integer

        // Save days and activities
        List<Day> itineraryDays = new ArrayList<>();
        for (int i = 0; i < this.days.size(); i++) {
            Day day = new Day(i + 1);
            List<ActivityItem> activities = new ArrayList<>();
            
            // Get activities for this day
            for (ActivityItem activity : this.days.get(i).getActivities()) {
                ActivityItem newActivity = new ActivityItem(
                    UUID.randomUUID().toString(),
                    activity.getTitle(),
                    activity.getDescription(),
                    0.0, // Default rating
                    activity.getPrice(),
                    "current_user", // Default username
                    activity.getThumbnail(),
                    activity.getLocation(),
                    activity.getTime(),
                    new ArrayList<>() // Empty tags list
                );
                activities.add(newActivity);
            }
            
            day.setActivities(activities);
            itineraryDays.add(day);
        }
        
        newTrip.setDays(itineraryDays);

        // Save to JSON file
        saveItineraryToStorage(newTrip);

        // Show success message
        Toast.makeText(this, "Trip saved successfully!", Toast.LENGTH_SHORT).show();
        
        // Return to previous screen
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

    private void deleteTrip() {
        if (currentItineraryId == null) {
            Toast.makeText(this, "Error: No trip selected", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Get all planned trips
            List<ItineraryItem> trips = JsonFileManager.loadPlannedTrips(this);
            
            // Find and remove the trip
            List<ItineraryItem> updatedTrips = new ArrayList<>();
            for (ItineraryItem trip : trips) {
                if (!trip.getId().equals(currentItineraryId)) {
                    updatedTrips.add(trip);
                }
            }

            // Clear the current file
            File file = new File(getFilesDir(), "planned_trips.json");
            if (file.exists()) {
                file.delete();
            }

            // Save the updated trips
            JSONObject root = new JSONObject();
            JSONArray tripsArray = new JSONArray();
            
            for (ItineraryItem trip : updatedTrips) {
                JSONObject tripJson = new JSONObject();
                tripJson.put("itinerary_id", trip.getId());
                tripJson.put("title", trip.getTitle());
                tripJson.put("description", trip.getDescription());
                tripJson.put("location", trip.getLocation());
                tripJson.put("duration", trip.getDuration());
                tripJson.put("price_range", trip.getPriceRange());
                
                JSONArray tagsArray = new JSONArray();
                for (String tag : trip.getTags()) {
                    tagsArray.put(tag);
                }
                tripJson.put("tags", tagsArray);

                // Add days and activities
                JSONArray daysArray = new JSONArray();
                if (trip.getDays() != null) {
                    for (Day day : trip.getDays()) {
                        JSONObject dayJson = new JSONObject();
                        dayJson.put("title", "Day " + day.getDayNumber());
                        
                        JSONArray activitiesArray = new JSONArray();
                        if (day.getActivities() != null) {
                            for (ActivityItem activity : day.getActivities()) {
                                JSONObject activityJson = new JSONObject();
                                activityJson.put("title", activity.getTitle());
                                activityJson.put("description", activity.getDescription());
                                activityJson.put("time", activity.getTime());
                                activityJson.put("location", activity.getLocation());
                                activityJson.put("cost", activity.getPrice());
                                activityJson.put("thumbnail", activity.getThumbnail());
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
            
            root.put("data", tripsArray);
            
            // Save to file
            FileOutputStream fos = openFileOutput("planned_trips.json", Context.MODE_PRIVATE);
            fos.write(root.toString().getBytes());
            fos.close();
            
            Log.d("PlanTripActivity", "Successfully deleted trip and saved updated list");
            
            // Show success message and finish activity
            Toast.makeText(this, "Trip deleted successfully", Toast.LENGTH_SHORT).show();
            finish();
        } catch (Exception e) {
            Log.e("PlanTripActivity", "Error deleting trip: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(this, "Error deleting trip", Toast.LENGTH_SHORT).show();
        }
    }

    private void publishItinerary() {
        // First save the itinerary
        saveItinerary();
        
        // Show success message
        Toast.makeText(this, "Itinerary published successfully!", Toast.LENGTH_SHORT).show();
        
        // Return to previous screen
        finish();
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