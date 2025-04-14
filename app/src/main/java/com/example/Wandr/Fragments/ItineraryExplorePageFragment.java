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
        setupTagButtons(view.findViewById(R.id.tagsLinearLayout));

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
                    return false; // Let the RecyclerView handle the touch event
                case MotionEvent.ACTION_MOVE:
                    float currentY = event.getY();
                    float deltaY = currentY - initialY;

                    // Only handle pull-down gesture when at the top
                    if (rvSections.computeVerticalScrollOffset() == 0) {
                        if (deltaY > PULL_DOWN_THRESHOLD && !isSearchBarVisible) {
                            showSearchBar();
                            return true; // Consume the event to prevent scrolling
                        }
                    }

                    // Hide search bar when first section header disappears
                    LinearLayoutManager layoutManager = (LinearLayoutManager) rvSections.getLayoutManager();
                    if (layoutManager != null) {
                        int firstVisiblePosition = layoutManager.findFirstVisibleItemPosition();
                        View firstVisibleView = layoutManager.findViewByPosition(firstVisiblePosition);
                        
                        if (firstVisibleView != null && (firstVisiblePosition > 0 || firstVisibleView.getTop() < 0)) {
                            if (isSearchBarVisible) {
                                hideSearchBar();
                            }
                        }
                    }
                    return false; // Let the RecyclerView handle the touch event
                case MotionEvent.ACTION_UP:
                    initialY = 0;
                    return false; // Let the RecyclerView handle the touch event
            }
            return false; // Let the RecyclerView handle the touch event
        });
    }

    private void showSearchBar() {
        if (!isSearchBarVisible) {
            isSearchBarVisible = true;
            View searchBarContainer = getView().findViewById(R.id.searchBarContainer);
            searchBarContainer.setVisibility(View.VISIBLE);
            searchBarLayout.setVisibility(View.VISIBLE);
            
            // Animate the search bar with a smooth fade and slide effect
            searchBarLayout.setAlpha(0f);
            searchBarLayout.setTranslationY(-20f);
            
            searchBarLayout.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(300)
                .setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator())
                .withStartAction(() -> {
                    // Ensure the search bar is visible before starting animation
                    searchBarLayout.setVisibility(View.VISIBLE);
                })
                .start();
        }
    }

    private void hideSearchBar() {
        if (isSearchBarVisible) {
            isSearchBarVisible = false;
            
            // Animate the search bar with a smooth fade and slide effect
            searchBarLayout.animate()
                .alpha(0f)
                .translationY(-20f)
                .setDuration(300)
                .setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator())
                .withEndAction(() -> {
                    // Only hide the view after animation completes
                    searchBarLayout.setVisibility(View.GONE);
                    View searchBarContainer = getView().findViewById(R.id.searchBarContainer);
                    searchBarContainer.setVisibility(View.GONE);
                    // Reset position for next appearance
                    searchBarLayout.setTranslationY(0f);
                })
                .start();
        }
    }

    private void setupSearch(View view) {
        searchBarLayout = view.findViewById(R.id.searchBarLayout);
        searchEditText = view.findViewById(R.id.searchEditText);
        
        // Set up modern search bar styling
        searchBarLayout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        searchBarLayout.setBoxCornerRadii(12f, 12f, 12f, 12f);
        searchBarLayout.setHint("Search itineraries...");
        searchBarLayout.setStartIconDrawable(R.drawable.ic_search);
        searchBarLayout.setStartIconTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.SecondaryText)));
        
        // Set up the search EditText
        searchEditText.setBackground(null);
        searchEditText.setTextSize(16f);
        searchEditText.setHintTextColor(getResources().getColor(R.color.SecondaryText));
        searchEditText.setTextColor(getResources().getColor(R.color.PrimaryText));
        
        searchEditText.addTextChangedListener(new TextWatcher() {
            private final android.os.Handler handler = new android.os.Handler();
            private Runnable runnable;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (runnable != null) {
                    handler.removeCallbacks(runnable);
                }

                runnable = () -> {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> filterSections(s.toString()));
                    }
                };
                handler.postDelayed(runnable, 300);
            }

            @Override
            public void afterTextChanged(Editable s) {}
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
                        loadDataFromJson();
                    }
                },
                currentFilter
            );
            bottomSheet.show(getChildFragmentManager(), "FilterBottomSheet");
        });
    }

    private void setupTagButtons(LinearLayout container) {
        container.removeAllViews(); // Clear existing buttons to prevent duplications

        // Create a focused list of predefined tags for itineraries without the specific tags mentioned
        List<String> predefinedTags = new ArrayList<>();
        predefinedTags.add("Popular");
        predefinedTags.add("America");
        predefinedTags.add("Asia");
        predefinedTags.add("Australia");
        predefinedTags.add("Europe");
        predefinedTags.add("Antarctica");
        predefinedTags.add("Africa");
        predefinedTags.add("Green");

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
                    filterSections(searchEditText.getText().toString());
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
        if (button != null) {
            button.setBackgroundColor(getResources().getColor(R.color.White));
            button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
            button.setTextColor(getResources().getColor(R.color.SecondaryText));
        }
    }

    private void setSelectedButtonStyle(MaterialButton button) {
        if (button != null) {
            button.setBackgroundColor(getResources().getColor(R.color.SecondaryBlue));
            button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
            button.setTextColor(getResources().getColor(R.color.PrimaryBlue));
        }
    }

    private void filterSectionsByTag(String tag) {
        sections.clear();

        // Handle special tags (Popular and continents)
        if (tag.equals("Popular") ||
                tag.equals("Europe") ||
                tag.equals("Asia") ||
                tag.equals("America") ||
                tag.equals("Australia") ||
                tag.equals("Antarctica") ||
                tag.equals("Africa")) {

            // Find and add only the matching section
            for (ExploreSection<ItineraryItem> section : allSections) {
                String sectionTitle = section.getTitle();
                if (sectionTitle.equals(tag) ||
                        (tag.equals("Europe") && sectionTitle.equals("Europe Adventures")) ||
                        (tag.equals("Asia") && sectionTitle.equals("Asia Adventures")) ||
                        (tag.equals("America") && sectionTitle.contains("America Adventures")) ||
                        (tag.equals("Australia") && sectionTitle.equals("Australia Adventures")) ||
                        (tag.equals("Antarctica") && sectionTitle.equals("Antarctica Adventures")) ||
                        (tag.equals("Africa") && sectionTitle.equals("Africa Adventures"))) {

                    // Create a new section instance to avoid duplication
                    sections.add(new ExploreSection<>(section.getTitle(),
                            new ArrayList<>(section.getItems())));
                }
            }
        } else {
            // For other tags, filter items within each section
            Set<String> processedIds = new HashSet<>();

            for (ExploreSection<ItineraryItem> section : allSections) {
                List<ItineraryItem> filteredItems = new ArrayList<>();

                for (ItineraryItem item : section.getItems()) {
                    if (item.getTags().contains(tag) && processedIds.add(item.getId())) {
                        filteredItems.add(item);
                    }
                }

                if (!filteredItems.isEmpty()) {
                    // Create a new section to avoid references to allSections
                    sections.add(new ExploreSection<>(section.getTitle(), filteredItems));
                }
            }
        }

        sectionsAdapter.notifyDataSetChanged();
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
        List<ItineraryItem> uniqueItems = new ArrayList<>();
        Map<String, List<ItineraryItem>> continentMap = new HashMap<>();
        List<ItineraryItem> budgetItems = new ArrayList<>();

        // Process items in a single pass
        for (ItineraryItem item : allItems) {
            // Apply filters first
            if (!passesFilters(item)) {
                continue;
            }

            // Skip if we've already processed this item by ID
            if (!processedIds.add(item.getId())) {
                continue;
            }

            // Add to unique items list
            uniqueItems.add(item);

            // Process by price range
            String priceRange = item.getPriceRange().toLowerCase();
            if (priceRange.contains("budget") || priceRange.contains("$") || priceRange.contains("cheap")) {
                budgetItems.add(item);
            }

            // Process by continent - only add to one continent list
            boolean addedToContinent = false;
            for (String tag : item.getTags()) {
                String lowercaseTag = tag.toLowerCase();
                if (!addedToContinent) {
                    if (lowercaseTag.contains("asia") || lowercaseTag.equals("japan") ||
                            lowercaseTag.equals("china") || lowercaseTag.equals("thailand")) {
                        continentMap.computeIfAbsent("Asia", k -> new ArrayList<>()).add(item);
                        addedToContinent = true;
                    } else if (lowercaseTag.contains("europe") || lowercaseTag.equals("france") ||
                            lowercaseTag.equals("italy") || lowercaseTag.equals("spain")) {
                        continentMap.computeIfAbsent("Europe", k -> new ArrayList<>()).add(item);
                        addedToContinent = true;
                    } else if (lowercaseTag.contains("america") || lowercaseTag.equals("usa") ||
                            lowercaseTag.equals("canada") || lowercaseTag.equals("mexico")) {
                        continentMap.computeIfAbsent("America", k -> new ArrayList<>()).add(item);
                        addedToContinent = true;
                    } else if (lowercaseTag.contains("australia") || lowercaseTag.equals("sydney")) {
                        continentMap.computeIfAbsent("Australia", k -> new ArrayList<>()).add(item);
                        addedToContinent = true;
                    } else if (lowercaseTag.contains("africa")) {
                        continentMap.computeIfAbsent("Africa", k -> new ArrayList<>()).add(item);
                        addedToContinent = true;
                    } else if (lowercaseTag.contains("antarctica")) {
                        continentMap.computeIfAbsent("Antarctica", k -> new ArrayList<>()).add(item);
                        addedToContinent = true;
                    }
                }
            }
        }

        // Clear existing sections
        sections.clear();
        allSections.clear();

        // Add all items section
        if (!uniqueItems.isEmpty()) {
            allSections.add(new ExploreSection<>("All Itineraries", uniqueItems));
        }

        // Add price range sections
        if (!budgetItems.isEmpty()) {
            allSections.add(new ExploreSection<>("Budget Friendly", budgetItems));
        }

        // Add continent sections
        for (Map.Entry<String, List<ItineraryItem>> entry : continentMap.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                String sectionTitle = entry.getKey() + " Adventures";
                allSections.add(new ExploreSection<>(sectionTitle, entry.getValue()));
            }
        }

        // Sort sections based on current filter
        sortSections();

        // Populate sections with allSections
        sections.clear();
        for (ExploreSection<ItineraryItem> section : allSections) {
            sections.add(new ExploreSection<>(section.getTitle(), new ArrayList<>(section.getItems())));
        }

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

        // For itineraries, we check price range as a string
        String priceRange = item.getPriceRange().toLowerCase();
        int priceLevel = 1; // Default to lowest

        if (priceRange.contains("$$$") || priceRange.contains("luxury") || priceRange.contains("expensive")) {
            priceLevel = 3;
        } else if (priceRange.contains("$$") || priceRange.contains("mid")) {
            priceLevel = 2;
        }

        // Convert filter prices to levels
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

        return priceLevel >= minPriceLevel && priceLevel <= maxPriceLevel;
    }

    private void filterSections(String query) {
        sections.clear();

        if (query.isEmpty() && selectedButton == null) {
            // Copy all sections using new instances to avoid reference issues
            for (ExploreSection<ItineraryItem> section : allSections) {
                sections.add(new ExploreSection<>(section.getTitle(), new ArrayList<>(section.getItems())));
            }
            sectionsAdapter.setFilterSelected(false);
        } else {
            // Search through sections and create new filtered sections
            Set<String> addedItemIds = new HashSet<>();

            for (ExploreSection<ItineraryItem> section : allSections) {
                List<ItineraryItem> filteredItems = new ArrayList<>();

                for (ItineraryItem item : section.getItems()) {
                    boolean matchesSearch = query.isEmpty() ||
                            item.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                            item.getDescription().toLowerCase().contains(query.toLowerCase()) ||
                            item.getLocation().toLowerCase().contains(query.toLowerCase());

                    // Only add if it matches search and hasn't been added to another section
                    if (matchesSearch && addedItemIds.add(item.getId())) {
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

        // Create dropdown view
        View dropdownView = getLayoutInflater().inflate(R.layout.dropdown_menu, null);
        dropdownPopup = new PopupWindow(
                dropdownView,
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT,
                true
        );

        dropdownPopup.setBackgroundDrawable(new ColorDrawable(getResources().getColor(android.R.color.transparent)));

        TextView optionText = dropdownView.findViewById(R.id.optionText);
        optionText.setText("Activities");

        optionText.setOnClickListener(v -> {
            toggleText.setText("Activities");
            dropdownPopup.dismiss();
            isDropdownVisible = false;
            switchToActivities();
        });

        toggleButton.setOnClickListener(v -> {
            if (!isDropdownVisible) {
                dropdownPopup.showAsDropDown(toggleButton, 0, 0, Gravity.BOTTOM);
                isDropdownVisible = true;
            } else {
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

    private void sortSections() {
        if (currentFilter != null) {
            switch (currentFilter.getSortBy()) {
                case PRICE_HIGH:
                    allSections.sort((a, b) -> Double.compare(
                            getAveragePrice(b.getItems()),
                            getAveragePrice(a.getItems())
                    ));
                    break;
                case PRICE_LOW:
                    allSections.sort((a, b) -> Double.compare(
                            getAveragePrice(a.getItems()),
                            getAveragePrice(b.getItems())
                    ));
                    break;
                case RATING_HIGH:
                    allSections.sort((a, b) -> Double.compare(
                            getAverageRating(b.getItems()),
                            getAverageRating(a.getItems())
                    ));
                    break;
                case RATING_LOW:
                    allSections.sort((a, b) -> Double.compare(
                            getAverageRating(a.getItems()),
                            getAverageRating(b.getItems())
                    ));
                    break;
            }
        }
    }

    private double getAveragePrice(List<ItineraryItem> items) {
        if (items == null || items.isEmpty()) {
            return 0.0;
        }

        double total = 0;
        int count = 0;

        for (ItineraryItem item : items) {
            String priceRange = item.getPriceRange().toLowerCase();
            int price = 0;

            if (priceRange.contains("$$$")) {
                price = 3;
            } else if (priceRange.contains("$$")) {
                price = 2;
            } else if (priceRange.contains("$")) {
                price = 1;
            }

            total += price;
            count++;
        }

        return count > 0 ? total / count : 0;
    }

    private double getAverageRating(List<ItineraryItem> items) {
        if (items == null || items.isEmpty()) {
            return 0.0;
        }

        double total = 0;
        for (ItineraryItem item : items) {
            total += item.getRating();
        }

        return total / items.size();
    }

    protected void setupSystemBars(View view) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });
    }
}