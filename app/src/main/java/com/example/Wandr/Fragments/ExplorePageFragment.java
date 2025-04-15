package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.view.ViewGroup.LayoutParams;
import android.graphics.drawable.ColorDrawable;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.ImageView;
import android.view.ViewTreeObserver;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.animation.ValueAnimator;
import android.content.res.ColorStateList;

import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Activities.ActPageActivity;
import com.example.Wandr.Adapters.ExploreSectionsAdapter;
import com.example.Wandr.Adapters.HorizontalItemAdapter;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.ExploreSection;
import com.example.Wandr.Models.Filter;
import com.example.Wandr.R;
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

public class ExplorePageFragment extends Fragment implements 
        HorizontalItemAdapter.OnItemClickListener<ActivityItem> {
    
    private RecyclerView rvSections;
    private ExploreSectionsAdapter<ActivityItem> sectionsAdapter;
    private List<ExploreSection<ActivityItem>> sections;
    private List<ExploreSection<ActivityItem>> allSections;
    private EditText searchEditText;
    private TextInputLayout searchBarLayout;
    private MaterialButton selectedButton;
    private PopupWindow dropdownPopup;
    private boolean isDropdownVisible = false;
    private float initialY = 0;
    private static final float PULL_DOWN_THRESHOLD = 50;
    private static final float PULL_UP_THRESHOLD = -25;
    private Filter currentFilter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore_page, container, false);
        setupSystemBars(view);

        // Initialize sections list
        sections = new ArrayList<>();
        allSections = new ArrayList<>();

        // Initialize filter from saved state or create new one
        if (savedInstanceState != null) {
            currentFilter = Filter.fromBundle(savedInstanceState);
        } else if (getArguments() != null) {
            currentFilter = Filter.fromBundle(getArguments());
        } else {
            currentFilter = new Filter();
        }

        // Initialize RecyclerView
        setupRecyclerView(view);

        // Initialize search
        setupSearch(view);

        // Load data after adapter is set up
        loadDataFromJson();

        // Setup toggle button with dropdown
        setupToggleButton(view);

        // Set up filter button - no need to modify appearance as XML already has correct style
        setupFilterButton(view);

        // Set up fragment result listener to receive filter updates
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager().setFragmentResultListener(
                "filter_result",
                getViewLifecycleOwner(),
                (requestKey, result) -> {
                    currentFilter = Filter.fromBundle(result);
                    loadDataFromJson();
                }
            );
        }

        // Dynamically add tag buttons based on tags
        LinearLayout tagsContainer = view.findViewById(R.id.tagsLinearLayout);
        addTagButtons(tagsContainer);

        return view;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (currentFilter != null) {
            outState.putAll(currentFilter.toBundle());
        }
    }

    private void loadDataFromJson() {
        String jsonString = loadJSONFromAsset("sample_responses/activities.json");
        if (jsonString != null) {
            try {
                parseJSON(jsonString);
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(getContext(), "Error parsing JSON data", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(getContext(), "Error loading data", Toast.LENGTH_SHORT).show();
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
        Map<String, List<ActivityItem>> tagMap = new HashMap<>();

        // Process all activities
        for (int i = 0; i < dataArray.length(); i++) {
            JSONObject activityObject = dataArray.getJSONObject(i);
            ActivityItem activityItem = createActivityItemFromJson(activityObject);
            
            if (activityItem == null) continue;
            
            allItems.add(activityItem);

            // Add to sections based on criteria
            if (activityItem.getRating() >= 4.5) {
                popularItems.add(activityItem);
            }

            // Add to tag sections - use exact predefined tag names
            for (String tag : activityItem.getTags()) {
                // Find matching predefined tag
                String matchingTag = findMatchingPredefinedTag(tag);
                if (!matchingTag.isEmpty()) {
                    tagMap.computeIfAbsent(matchingTag, k -> new ArrayList<>()).add(activityItem);
                }
            }
        }

        // Sort all lists based on current filter
        sortItemsByFilter(popularItems, tagMap);

        // Create sections
        createAndAddSections(popularItems, tagMap);
    }

    private ActivityItem createActivityItemFromJson(JSONObject activityObject) throws JSONException {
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
            return null;
        }

        // Create activity item
        List<String> tags = new ArrayList<>();
        JSONArray tagsArray = activityObject.getJSONArray("tags");
        for (int j = 0; j < tagsArray.length(); j++) {
            tags.add(tagsArray.getString(j));
        }

        return new ActivityItem(id, title, description, rating, price, username, thumbnail, location, "10:00 AM", tags);
    }

    private boolean passesFilters(double rating, double price) {
        if (currentFilter == null) {
            return true; // If no filter is set, pass all items
        }
        
        // Check price filter
        if (price < currentFilter.getMinPrice() || price > currentFilter.getMaxPrice()) {
            return false;
        }

        // Check rating filter
        if (rating < currentFilter.getMinRating()) {
            return false;
        }

        return true;
    }

    private void sortItemsByFilter(List<ActivityItem> popularItems, 
                                 Map<String, List<ActivityItem>> tagMap) {
        if (currentFilter == null) return;

        switch (currentFilter.getSortBy()) {
            case PRICE_HIGH:
                sortItemsByPrice(popularItems, tagMap, true);
                break;
            case PRICE_LOW:
                sortItemsByPrice(popularItems, tagMap, false);
                break;
            case RATING_HIGH:
                sortItemsByRating(popularItems, tagMap, true);
                break;
            case RATING_LOW:
                sortItemsByRating(popularItems, tagMap, false);
                break;
        }
    }

    private void sortItemsByPrice(List<ActivityItem> popularItems,
                                Map<String, List<ActivityItem>> tagMap, boolean descending) {
        popularItems.sort((a, b) -> descending ? 
            Double.compare(b.getPrice(), a.getPrice()) : 
            Double.compare(a.getPrice(), b.getPrice()));
        
        for (List<ActivityItem> items : tagMap.values()) {
            items.sort((a, b) -> descending ? 
                Double.compare(b.getPrice(), a.getPrice()) : 
                Double.compare(a.getPrice(), b.getPrice()));
        }
    }

    private void sortItemsByRating(List<ActivityItem> popularItems,
                                 Map<String, List<ActivityItem>> tagMap, boolean descending) {
        popularItems.sort((a, b) -> descending ? 
            Double.compare(b.getRating(), a.getRating()) : 
            Double.compare(a.getRating(), b.getRating()));
        
        for (List<ActivityItem> items : tagMap.values()) {
            items.sort((a, b) -> descending ? 
                Double.compare(b.getRating(), a.getRating()) : 
                Double.compare(a.getRating(), b.getRating()));
        }
    }

    private void createAndAddSections(List<ActivityItem> popularItems, 
                                    Map<String, List<ActivityItem>> tagMap) {
        sections.clear();
        allSections.clear();

        // Add Popular section if there are popular items
        if (!popularItems.isEmpty()) {
            addSection("Popular", popularItems);
        }

        // Add sections for predefined tags
        for (String tag : predefinedTags) {
            if (tag.equals("Popular")) continue; // Skip Popular as it's already handled
            
            List<ActivityItem> tagItems = tagMap.get(tag);
            if (tagItems != null && !tagItems.isEmpty()) {
                addSection(tag, tagItems);
            }
        }

        // Copy all sections to allSections
        allSections.addAll(sections);
        sectionsAdapter.notifyDataSetChanged();
    }

    private void addSection(String title, List<ActivityItem> items) {
        ExploreSection<ActivityItem> section = new ExploreSection<>(title, items);
        sections.add(section);
        allSections.add(section);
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
        Set<String> addedItemIds = new HashSet<>();

        if (query.isEmpty() && selectedButton == null) {
            // If no search query and no selected button, show sections based on predefined tags
            for (String tag : predefinedTags) {
                List<ActivityItem> filteredItems = new ArrayList<>();
                for (ExploreSection<ActivityItem> section : allSections) {
                    for (ActivityItem item : section.getItems()) {
                        // Special handling for Popular tag
                        if (tag.equals("Popular")) {
                            if (item.getRating() >= 4.5 && passesFilters(item.getRating(), item.getPrice()) && addedItemIds.add(item.getId())) {
                                filteredItems.add(item);
                            }
                        } else {
                            // For other tags, check if item has matching tag
                            boolean hasMatchingTag = false;
                            for (String itemTag : item.getTags()) {
                                if (itemTag.equalsIgnoreCase(tag)) {
                                    hasMatchingTag = true;
                                    break;
                                }
                            }
                            
                            if (hasMatchingTag && passesFilters(item.getRating(), item.getPrice()) && addedItemIds.add(item.getId())) {
                                filteredItems.add(item);
                            }
                        }
                    }
                }
                if (!filteredItems.isEmpty()) {
                    sections.add(new ExploreSection<>(tag, filteredItems));
                }
            }
        } else if (query.isEmpty() && selectedButton != null) {
            // If no search query but has selected button, maintain the current filter
            filterSectionsByTag(selectedButton.getText().toString());
        } else {
            // If there's a search query, filter based on both search and selected button
            for (ExploreSection<ActivityItem> section : allSections) {
                List<ActivityItem> filteredItems = new ArrayList<>();
                for (ActivityItem item : section.getItems()) {
                    boolean matchesSearch = item.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                            item.getDescription().toLowerCase().contains(query.toLowerCase()) ||
                            item.getLocation().toLowerCase().contains(query.toLowerCase());
                    boolean matchesTag = selectedButton == null || 
                                      item.getTags().contains(selectedButton.getText().toString());
                    
                    if (matchesSearch && matchesTag && addedItemIds.add(item.getId()) && passesFilters(item.getRating(), item.getPrice())) {
                        filteredItems.add(item);
                    }
                }
                if (!filteredItems.isEmpty()) {
                    sections.add(new ExploreSection<>("", filteredItems));
                }
            }
        }
        sectionsAdapter.notifyDataSetChanged();
    }

    // List of predefined tags
    private String[] predefinedTags = {
        "Popular",
        "Food & Drinks",
        "Attractions",
        "Museums",
        "Shopping",
        "Groceries",
        "Hotels",
        "America",
        "Asia",
        "Australia",
        "Europe",
        "Antarctica",
        "Africa"
    };

    @Override
    public void onItemClick(ActivityItem item) {
        Intent intent = new Intent(getContext(), ActPageActivity.class);
        intent.putExtra("activity_id", item.getId());
        startActivity(intent);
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
        optionText.setText("Itineraries");

        optionText.setOnClickListener(v -> {
            // Navigate to ItineraryExplorePageFragment
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.frameLayout, new ItineraryExplorePageFragment())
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

    protected void setupSystemBars(View view) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });
    }

    private void addTagButtons(LinearLayout container) {
        // Create a list of predefined tags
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

    private void filterSectionsByTag(String tag) {
        sections.clear();
        Set<String> addedItemIds = new HashSet<>();
        String lowercaseTag = tag.toLowerCase();

        // For "Popular" tag, handle differently
        if (tag.equals("Popular")) {
            List<ActivityItem> popularItems = new ArrayList<>();
            for (ExploreSection<ActivityItem> section : allSections) {
                for (ActivityItem item : section.getItems()) {
                    if (item.getRating() >= 4.5 && passesFilters(item.getRating(), item.getPrice()) && addedItemIds.add(item.getId())) {
                        popularItems.add(item);
                    }
                }
            }
            if (!popularItems.isEmpty()) {
                // Sort items based on current filter
                sortItems(popularItems);
                sections.add(new ExploreSection<>("", popularItems));
            }
        } else {
            // For other tags, combine all items into one section without a title
            List<ActivityItem> allItems = new ArrayList<>();
            for (ExploreSection<ActivityItem> section : allSections) {
                for (ActivityItem item : section.getItems()) {
                    boolean hasMatchingTag = false;
                    for (String itemTag : item.getTags()) {
                        if (itemTag.toLowerCase().equals(lowercaseTag)) {
                            hasMatchingTag = true;
                            break;
                        }
                    }
                    
                    if (hasMatchingTag && passesFilters(item.getRating(), item.getPrice()) && addedItemIds.add(item.getId())) {
                        allItems.add(item);
                    }
                }
            }
            if (!allItems.isEmpty()) {
                // Sort items based on current filter
                sortItems(allItems);
                sections.add(new ExploreSection<>("", allItems));
            }
        }

        // Notify adapter of changes
        if (sectionsAdapter != null) {
            sectionsAdapter.notifyDataSetChanged();
        }
    }

    private String findMatchingPredefinedTag(String tag) {
        for (String predefinedTag : predefinedTags) {
            if (predefinedTag.equalsIgnoreCase(tag)) {
                return predefinedTag; // Return the exact predefined tag name
            }
        }
        return "";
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
                searchBarLayout.setStartIconTintList(ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
            } else {
                searchBarLayout.setBoxStrokeColor(getResources().getColor(R.color.textbox_color));
                searchBarLayout.setStartIconTintList(ColorStateList.valueOf(getResources().getColor(R.color.SecondaryText)));
            }
        });
    }

    private void setupSearchTextWatcher() {
        final android.os.Handler handler = new android.os.Handler();
        final Runnable[] runnableHolder = new Runnable[1];

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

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

    private void sortItems(List<ActivityItem> items) {
        if (currentFilter == null) return;

        switch (currentFilter.getSortBy()) {
            case PRICE_HIGH:
                items.sort((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
                break;
            case PRICE_LOW:
                items.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
                break;
            case RATING_HIGH:
                items.sort((a, b) -> Double.compare(b.getRating(), a.getRating()));
                break;
            case RATING_LOW:
                items.sort((a, b) -> Double.compare(a.getRating(), b.getRating()));
                break;
        }
    }

    private void setupRecyclerView(View view) {
        rvSections = view.findViewById(R.id.rvSections);
        sections = new ArrayList<>();
        allSections = new ArrayList<>();
        
        // Set up RecyclerView
        rvSections.setLayoutManager(new LinearLayoutManager(getContext()));
        sectionsAdapter = new ExploreSectionsAdapter<>(getContext(), sections, this::onItemClick);
        rvSections.setAdapter(sectionsAdapter);
        
        // Enable nested scrolling
        rvSections.setNestedScrollingEnabled(true);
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
}