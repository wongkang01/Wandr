package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Toast;
import android.widget.PopupWindow;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Activities.ItineraryPageActivity;
import com.example.Wandr.Adapters.ExploreSectionsAdapter;
import com.example.Wandr.Adapters.HorizontalItemAdapter;
import com.example.Wandr.Models.ExploreSection;
import com.example.Wandr.Models.ItineraryItem;
import com.example.Wandr.R;
import com.example.Wandr.utils.JsonFileManager;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.animation.ObjectAnimator;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import android.view.ContextThemeWrapper;

public class ItineraryExplorePageFragment extends Fragment implements HorizontalItemAdapter.OnItemClickListener<ItineraryItem> {
    private RecyclerView rvSections;
    private ExploreSectionsAdapter<ItineraryItem> sectionsAdapter;
    private List<ExploreSection<ItineraryItem>> sections;
    private List<ExploreSection<ItineraryItem>> allSections;
    private EditText searchEditText;
    private MaterialButton selectedButton;
    private PopupWindow dropdownPopup;
    private boolean isDropdownVisible = false;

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

        // Initialize toggle button with custom dropdown
        setupToggleButton(view);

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

        // Load data
        loadDataFromJson();

        // Dynamically add tag buttons based on tags
        LinearLayout tagsContainer = view.findViewById(R.id.tagsLinearLayout);
        addTagButtons(tagsContainer);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d("ItineraryExplorePage", "Fragment resumed, reloading data");
        loadDataFromJson();
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d("ItineraryExplorePage", "Fragment resumed, reloading data");
        loadDataFromJson();
    }

    private void addTagButtons(LinearLayout container) {
        // Create a list of predefined tags for itineraries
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
        List<ItineraryItem> allItems = new ArrayList<>();
        
        // Load from assets
        List<ItineraryItem> allItems = new ArrayList<>();
        
        // Load from assets
        String jsonString = loadJSONFromAsset("sample_responses/itineraries.json");
        if (jsonString != null) {
            try {
                parseJSON(jsonString, allItems);
                Log.d("ItineraryExplorePage", "Loaded " + allItems.size() + " items from assets");
                parseJSON(jsonString, allItems);
                Log.d("ItineraryExplorePage", "Loaded " + allItems.size() + " items from assets");
            } catch (JSONException e) {
                Log.e("ItineraryExplorePage", "Error parsing JSON data: " + e.getMessage());
                Log.e("ItineraryExplorePage", "Error parsing JSON data: " + e.getMessage());
                e.printStackTrace();
                Toast.makeText(getContext(), "Error parsing JSON data", Toast.LENGTH_SHORT).show();
            }
        }

        // Load from saved file
        List<JSONObject> savedItineraries = JsonFileManager.getItineraries(getContext());
        Log.d("ItineraryExplorePage", "Loaded " + savedItineraries.size() + " saved itineraries");
        
        for (JSONObject itineraryJson : savedItineraries) {
            try {
                ItineraryItem itineraryItem = createItineraryItemFromJson(itineraryJson);
                allItems.add(itineraryItem);
                Log.d("ItineraryExplorePage", "Added saved itinerary: " + itineraryItem.getTitle());
            } catch (JSONException e) {
                Log.e("ItineraryExplorePage", "Error creating itinerary from JSON: " + e.getMessage());
                e.printStackTrace();
            }
        }

        Log.d("ItineraryExplorePage", "Total items after loading: " + allItems.size());
        // Process all items
        processItineraryItems(allItems);
        }

        // Load from saved file
        List<JSONObject> savedItineraries = JsonFileManager.getItineraries(getContext());
        Log.d("ItineraryExplorePage", "Loaded " + savedItineraries.size() + " saved itineraries");
        
        for (JSONObject itineraryJson : savedItineraries) {
            try {
                ItineraryItem itineraryItem = createItineraryItemFromJson(itineraryJson);
                allItems.add(itineraryItem);
                Log.d("ItineraryExplorePage", "Added saved itinerary: " + itineraryItem.getTitle());
            } catch (JSONException e) {
                Log.e("ItineraryExplorePage", "Error creating itinerary from JSON: " + e.getMessage());
                e.printStackTrace();
            }
        }

        Log.d("ItineraryExplorePage", "Total items after loading: " + allItems.size());
        // Process all items
        processItineraryItems(allItems);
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

    private void parseJSON(String jsonString, List<ItineraryItem> allItems) throws JSONException {
    private void parseJSON(String jsonString, List<ItineraryItem> allItems) throws JSONException {
        JSONObject rootObject = new JSONObject(jsonString);
        JSONArray dataArray = rootObject.getJSONArray("data");

        // Process all itineraries
        for (int i = 0; i < dataArray.length(); i++) {
            JSONObject itineraryObject = dataArray.getJSONObject(i);
            ItineraryItem itineraryItem = createItineraryItemFromJson(itineraryObject);
            allItems.add(itineraryItem);
        }
    }
            ItineraryItem itineraryItem = createItineraryItemFromJson(itineraryObject);
            allItems.add(itineraryItem);
        }
    }

    private ItineraryItem createItineraryItemFromJson(JSONObject itineraryObject) throws JSONException {
        try {
    private ItineraryItem createItineraryItemFromJson(JSONObject itineraryObject) throws JSONException {
        try {
            String id = itineraryObject.getString("itinerary_id");
            String title = itineraryObject.getString("title");
            String description = itineraryObject.getString("description");
            double rating = itineraryObject.getDouble("rating");
            String username = itineraryObject.getJSONObject("user").getString("username");
            String thumbnail = itineraryObject.optString("thumbnail", null);
            String location = itineraryObject.optString("location", "Location not specified");
            String priceRange = itineraryObject.optString("price_range", "$"); // Use price_range instead of price_rage

            // Get tags
            List<String> tags = new ArrayList<>();
            JSONArray tagsArray = itineraryObject.getJSONArray("tags");
            for (int j = 0; j < tagsArray.length(); j++) {
                tags.add(tagsArray.getString(j));
            }

            Log.d("ItineraryExplorePage", "Creating itinerary item: " + title);
            return new ItineraryItem(id, title, description, rating, username, thumbnail, location, tags, priceRange);
        } catch (JSONException e) {
            Log.e("ItineraryExplorePage", "Error creating itinerary from JSON: " + e.getMessage());
            throw e;
        }
    }

    private void processItineraryItems(List<ItineraryItem> allItems) {
        // Create lists to store items for different sections
        List<ItineraryItem> popularItems = new ArrayList<>();
        List<ItineraryItem> allItemsList = new ArrayList<>(allItems); // New section for all items
        Map<String, List<ItineraryItem>> continentMap = new HashMap<>();
        List<ItineraryItem> budgetItems = new ArrayList<>();
        List<ItineraryItem> midRangeItems = new ArrayList<>();
        List<ItineraryItem> luxuryItems = new ArrayList<>();

        Log.d("ItineraryExplorePage", "Processing " + allItems.size() + " items");
            Log.d("ItineraryExplorePage", "Creating itinerary item: " + title);
            return new ItineraryItem(id, title, description, rating, username, thumbnail, location, tags, priceRange);
        } catch (JSONException e) {
            Log.e("ItineraryExplorePage", "Error creating itinerary from JSON: " + e.getMessage());
            throw e;
        }
    }

    private void processItineraryItems(List<ItineraryItem> allItems) {
        // Create lists to store items for different sections
        List<ItineraryItem> popularItems = new ArrayList<>();
        List<ItineraryItem> allItemsList = new ArrayList<>(allItems); // New section for all items
        Map<String, List<ItineraryItem>> continentMap = new HashMap<>();
        List<ItineraryItem> budgetItems = new ArrayList<>();
        List<ItineraryItem> midRangeItems = new ArrayList<>();
        List<ItineraryItem> luxuryItems = new ArrayList<>();

        Log.d("ItineraryExplorePage", "Processing " + allItems.size() + " items");

        // Add to sections based on criteria
        for (ItineraryItem item : allItems) {
            Log.d("ItineraryExplorePage", "Processing item: " + item.getTitle() + 
                  " Rating: " + item.getRating() + 
                  " Price Range: " + item.getPriceRange() + 
                  " Tags: " + item.getTags());

            // Add to popular if rating is high
            if (item.getRating() >= 4.5) {
                popularItems.add(item);
        // Add to sections based on criteria
        for (ItineraryItem item : allItems) {
            Log.d("ItineraryExplorePage", "Processing item: " + item.getTitle() + 
                  " Rating: " + item.getRating() + 
                  " Price Range: " + item.getPriceRange() + 
                  " Tags: " + item.getTags());

            // Add to popular if rating is high
            if (item.getRating() >= 4.5) {
                popularItems.add(item);
            }

            // Add to continent sections based on tags
            for (String tag : item.getTags()) {
            for (String tag : item.getTags()) {
                String lowercaseTag = tag.toLowerCase();
                if (lowercaseTag.contains("asia") || lowercaseTag.equals("japan") ||
                        lowercaseTag.equals("china") || lowercaseTag.equals("india")) {
                    continentMap.computeIfAbsent("Asia", k -> new ArrayList<>()).add(item);
                    continentMap.computeIfAbsent("Asia", k -> new ArrayList<>()).add(item);
                } else if (lowercaseTag.contains("europe") || lowercaseTag.equals("france") ||
                        lowercaseTag.equals("italy") || lowercaseTag.equals("spain")) {
                    continentMap.computeIfAbsent("Europe", k -> new ArrayList<>()).add(item);
                    continentMap.computeIfAbsent("Europe", k -> new ArrayList<>()).add(item);
                } else if (lowercaseTag.contains("north america") || lowercaseTag.equals("usa") ||
                        lowercaseTag.equals("canada") || lowercaseTag.equals("mexico")) {
                    continentMap.computeIfAbsent("North America", k -> new ArrayList<>()).add(item);
                    continentMap.computeIfAbsent("North America", k -> new ArrayList<>()).add(item);
                } else if (lowercaseTag.contains("south america") || lowercaseTag.equals("brazil") ||
                        lowercaseTag.equals("argentina") || lowercaseTag.equals("peru")) {
                    continentMap.computeIfAbsent("South America", k -> new ArrayList<>()).add(item);
                }
            }

            // Add to price range sections
            String priceRange = item.getPriceRange().toLowerCase();
            if (priceRange.contains("budget") || priceRange.contains("$") || priceRange.contains("cheap")) {
                budgetItems.add(item);
            } else if (priceRange.contains("mid") || priceRange.contains("$$")) {
                midRangeItems.add(item);
            } else if (priceRange.contains("luxury") || priceRange.contains("$$$")) {
                luxuryItems.add(item);
                        lowercaseTag.equals("argentina") || lowercaseTag.equals("peru")) {
                    continentMap.computeIfAbsent("South America", k -> new ArrayList<>()).add(item);
                }
            }

            // Add to price range sections
            String priceRange = item.getPriceRange().toLowerCase();
            if (priceRange.contains("budget") || priceRange.contains("$") || priceRange.contains("cheap")) {
                budgetItems.add(item);
            } else if (priceRange.contains("mid") || priceRange.contains("$$")) {
                midRangeItems.add(item);
            } else if (priceRange.contains("luxury") || priceRange.contains("$$$")) {
                luxuryItems.add(item);
            }
        }

        // Create sections
        sections = new ArrayList<>();
        
        // Add "All Itineraries" section first
        if (!allItemsList.isEmpty()) {
            sections.add(new ExploreSection<>("All Itineraries", allItemsList));
            Log.d("ItineraryExplorePage", "Added All Itineraries section with " + allItemsList.size() + " items");
        }

        // Add other sections if they have items
        sections = new ArrayList<>();
        
        // Add "All Itineraries" section first
        if (!allItemsList.isEmpty()) {
            sections.add(new ExploreSection<>("All Itineraries", allItemsList));
            Log.d("ItineraryExplorePage", "Added All Itineraries section with " + allItemsList.size() + " items");
        }

        // Add other sections if they have items
        if (!popularItems.isEmpty()) {
            sections.add(new ExploreSection<>("Popular", popularItems));
        }
        if (!budgetItems.isEmpty()) {
            sections.add(new ExploreSection<>("Budget Friendly", budgetItems));
        }
        if (!midRangeItems.isEmpty()) {
            sections.add(new ExploreSection<>("Mid-Range", midRangeItems));
        }
        if (!luxuryItems.isEmpty()) {
            sections.add(new ExploreSection<>("Luxury Experiences", luxuryItems));
        }
        for (Map.Entry<String, List<ItineraryItem>> entry : continentMap.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                String sectionTitle = capitalizeWords(entry.getKey());
                sections.add(new ExploreSection<>(sectionTitle, entry.getValue()));
            }
        }

        // Update adapter
        sectionsAdapter.updateSections(sections);
        Log.d("ItineraryExplorePage", "Updated sections. Total sections: " + sections.size());
    }

    private String capitalizeWords(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        String[] words = input.split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0)))
                      .append(word.substring(1).toLowerCase())
                      .append(" ");
            }
        }
        return result.toString().trim();
    }

    private void filterSections(String query) {
        sections.clear();
        if (query.isEmpty() && selectedButton == null) {
            sections.addAll(allSections);
        } else {
            for (ExploreSection<ItineraryItem> section : allSections) {
                List<ItineraryItem> filteredItems = new ArrayList<>();
                for (ItineraryItem item : section.getItems()) {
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

    private void setupToggleButton(View view) {
        MaterialButton toggleButton = view.findViewById(R.id.toggleButton);
        toggleButton.setText("Itineraries");

        // Create the dropdown popup window
        View dropdownView = getLayoutInflater().inflate(R.layout.dropdown_menu, null);
        dropdownPopup = new PopupWindow(
                dropdownView,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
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
            if (getParentFragment() instanceof ExploreContainerFragment) {
                ((ExploreContainerFragment) getParentFragment()).switchToActivities();
            }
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

    @Override
    public void onItemClick(ItineraryItem item) {
        // Navigate to the ItineraryPageActivity with the selected item's ID
        Intent intent = new Intent(getContext(), ItineraryPageActivity.class);
        intent.putExtra("itinerary_id", item.getId());
        startActivity(intent);

        // Show a toast for debugging
        Toast.makeText(getContext(), "Clicked: " + item.getTitle(), Toast.LENGTH_SHORT).show();
    }
}