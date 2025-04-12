package com.example.Wandr.Fragments;

import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.LayoutParams;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.PopupWindow;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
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
        View view = inflater.inflate(R.layout.fragment_itinerary_explore_page, container, false);
        setupSystemBars(view);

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

        // Set up filter button
        MaterialButton filterButton = view.findViewById(R.id.filterButton);
        filterButton.setOnClickListener(v -> {
            if (getParentFragment() != null) {
                ExploreFilterFragment filterFragment = new ExploreFilterFragment();
                FragmentTransaction transaction = getParentFragment().getChildFragmentManager().beginTransaction();
                transaction.replace(R.id.explore_container, filterFragment);
                transaction.addToBackStack(null);
                transaction.commit();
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

    private void addTagButtons(LinearLayout container) {
        // Create a list of predefined tags for itineraries
        List<String> predefinedTags = new ArrayList<>();
        predefinedTags.add("Popular");
        predefinedTags.add("Food & Drinks");
        predefinedTags.add("Attractions");
        predefinedTags.add("Museums");
        predefinedTags.add("Shopping");
        predefinedTags.add("Groceries");
        predefinedTags.add("Hotels");
        predefinedTags.add("America");
        predefinedTags.add("Asia");
        predefinedTags.add("Australia");
        predefinedTags.add("Europe");
        predefinedTags.add("Antarctica");
        predefinedTags.add("Africa");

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
        String jsonString = loadJSONFromAsset("sample_responses/itineraries.json");
        if (jsonString != null) {
            try {
                parseJSON(jsonString, allItems);
                Log.d("ItineraryExplorePage", "Loaded " + allItems.size() + " items from assets");
            } catch (JSONException e) {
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
        JSONObject rootObject = new JSONObject(jsonString);
        JSONArray dataArray = rootObject.getJSONArray("data");

        for (int i = 0; i < dataArray.length(); i++) {
            JSONObject itineraryObject = dataArray.getJSONObject(i);
            ItineraryItem itineraryItem = createItineraryItemFromJson(itineraryObject);
            allItems.add(itineraryItem);
        }
    }

    private ItineraryItem createItineraryItemFromJson(JSONObject itineraryObject) throws JSONException {
        String id = itineraryObject.getString("itinerary_id");
        String title = itineraryObject.getString("title");
        String description = itineraryObject.getString("description");
        double rating = itineraryObject.getDouble("rating");
        String username = itineraryObject.getJSONObject("user").getString("username");
        String thumbnail = itineraryObject.optString("thumbnail", null);
        String location = itineraryObject.optString("location", "Location not specified");
        String priceRange = itineraryObject.optString("price_range", "$");

        List<String> tags = new ArrayList<>();
        JSONArray tagsArray = itineraryObject.getJSONArray("tags");
        for (int j = 0; j < tagsArray.length(); j++) {
            tags.add(tagsArray.getString(j));
        }

        return new ItineraryItem(id, title, description, rating, username, thumbnail, location, tags, priceRange);
    }

    private void processItineraryItems(List<ItineraryItem> allItems) {
        List<ItineraryItem> allItemsList = new ArrayList<>(allItems);
        Map<String, List<ItineraryItem>> continentMap = new HashMap<>();
        List<ItineraryItem> budgetItems = new ArrayList<>();
        List<ItineraryItem> midRangeItems = new ArrayList<>();
        List<ItineraryItem> luxuryItems = new ArrayList<>();

        Log.d("ItineraryExplorePage", "Processing " + allItems.size() + " items");

        for (ItineraryItem item : allItems) {
            // Process by rating
            if (item.getRating() >= 4.5) {
                allItemsList.add(item);
            }

            // Process by price range
            String priceRange = item.getPriceRange().toLowerCase();
            if (priceRange.contains("budget") || priceRange.contains("$") || priceRange.contains("cheap")) {
                budgetItems.add(item);
            } else if (priceRange.contains("mid") || priceRange.contains("$$")) {
                midRangeItems.add(item);
            } else if (priceRange.contains("luxury") || priceRange.contains("$$$")) {
                luxuryItems.add(item);
            }

            // Process by continent
            for (String tag : item.getTags()) {
                String lowercaseTag = tag.toLowerCase();
                if (lowercaseTag.contains("asia") || lowercaseTag.equals("japan") ||
                    lowercaseTag.equals("china") || lowercaseTag.equals("thailand")) {
                    continentMap.computeIfAbsent("Asia", k -> new ArrayList<>()).add(item);
                } else if (lowercaseTag.contains("europe") || lowercaseTag.equals("france") ||
                           lowercaseTag.equals("italy") || lowercaseTag.equals("spain")) {
                    continentMap.computeIfAbsent("Europe", k -> new ArrayList<>()).add(item);
                } else if (lowercaseTag.contains("north america") || lowercaseTag.equals("usa") ||
                           lowercaseTag.equals("canada") || lowercaseTag.equals("mexico")) {
                    continentMap.computeIfAbsent("North America", k -> new ArrayList<>()).add(item);
                } else if (lowercaseTag.contains("south america") || lowercaseTag.equals("brazil") ||
                           lowercaseTag.equals("argentina") || lowercaseTag.equals("peru")) {
                    continentMap.computeIfAbsent("South America", k -> new ArrayList<>()).add(item);
                }
            }
        }

        // Clear existing sections
        sections.clear();

        // Add all items section
        if (!allItemsList.isEmpty()) {
            sections.add(new ExploreSection<>("All Itineraries", allItemsList));
            Log.d("ItineraryExplorePage", "Added All Itineraries section with " + allItemsList.size() + " items");
        }

        // Add price range sections
        if (!budgetItems.isEmpty()) {
            sections.add(new ExploreSection<>("Budget Friendly", budgetItems));
        }
        if (!midRangeItems.isEmpty()) {
            sections.add(new ExploreSection<>("Mid-Range", midRangeItems));
        }
        if (!luxuryItems.isEmpty()) {
            sections.add(new ExploreSection<>("Luxury Experiences", luxuryItems));
        }

        // Add continent sections
        for (Map.Entry<String, List<ItineraryItem>> entry : continentMap.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                String sectionTitle = entry.getKey() + " Adventures";
                sections.add(new ExploreSection<>(sectionTitle, entry.getValue()));
            }
        }

        Log.d("ItineraryExplorePage", "Updated sections. Total sections: " + sections.size());
    }

    private void filterSections(String query) {
        if (query.isEmpty() && selectedButton == null) {
            sections.clear();
            sections.addAll(allSections);
        } else {
            sections.clear();
            for (ExploreSection<ItineraryItem> section : allSections) {
                List<ItineraryItem> filteredItems = new ArrayList<>();
                for (ItineraryItem item : section.getItems()) {
                    if (item.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                        item.getDescription().toLowerCase().contains(query.toLowerCase()) ||
                        item.getLocation().toLowerCase().contains(query.toLowerCase())) {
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
        LinearLayout toggleButton = view.findViewById(R.id.toggleButton);
        
        // Create a simple LinearLayout for the dropdown
        LinearLayout dropdownLayout = new LinearLayout(getContext());
        dropdownLayout.setOrientation(LinearLayout.VERTICAL);
        dropdownLayout.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);
        
        // Create the dropdown popup window
        dropdownPopup = new PopupWindow(dropdownLayout, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        dropdownPopup.setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dropdownPopup.setElevation(8);

        // Set up dropdown menu items
        String[] items = {"Activities", "Itineraries"};
        for (String item : items) {
            TextView textView = new TextView(getContext());
            textView.setText(item);
            textView.setTextSize(16);
            textView.setTextColor(getResources().getColor(R.color.PrimaryText, null));
            textView.setPadding(16, 12, 16, 12);
            textView.setOnClickListener(v -> {
                if (item.equals("Activities")) {
                    switchToActivities();
                }
                dropdownPopup.dismiss();
                isDropdownVisible = false;
            });
            dropdownLayout.addView(textView);
        }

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

    public void switchToActivities() {
        if (getParentFragment() instanceof ExploreContainerFragment) {
            ((ExploreContainerFragment) getParentFragment()).switchToActivities();
        }
    }

    @Override
    public void onItemClick(ItineraryItem item) {
        Intent intent = new Intent(getContext(), ItineraryPageActivity.class);
        intent.putExtra("itinerary_id", item.getId());
        startActivity(intent);
    }

    protected void setupSystemBars(View view) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });
    }
}