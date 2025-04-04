package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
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
import com.example.Wandr.Models.Filter;
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;
import com.example.Wandr.Activities.ActPageActivity;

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

public class ExplorePageFragment extends Fragment implements HorizontalItemAdapter.OnItemClickListener<ActivityItem> {
    private RecyclerView rvSections;
    private ExploreSectionsAdapter<ActivityItem> sectionsAdapter;
    private List<ExploreSection<ActivityItem>> sections;
    private List<ExploreSection<ActivityItem>> allSections;
    private EditText searchEditText;
    private MaterialButton selectedButton;
    private PopupWindow dropdownPopup;
    private boolean isDropdownVisible = false;
    private Filter currentFilter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore_page, container, false);

        // Initialize sections list
        sections = new ArrayList<>();
        allSections = new ArrayList<>();

        // Initialize RecyclerView with correct ID
        rvSections = view.findViewById(R.id.rvSections);
        rvSections.setLayoutManager(new LinearLayoutManager(getContext()));

        // Set up adapter
        sectionsAdapter = new ExploreSectionsAdapter<>(getContext(), sections, this);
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

        // Initialize filter
        if (getArguments() != null) {
            currentFilter = Filter.fromBundle(getArguments());
        } else {
            currentFilter = new Filter();
        }

        // Load and filter data
        loadDataFromJson();

        // Dynamically add tag buttons based on tags
        LinearLayout tagsContainer = view.findViewById(R.id.tagsLinearLayout);
        addTagButtons(tagsContainer);

        return view;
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
                if (selectedButton != null && selectedButton != button) {
                    // Reset the previously selected button
                    selectedButton.setBackgroundColor(getResources().getColor(R.color.White));
                    selectedButton.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
                    selectedButton.setTextColor(getResources().getColor(R.color.SecondaryText));
                }

                if (selectedButton == button) {
                    // Deselect the button
                    selectedButton.setBackgroundColor(getResources().getColor(R.color.White));
                    selectedButton.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
                    selectedButton.setTextColor(getResources().getColor(R.color.SecondaryText));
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

    private void loadDataFromJson() {
        try {
            String jsonString = loadJSONFromAsset("sample_responses/activities.json");
            if (jsonString != null) {
                JSONObject root = new JSONObject(jsonString);
                JSONArray activities = root.getJSONArray("data");
                
                // Create sections based on tags, ratings, etc.
                List<ActivityItem> popularItems = new ArrayList<>();
                Map<String, List<ActivityItem>> continentMap = new HashMap<>();
                
                for (int i = 0; i < activities.length(); i++) {
                    JSONObject activity = activities.getJSONObject(i);
                    
                    // Get tags array and convert to List<String>
                    JSONArray tagsArray = activity.getJSONArray("tags");
                    List<String> tags = new ArrayList<>();
                    for (int j = 0; j < tagsArray.length(); j++) {
                        tags.add(tagsArray.getString(j));
                    }
                    
                    // Create ActivityItem with all required parameters
                    ActivityItem item = new ActivityItem(
                        activity.getString("activity_id"),
                        activity.getString("title"),
                        activity.getString("description"),
                        activity.getDouble("rating"),
                        parsePrice(activity.getString("price")), // Convert price string to double
                        "Wandr", // Default username since user object is removed
                        activity.getString("thumbnail"),
                        activity.getString("location"),
                        tags
                    );
                    
                    // Add to sections based on criteria
                    if (item.getRating() >= 4.5) {
                        popularItems.add(item);
                    }
                    
                    // Add to continent sections based on tags
                    for (String tag : tags) {
                        switch (tag.toLowerCase()) {
                            case "europe":
                            case "asia":
                            case "north america":
                            case "south america":
                            case "africa":
                            case "oceania":
                                continentMap.computeIfAbsent(tag.toLowerCase(), k -> new ArrayList<>()).add(item);
                                break;
                        }
                    }
                }
                
                // Clear existing sections
                sections.clear();
                
                // Add Popular section if not empty
                if (!popularItems.isEmpty()) {
                    sections.add(new ExploreSection("Popular", popularItems));
                }
                
                // Add Continent sections
                for (Map.Entry<String, List<ActivityItem>> entry : continentMap.entrySet()) {
                    if (!entry.getValue().isEmpty()) {
                        String title = entry.getKey().substring(0, 1).toUpperCase() + entry.getKey().substring(1);
                        sections.add(new ExploreSection(title, entry.getValue()));
                    }
                }
                
                // Update adapter
                sectionsAdapter.notifyDataSetChanged();
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Error loading data from activities.json", Toast.LENGTH_SHORT).show();
        }
    }

    private double parsePrice(String priceString) {
        switch (priceString) {
            case "Free":
                return 0.0;
            case "$":
                return 10.0;
            case "$$":
                return 30.0;
            case "$$$":
                return 50.0;
            default:
                return 0.0;
        }
    }

    private String loadJSONFromAsset(String fileName) {
        String json = null;
        try {
            InputStream is = getContext().getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return json;
    }

    private void parseJSON(String jsonString) throws JSONException {
        JSONObject rootObject = new JSONObject(jsonString);
        JSONArray dataArray = rootObject.getJSONArray("data");

        // Create lists to store all items for different sections
        List<ActivityItem> allItems = new ArrayList<>();
        List<ActivityItem> popularItems = new ArrayList<>();
        Map<String, List<ActivityItem>> continentMap = new HashMap<>();
        List<ActivityItem> budgetItems = new ArrayList<>();
        List<ActivityItem> midRangeItems = new ArrayList<>();
        List<ActivityItem> luxuryItems = new ArrayList<>();

        // Process all activities
        for (int i = 0; i < dataArray.length(); i++) {
            JSONObject activityObject = dataArray.getJSONObject(i);

            // Extract data
            String id = activityObject.getString("activity_id");
            String title = activityObject.getString("title");
            String description = activityObject.getString("description");
            double rating = activityObject.getDouble("rating");
            double price = activityObject.getDouble("price");
            String username = activityObject.getJSONObject("user").getString("username");
            String thumbnail = activityObject.getString("thumbnail");
            String location = activityObject.getString("location");

            // Apply filters
            if (!passesFilters(rating, price)) {
                continue;
            }

            // Create activity item and add to appropriate lists
            List<String> tags = new ArrayList<>();
            JSONArray tagsArray = activityObject.getJSONArray("tags");
            for (int j = 0; j < tagsArray.length(); j++) {
                tags.add(tagsArray.getString(j));
            }

            ActivityItem activityItem = new ActivityItem(id, title, description, rating, price, username, thumbnail, location, tags);
            allItems.add(activityItem);

            // Add to sections based on criteria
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
                        continentMap.computeIfAbsent(tag, k -> new ArrayList<>()).add(activityItem);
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
        sections.clear();
        allSections.clear();

        if (!popularItems.isEmpty()) {
            sections.add(new ExploreSection<>("Popular", popularItems));
            allSections.add(new ExploreSection<>("Popular", popularItems));
        }

        for (Map.Entry<String, List<ActivityItem>> entry : continentMap.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                sections.add(new ExploreSection<>(entry.getKey(), entry.getValue()));
                allSections.add(new ExploreSection<>(entry.getKey(), entry.getValue()));
            }
        }

        if (!budgetItems.isEmpty()) {
            sections.add(new ExploreSection<>("Budget Friendly", budgetItems));
            allSections.add(new ExploreSection<>("Budget Friendly", budgetItems));
        }

        if (!midRangeItems.isEmpty()) {
            sections.add(new ExploreSection<>("Mid-Range", midRangeItems));
            allSections.add(new ExploreSection<>("Mid-Range", midRangeItems));
        }

        if (!luxuryItems.isEmpty()) {
            sections.add(new ExploreSection<>("Luxury Experiences", luxuryItems));
            allSections.add(new ExploreSection<>("Luxury Experiences", luxuryItems));
        }

        // Notify adapter
        sectionsAdapter.notifyDataSetChanged();
    }
  
    private boolean passesFilters(double rating, double price) {
        // Check price filter
        if (price < currentFilter.getMinPrice() || price > currentFilter.getMaxPrice()) {
            return false;
        }

        // Check rating filter
        if (rating < currentFilter.getMinRating()) {
            return false;
        }

        // Check hours filter (if implemented)
        String hours = currentFilter.getHours();
        if (!hours.equals("Any")) {
            // TODO: Implement hours filtering when the data is available
            // For now, we'll skip hours filtering
        }

        return true;
    }

    private void filterByTag(String tag) {
        sections.clear();
        if (tag.isEmpty()) {
            sections.addAll(allSections);
        } else {
            for (ExploreSection<ActivityItem> section : allSections) {
                List<ActivityItem> filteredItems = new ArrayList<>();
                for (ActivityItem item : section.getActivities()) {
                    // Check if the item has the selected tag
                    if (item.getTags().contains(tag)) {
                        filteredItems.add(item);
                    }
                }
                if (!filteredItems.isEmpty()) {
                    sections.add(new ExploreSection<>(section.getTitle(), filteredItems));
                }
            }
        }
        sectionsAdapter.notifyDataSetChanged();
    }

    private void filterSections(String query) {
        sections.clear();
        if (query.isEmpty() && selectedButton == null) {
            sections.addAll(allSections);
        } else {
            for (ExploreSection<ActivityItem> section : allSections) {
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
                    sections.add(new ExploreSection<>(section.getTitle(), filteredItems));
                }
            }
        }
        sectionsAdapter.notifyDataSetChanged();
    }

    @Override
    public void onItemClick(ActivityItem item) {
        Intent intent = new Intent(getContext(), ActPageActivity.class);
        intent.putExtra("activity_id", item.getId());
        startActivity(intent);
    }

    public void switchToItineraries() {
        if (getParentFragment() instanceof ExploreContainerFragment) {
            ((ExploreContainerFragment) getParentFragment()).switchToItineraries();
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
        optionText.setText("Itineraries");

        optionText.setOnClickListener(v -> {
            toggleButton.setText("Itineraries");
            dropdownPopup.dismiss();
            isDropdownVisible = false;
            switchToItineraries();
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