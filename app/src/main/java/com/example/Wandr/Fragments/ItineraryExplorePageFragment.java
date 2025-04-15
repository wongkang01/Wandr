package com.example.Wandr.Fragments;

import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.LayoutParams;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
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
import com.example.Wandr.Utils.JsonFileManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;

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

public class ItineraryExplorePageFragment extends Fragment implements HorizontalItemAdapter.OnItemClickListener<ItineraryItem>, FilterBottomSheetFragment.FilterCallback {
    private RecyclerView rvSections;
    private ExploreSectionsAdapter<ItineraryItem> sectionsAdapter;
    private final List<ExploreSection<ItineraryItem>> sections = new ArrayList<>();
    private final List<ExploreSection<ItineraryItem>> allSections = new ArrayList<>();
    private EditText searchEditText;
    private TextInputLayout searchBarLayout;
    private MaterialButton selectedButton;
    private PopupWindow dropdownPopup;
    private boolean isDropdownVisible = false;
    private boolean isSearchBarVisible = false;
    private float initialY = 0;
    private static final float PULL_DOWN_THRESHOLD = 50; // Reduced from 100 to make it more sensitive
    private static final float PULL_UP_THRESHOLD = -25; // Reduced from -50 to make it more sensitive
    private Filter currentFilter;
    private String[] predefinedTags = {
            "Popular",
            "America",
            "Asia",
            "Australia",
            "Europe",
            "Antarctica",
            "Africa"
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_itinerary_explore_page, container, false);
        setupSystemBars(view);

        // Initialize RecyclerView
        rvSections = view.findViewById(R.id.rvSections);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        rvSections.setLayoutManager(layoutManager);
        rvSections.setItemViewCacheSize(20);
        rvSections.setDrawingCacheEnabled(true);
        rvSections.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_HIGH);

        // Set up adapter
        sectionsAdapter = new ExploreSectionsAdapter<>(getContext(), sections, this);
        rvSections.setAdapter(sectionsAdapter);

        // Initialize search
        setupSearch(view);

        // Setup toggle button with dropdown
        setupToggleButton(view);

        // Set up filter button
        setupFilterButton(view);

        // Setup pull-down gesture detection
        setupPullDownGesture(view);

        // Initialize filter
        if (getArguments() != null) {
            currentFilter = Filter.fromBundle(getArguments());
        } else {
            currentFilter = new Filter();
        }

        // Load data
        loadDataFromJson();

        // Setup tag buttons
        addTagButtons(view.findViewById(R.id.tagsLinearLayout));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDataFromJson();
    }

    private void setupPullDownGesture(View view) {
        rvSections.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    initialY = event.getY();
                    return false;
                case MotionEvent.ACTION_MOVE:
                    float currentY = event.getY();
                    float deltaY = currentY - initialY;

                    if (rvSections.computeVerticalScrollOffset() == 0) {
                        if (deltaY > PULL_DOWN_THRESHOLD) {
                            return true;
                        }
                    }
                    return false;
                case MotionEvent.ACTION_UP:
                    initialY = 0;
                    return false;
            }
            return false;
        });
    }

    private void setupSearch(View view) {
        searchBarLayout = view.findViewById(R.id.searchBarLayout);
        searchEditText = view.findViewById(R.id.searchEditText);

        // Set up search bar styling and behavior
        setupSearchBar();

        // Set up text change listener
        setupSearchTextWatcher();

        // Add click listener to root layout to handle unselecting search bar
        view.findViewById(R.id.rvSections).setOnClickListener(v -> {
            if (searchEditText.hasFocus()) {
                searchEditText.clearFocus();
            }
        });

        // Add click listener to tags container
        view.findViewById(R.id.tagsLinearLayout).setOnClickListener(v -> {
            if (searchEditText.hasFocus()) {
                searchEditText.clearFocus();
            }
        });

        // Add click listener to top bar
        view.findViewById(R.id.topBar).setOnClickListener(v -> {
            if (searchEditText.hasFocus()) {
                searchEditText.clearFocus();
            }
        });
    }

    private void setupSearchBar() {
        // Set up EditText properties
        searchEditText.setBackground(null);
        searchEditText.setTextSize(16f);
        searchEditText.setHintTextColor(getResources().getColor(R.color.SecondaryText));
        searchEditText.setTextColor(getResources().getColor(R.color.PrimaryText));

        // Set up focus change listener
        searchEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                searchBarLayout.setBoxStrokeColor(getResources().getColor(R.color.PrimaryBlue));
                searchBarLayout.setStartIconTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
            } else {
                searchBarLayout.setBoxStrokeColor(getResources().getColor(R.color.textbox_color));
                searchBarLayout.setStartIconTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.SecondaryText)));
            }
        });
    }

    private void setupSearchTextWatcher() {
        final android.os.Handler handler = new android.os.Handler();
        final Runnable[] runnableHolder = new Runnable[1];

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (runnableHolder[0] != null) {
                    handler.removeCallbacks(runnableHolder[0]);
                }

                runnableHolder[0] = () -> {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> filterSections(s.toString()));
                    }
                };
                handler.postDelayed(runnableHolder[0], 300);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupFilterButton(View view) {
        MaterialButton filterButton = view.findViewById(R.id.filterButton);
        filterButton.setOnClickListener(v -> {
            FilterBottomSheetFragment bottomSheet = FilterBottomSheetFragment.newInstance(
                    new FilterBottomSheetFragment.FilterCallback() {
                        @Override
                        public void onFilterApplied(Filter filter) {
                            currentFilter = filter;
                            if (selectedButton != null) {
                                // If a tag is selected, filter by that tag first
                                filterSectionsByTag(selectedButton.getText().toString());
                            } else {
                                // If no tag is selected, show all sections with filter applied
                                loadDataFromJson();
                            }
                            // Scroll to top of RecyclerView
                            if (rvSections != null) {
                                rvSections.smoothScrollToPosition(0);
                            }
                        }
                    },
                    currentFilter
            );
            bottomSheet.show(getChildFragmentManager(), "FilterBottomSheet");
        });
    }

    private void addTagButtons(LinearLayout container) {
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
                    resetButtonStyle(selectedButton);
                }

                if (selectedButton == button) {
                    // Deselect the button
                    resetButtonStyle(button);
                    selectedButton = null;
                    sectionsAdapter.setFilterSelected(false);
                    // When no tag is selected, reload data like in onCreateView
                    loadDataFromJson();
                } else {
                    // Select the button
                    setSelectedButtonStyle(button);
                    selectedButton = button;
                    sectionsAdapter.setFilterSelected(true);
                    filterSectionsByTag(tag);
                }
            });

            // Add the button to the layout
            container.addView(buttonView);
        }
    }

    private void resetButtonStyle(MaterialButton button) {
        button.setBackgroundColor(getResources().getColor(R.color.White));
        button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
        button.setTextColor(getResources().getColor(R.color.SecondaryText));
    }

    private void setSelectedButtonStyle(MaterialButton button) {
        button.setBackgroundColor(getResources().getColor(R.color.SecondaryBlue));
        button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
        button.setTextColor(getResources().getColor(R.color.PrimaryBlue));
    }

    private void filterSections(String query) {
        sections.clear();
        Set<String> addedItemIds = new HashSet<>();

        if (query.isEmpty() && selectedButton == null) {
            // If no search query and no selected button, show all sections with their original titles
            for (ExploreSection<ItineraryItem> section : allSections) {
                List<ItineraryItem> filteredItems = new ArrayList<>();
                for (ItineraryItem item : section.getItems()) {
                    if (addedItemIds.add(item.getId())) {
                        filteredItems.add(item);
                    }
                }
                if (!filteredItems.isEmpty()) {
                    sections.add(new ExploreSection<>(section.getTitle(), filteredItems));
                }
            }
        } else if (query.isEmpty() && selectedButton != null) {
            // If no search query but has selected button, maintain the current filter
            filterSectionsByTag(selectedButton.getText().toString());
        } else {
            // If there's a search query, filter based on both search and selected button
            for (ExploreSection<ItineraryItem> section : allSections) {
                List<ItineraryItem> filteredItems = new ArrayList<>();
                for (ItineraryItem item : section.getItems()) {
                    boolean matchesSearch = item.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                            item.getDescription().toLowerCase().contains(query.toLowerCase()) ||
                            item.getLocation().toLowerCase().contains(query.toLowerCase());
                    boolean matchesTag = selectedButton == null ||
                            item.getTags().contains(selectedButton.getText().toString());

                    if (matchesSearch && matchesTag && addedItemIds.add(item.getId())) {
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

    private void filterSectionsByTag(String tag) {
        sections.clear();
        Set<String> addedItemIds = new HashSet<>();
        String lowercaseTag = tag.toLowerCase();

        // For "Popular" tag, handle differently
        if (tag.equals("Popular")) {
            List<ItineraryItem> popularItems = new ArrayList<>();
            for (ExploreSection<ItineraryItem> section : allSections) {
                for (ItineraryItem item : section.getItems()) {
                    if (item.getRating() >= 4.5 && addedItemIds.add(item.getId())) {
                        popularItems.add(item);
                    }
                }
            }
            if (!popularItems.isEmpty()) {
                sections.add(new ExploreSection<>("", popularItems));
            }
        } else {
            // For other tags, combine all items into one section without a title
            List<ItineraryItem> allItems = new ArrayList<>();
            for (ExploreSection<ItineraryItem> section : allSections) {
                for (ItineraryItem item : section.getItems()) {
                    boolean hasMatchingTag = false;
                    for (String itemTag : item.getTags()) {
                        if (itemTag.toLowerCase().equals(lowercaseTag)) {
                            hasMatchingTag = true;
                            break;
                        }
                    }

                    if (hasMatchingTag && addedItemIds.add(item.getId())) {
                        allItems.add(item);
                    }
                }
            }
            if (!allItems.isEmpty()) {
                sections.add(new ExploreSection<>("", allItems));
            }
        }

        // Notify adapter of changes
        if (sectionsAdapter != null) {
            sectionsAdapter.notifyDataSetChanged();
        }
    }

    private void loadDataFromJson() {
        List<ItineraryItem> allItems = new ArrayList<>();

        // Load from assets
        String jsonString = loadJSONFromAsset("sample_responses/itineraries.json");
        if (jsonString != null) {
            try {
                parseJSON(jsonString, allItems);
            } catch (JSONException e) {
                Log.e("ItineraryExplorePage", "Error parsing JSON data: " + e.getMessage());
                e.printStackTrace();
                Toast.makeText(getContext(), "Error parsing JSON data", Toast.LENGTH_SHORT).show();
            }
        }

        // Load from saved file
        List<JSONObject> savedItineraries = JsonFileManager.getItineraries(getContext());

        for (JSONObject itineraryJson : savedItineraries) {
            try {
                ItineraryItem itineraryItem = createItineraryItemFromJson(itineraryJson);
                allItems.add(itineraryItem);
            } catch (JSONException e) {
                Log.e("ItineraryExplorePage", "Error creating itinerary from JSON", e);
            }
        }

        processItineraryItems(allItems);
    }

    private String loadJSONFromAsset(String fileName) {
        try (InputStream is = getContext().getAssets().open(fileName)) {
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            return new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    private void parseJSON(String jsonString, List<ItineraryItem> allItems) throws JSONException {
        JSONObject rootObject = new JSONObject(jsonString);
        JSONArray dataArray = rootObject.getJSONArray("data");

        for (int i = 0; i < dataArray.length(); i++) {
            ItineraryItem itineraryItem = createItineraryItemFromJson(dataArray.getJSONObject(i));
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
        // Use sets to prevent duplicates
        Set<String> processedIds = new HashSet<>();
        List<ItineraryItem> popularItems = new ArrayList<>();
        Map<String, List<ItineraryItem>> tagMap = new HashMap<>();

        // Process items in a single pass
        for (ItineraryItem item : allItems) {
            // Skip if we've already processed this item by ID
            if (!processedIds.add(item.getId())) {
                continue;
            }

            // Add to popular if rating is high enough
            if (item.getRating() >= 4.5) {
                popularItems.add(item);
            }

            // Add to tag sections - use exact predefined tag names
            for (String tag : item.getTags()) {
                // Find matching predefined tag
                String matchingTag = findMatchingPredefinedTag(tag);
                if (!matchingTag.isEmpty()) {
                    tagMap.computeIfAbsent(matchingTag, k -> new ArrayList<>()).add(item);
                }
            }
        }

        // Clear existing sections
        sections.clear();
        allSections.clear();

        // Add Popular section if there are popular items
        if (!popularItems.isEmpty()) {
            addSection("Popular", popularItems);
        }

        // Add sections for predefined tags
        for (String tag : predefinedTags) {
            if (tag.equals("Popular")) continue; // Skip Popular as it's already handled

            List<ItineraryItem> tagItems = tagMap.get(tag);
            if (tagItems != null && !tagItems.isEmpty()) {
                addSection(tag, tagItems);
            }
        }

        // Populate sections with allSections
        sections.clear();
        for (ExploreSection<ItineraryItem> section : allSections) {
            sections.add(new ExploreSection<>(section.getTitle(), new ArrayList<>(section.getItems())));
        }

        sectionsAdapter.notifyDataSetChanged();
    }

    private String findMatchingPredefinedTag(String tag) {
        for (String predefinedTag : predefinedTags) {
            if (predefinedTag.equalsIgnoreCase(tag)) {
                return predefinedTag; // Return the exact predefined tag name
            }
        }
        return "";
    }

    private void addSection(String title, List<ItineraryItem> items) {
        ExploreSection<ItineraryItem> section = new ExploreSection<>(title, items);
        sections.add(section);
        allSections.add(section);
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
            // Navigate to ExplorePageFragment
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.frameLayout, new ExplorePageFragment())
                        .addToBackStack(null)
                        .commit();
            }
            dropdownPopup.dismiss();
            isDropdownVisible = false;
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

    @Override
    public void onFilterApplied(Filter filter) {
        currentFilter = filter;
        // Apply the filter
        loadDataFromJson();
    }

    protected void setupSystemBars(View view) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });
    }
}