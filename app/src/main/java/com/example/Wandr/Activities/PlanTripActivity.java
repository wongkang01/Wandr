package com.example.Wandr.Activities;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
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
        setContentView(R.layout.activity_plan_trip);

        // Initialize views
        initViews();

        // Setup timeline adapter
        days = new ArrayList<>();
        timelineAdapter = new TimelineAdapter(this, days);
        rvTimeline.setLayoutManager(new LinearLayoutManager(this));
        rvTimeline.setAdapter(timelineAdapter);

        // Initialize tags list
        tags = new ArrayList<>();

        // Setup click listeners
        setupClickListeners();

        // Load existing itinerary if editing
        String itineraryId = getIntent().getStringExtra("itinerary_id");
        if (itineraryId != null) {
            loadItinerary(itineraryId);
        }
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etLocation = findViewById(R.id.etLocation);
        etDescription = findViewById(R.id.etDescription);
        etDuration = findViewById(R.id.etDuration);
        etTotalCost = findViewById(R.id.etTotalCost);
        cgTags = findViewById(R.id.cgTags);
        rvTimeline = findViewById(R.id.rvTimeline);

        ImageButton btnBack = findViewById(R.id.btnBack);
        MaterialButton btnAddTag = findViewById(R.id.btnAddTag);
        MaterialButton btnAddDay = findViewById(R.id.btnAddDay);
        MaterialButton btnSave = findViewById(R.id.btnSave);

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
        // TODO: Load itinerary from storage
        // For now, we'll just show a toast
        Toast.makeText(this, "Loading itinerary...", Toast.LENGTH_SHORT).show();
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
            // Convert ItineraryItem to JSONObject
            JSONObject itineraryJson = new JSONObject();
            itineraryJson.put("itinerary_id", itinerary.getId());
            itineraryJson.put("title", itinerary.getTitle());
            itineraryJson.put("description", itinerary.getDescription());
            itineraryJson.put("rating", itinerary.getRating());
            itineraryJson.put("username", itinerary.getUsername());
            itineraryJson.put("thumbnail", itinerary.getThumbnail());
            itineraryJson.put("location", itinerary.getLocation());
            itineraryJson.put("price_range", itinerary.getPriceRange());
            itineraryJson.put("duration", itinerary.getDuration());

            // Add tags
            JSONArray tagsArray = new JSONArray();
            for (String tag : itinerary.getTags()) {
                tagsArray.put(tag);
            }
            itineraryJson.put("tags", tagsArray);

            // Add user object
            JSONObject userJson = new JSONObject();
            userJson.put("username", itinerary.getUsername());
            itineraryJson.put("user", userJson);

            // Log the JSON before saving
            Log.d("PlanTripActivity", "Saving itinerary JSON: " + itineraryJson.toString());

            // Save to JSON file
            JsonFileManager.saveItinerary(this, itineraryJson);
            Log.d("PlanTripActivity", "Successfully saved itinerary: " + itinerary.getTitle());
        } catch (JSONException e) {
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