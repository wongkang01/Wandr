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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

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
import com.example.Wandr.Models.Filter;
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

public class ItineraryExplorePageFragment extends Fragment implements HorizontalItemAdapter.OnItemClickListener<ItineraryItem> {
    private RecyclerView rvSections;
    private ExploreSectionsAdapter<ItineraryItem> sectionsAdapter;
    private List<ExploreSection<ItineraryItem>> sections;
    private List<ExploreSection<ItineraryItem>> allSections;
    private EditText searchEditText;
    private MaterialButton selectedButton;
    private PopupWindow dropdownPopup;
    private boolean isDropdownVisible = false;
    private Filter currentFilter;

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

        // Setup toggle button with dropdown
        setupToggleButton(view);

        // Set up filter button
        MaterialButton filterButton = view.findViewById(R.id.filterButton);
        filterButton.setOnClickListener(v -> {
            // Use the same filter fragment for now, or create a dedicated ItineraryFilterFragment
            if (getParentFragment() != null) {
                ExploreFilterFragment filterFragment = new ExploreFilterFragment();
                // Pass current filter settings if needed
                if (currentFilter != null) {
                    Bundle args = currentFilter.toBundle();
                    filterFragment.setArguments(args);
                }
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
            // Apply filters
            if (!passesFilters(item)) {
                continue;
            }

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
        allSections.clear();

        // Add all items section
        if (!allItemsList.isEmpty()) {
            sections.add(new ExploreSection<>("All Itineraries", allItemsList));
            allSections.add(new ExploreSection<>("All Itineraries", allItemsList));
            Log.d("ItineraryExplorePage", "Added All Itineraries section with " + allItemsList.size() + " items");
        }

        // Add price range sections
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

        // Add continent sections
        for (Map.Entry<String, List<ItineraryItem>> entry : continentMap.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                String sectionTitle = entry.getKey() + " Adventures";
                sections.add(new ExploreSection<>(sectionTitle, entry.getValue()));
                allSections.add(new ExploreSection<>(sectionTitle, entry.getValue()));
            }
        }

        Log.d("ItineraryExplorePage", "Updated sections. Total sections: " + sections.size());
        sectionsAdapter.notifyDataSetChanged();
    }

    private boolean passesFilters(ItineraryItem item) {
        if (currentFilter == null) {
            return true;
        }

        // Check rating filter
        if (item.getRating() < currentFilter.getMinRating()) {
            return false;
        }

        // For itineraries, we can check price range differently since it's stored as a string
        String priceRange = item.getPriceRange().toLowerCase();
        int priceLevel = 1; // Default to lowest price level

        if (priceRange.contains("$$$") || priceRange.contains("luxury") || priceRange.contains("expensive")) {
            priceLevel = 3;
        } else if (priceRange.contains("$$") || priceRange.contains("mid")) {
            priceLevel = 2;
        }

        // Convert currentFilter min/max prices to price levels for comparison
        int minPriceLevel = 1;
        int maxPriceLevel = 3;

        if (currentFilter.getMinPrice() > 50) {
            minPriceLevel = 3;
        } else if (currentFilter.getMinPrice() > 20) {
            minPriceLevel = 2;
        }

        if (currentFilter.getMaxPrice() < 20) {
            maxPriceLevel = 1;
        } else if (currentFilter.getMaxPrice() < 50) {
            maxPriceLevel = 2;
        }

        if (priceLevel < minPriceLevel || priceLevel > maxPriceLevel) {
            return false;
        }

        return true;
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
                            item.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                            item.getDescription().toLowerCase().contains(query.toLowerCase()) ||
                            item.getLocation().toLowerCase().contains(query.toLowerCase());

                    if (matchesSearch) {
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
        TextView toggleText = (TextView) toggleButton.getChildAt(0);
        ImageView toggleArrow = (ImageView) toggleButton.getChildAt(1);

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
            toggleText.setText("Activities");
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