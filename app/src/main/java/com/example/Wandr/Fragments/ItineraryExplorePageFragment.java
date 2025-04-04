package com.example.Wandr.Fragments;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Toast;
import android.widget.PopupWindow;
import android.view.Gravity;
import android.view.ViewGroup.LayoutParams;
import android.graphics.drawable.ColorDrawable;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Adapters.ExploreSectionsAdapter;
import com.example.Wandr.Adapters.HorizontalItemAdapter;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.ExploreSection;
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ItineraryExplorePageFragment extends Fragment implements HorizontalItemAdapter.OnItemClickListener {
    private RecyclerView rvSections;
    private ExploreSectionsAdapter sectionsAdapter;
    private List<ExploreSection> sections;
    private List<ExploreSection> allSections;
    private EditText searchEditText;
    private Set<String> selectedTags = new HashSet<>();
    private View view;
    private MaterialButton selectedButton;
    private PopupWindow dropdownPopup;
    private boolean isDropdownVisible = false;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                         Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_itinerary_explore_page, container, false);

        // Initialize sections list
        sections = new ArrayList<>();
        allSections = new ArrayList<>();

        // Initialize RecyclerView with correct ID
        rvSections = view.findViewById(R.id.rvSections);
        rvSections.setLayoutManager(new LinearLayoutManager(getContext()));

        // Set up adapter
        sectionsAdapter = new ExploreSectionsAdapter(getContext(), sections, this);
        rvSections.setAdapter(sectionsAdapter);

        // Initialize EditText for search
        searchEditText = view.findViewById(R.id.searchEditText);
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No action needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterSections(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                // No action needed
            }
        });

        // Set up toggle button with custom dropdown
        setupToggleButton(view);

        // Set up filter button
        MaterialButton filterButton = view.findViewById(R.id.filterButton);
        filterButton.setOnClickListener(v -> {
            // Navigate to filter fragment using fragment transaction
            if (getParentFragment() != null) {
                ExploreFilterFragment filterFragment = new ExploreFilterFragment();
                FragmentTransaction transaction = getParentFragment().getChildFragmentManager().beginTransaction();
                transaction.replace(R.id.explore_container, filterFragment);
                transaction.addToBackStack(null);
                transaction.commit();
            }
        });

        // Load data from JSON
        loadDataFromJson();

        // Dynamically add buttons based on tags
        LinearLayout tagsLinearLayout = view.findViewById(R.id.tagsLinearLayout);
        addTagButtons(tagsLinearLayout);

        return view;
    }

    private void loadDataFromJson() {
        try {
            // Load JSON file from assets
            InputStream is = requireContext().getAssets().open("sample_responses/itineraries.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, StandardCharsets.UTF_8);

            // Parse JSON
            JSONObject obj = new JSONObject(json);
            JSONArray dataArray = obj.getJSONArray("data");

            // Create lists to store all items for different sections
            List<ActivityItem> allItems = new ArrayList<>();
            List<ActivityItem> popularItems = new ArrayList<>();
            Map<String, List<ActivityItem>> continentMap = new HashMap<>();
            List<ActivityItem> budgetItems = new ArrayList<>();
            List<ActivityItem> midRangeItems = new ArrayList<>();
            List<ActivityItem> luxuryItems = new ArrayList<>();

            // Process all itineraries
            for (int i = 0; i < dataArray.length(); i++) {
                JSONObject itinerary = dataArray.getJSONObject(i);
                
                // Skip incomplete itineraries
                if (!itinerary.has("tags")) {
                    continue;
                }
                
                // Extract data from JSON
                String id = itinerary.getString("itinerary_id");
                String title = itinerary.getString("title");
                String description = itinerary.getString("description");
                double rating = itinerary.getDouble("rating");
                double price = itinerary.optDouble("price", 0.0);
                String username = itinerary.getString("user");
                String thumbnail = itinerary.getString("thumbnail");
                String location = itinerary.optString("location", "");
                
                // Extract tags
                JSONArray tagsArray = itinerary.getJSONArray("tags");
                List<String> tags = new ArrayList<>();
                for (int j = 0; j < tagsArray.length(); j++) {
                    tags.add(tagsArray.getString(j));
                }
                
                // Create ActivityItem
                ActivityItem activityItem = new ActivityItem(
                    id, title, description, rating, price, username, thumbnail, location, tags
                );
                
                // Add to all items
                allItems.add(activityItem);
                
                // Add to popular items if rating is high
                if (rating >= 4.5) {
                    popularItems.add(activityItem);
                }
                
                // Add to continent sections
                for (String tag : tags) {
                    switch (tag.toLowerCase()) {
                        case "asia":
                        case "europe":
                        case "north america":
                        case "south america":
                        case "africa":
                        case "oceania":
                            if (!continentMap.containsKey(tag)) {
                                continentMap.put(tag, new ArrayList<>());
                            }
                            continentMap.get(tag).add(activityItem);
                            break;
                    }
                }
                
                // Add to price sections
                if (price < 20) {
                    budgetItems.add(activityItem);
                } else if (price < 50) {
                    midRangeItems.add(activityItem);
                } else {
                    luxuryItems.add(activityItem);
                }
            }
            
            // Create sections
            // Popular section
            if (!popularItems.isEmpty()) {
                sections.add(new ExploreSection("Popular", popularItems));
            }
            
            // Continent sections
            for (Map.Entry<String, List<ActivityItem>> entry : continentMap.entrySet()) {
                if (!entry.getValue().isEmpty()) {
                    sections.add(new ExploreSection(entry.getKey(), entry.getValue()));
                }
            }
            
            // Price sections
            if (!budgetItems.isEmpty()) {
                sections.add(new ExploreSection("Budget Friendly", budgetItems));
            }
            
            if (!midRangeItems.isEmpty()) {
                sections.add(new ExploreSection("Mid-Range", midRangeItems));
            }
            
            if (!luxuryItems.isEmpty()) {
                sections.add(new ExploreSection("Luxury Experiences", luxuryItems));
            }

            // Store all sections for filtering
            allSections.addAll(sections);
            
            // Notify adapter of data change
            sectionsAdapter.notifyDataSetChanged();

        } catch (IOException | JSONException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Error loading data", Toast.LENGTH_SHORT).show();
        }
    }

    private void filterSections(String query) {
        sections.clear();
        if (query.isEmpty() && selectedButton == null) {
            sections.addAll(allSections);
        } else {
            for (ExploreSection section : allSections) {
                List<ActivityItem> filteredItems = new ArrayList<>();
                for (ActivityItem item : section.getActivities()) {
                    boolean matchesSearch = query.isEmpty() || 
                        item.getTitle().toLowerCase().contains(query.toLowerCase());
                    
                    // Check if the section title matches the selected button text
                    boolean matchesTag = selectedButton == null || 
                        section.getTitle().equals(selectedButton.getText().toString());
                    
                    if (matchesSearch && matchesTag) {
                        filteredItems.add(item);
                    }
                }
                if (!filteredItems.isEmpty()) {
                    sections.add(new ExploreSection(section.getTitle(), filteredItems));
                }
            }
        }
        sectionsAdapter.notifyDataSetChanged();
    }

    private void addTagButtons(LinearLayout container) {
        // Create a list of predefined tags
        List<String> predefinedTags = new ArrayList<>();
        predefinedTags.add("Popular");
        predefinedTags.add("Budget Friendly");
        predefinedTags.add("Mid-Range");
        predefinedTags.add("Luxury Experiences");
        predefinedTags.add("Asia");
        predefinedTags.add("Europe");
        predefinedTags.add("North America");
        predefinedTags.add("South America");
        predefinedTags.add("Africa");
        predefinedTags.add("Oceania");

        for (String tag : predefinedTags) {
            // Inflate the custom layout
            View buttonView = getLayoutInflater().inflate(R.layout.item_tag_button, container, false);
            MaterialButton button = buttonView.findViewById(R.id.tagButton);
            
            // Set the text
            button.setText(tag);
            
            // Set the click listener
            button.setOnClickListener(v -> {
                if (selectedButton != null) {
                    // Reset the previously selected button
                    selectedButton.setBackgroundColor(getResources().getColor(R.color.White));
                    selectedButton.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
                    selectedButton.setTextColor(getResources().getColor(R.color.SecondaryText));
                }
                
                if (selectedButton == button) {
                    // Deselect the button
                    selectedButton = null;
                    filterSections(searchEditText.getText().toString());
                } else {
                    // Select the button
                    button.setBackgroundColor(getResources().getColor(R.color.SecondaryBlue));
                    button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
                    button.setTextColor(getResources().getColor(R.color.PrimaryBlue));
                    selectedButton = button;
                    filterSections(searchEditText.getText().toString());
                }
            });
            
            // Add the button to the layout
            container.addView(buttonView);
        }
    }

    @Override
    public void onItemClick(ActivityItem item) {
        // Handle item click - you can implement this based on your needs
        Toast.makeText(getContext(), "Clicked: " + item.getTitle(), Toast.LENGTH_SHORT).show();
    }

    public void switchToActivities() {
        if (getParentFragment() instanceof ExploreContainerFragment) {
            ((ExploreContainerFragment) getParentFragment()).switchToActivities();
        }
    }

    private void setupToggleButton(View view) {
        MaterialButton toggleButton = view.findViewById(R.id.toggleButton);
        
        // Create the dropdown popup window
        View dropdownView = getLayoutInflater().inflate(R.layout.dropdown_menu, null);
        dropdownPopup = new PopupWindow(
            dropdownView,
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT,
            true
        );
        
        // Set background to make corners rounded
        dropdownPopup.setBackgroundDrawable(new ColorDrawable(getResources().getColor(android.R.color.transparent)));
        
        // Set up click listener for the single option
        TextView optionText = dropdownView.findViewById(R.id.optionText);
        optionText.setText("Activities");
        
        optionText.setOnClickListener(v -> {
            toggleButton.setText("Activities");
            dropdownPopup.dismiss();
            isDropdownVisible = false;
            switchToActivities();
        });
        
        // Set up toggle button click listener
        toggleButton.setOnClickListener(v -> {
            if (!isDropdownVisible) {
                // Show dropdown below the toggle button
                dropdownPopup.showAsDropDown(toggleButton, 0, 0, Gravity.BOTTOM);
                isDropdownVisible = true;
            } else {
                // Hide dropdown if already visible
                dropdownPopup.dismiss();
                isDropdownVisible = false;
            }
        });
    }
} 