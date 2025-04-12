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
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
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

public class ExplorePageFragment extends Fragment implements 
        HorizontalItemAdapter.OnItemClickListener<ActivityItem> {
    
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
        rvSections = view.findViewById(R.id.rvSections);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        rvSections.setLayoutManager(layoutManager);
        
        // Enable item caching and view recycling
        rvSections.setItemViewCacheSize(20);
        rvSections.setDrawingCacheEnabled(true);
        rvSections.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_HIGH);
        
        // Set up adapter with initial empty list
        sectionsAdapter = new ExploreSectionsAdapter<>(getContext(), sections, this);
        rvSections.setAdapter(sectionsAdapter);
        
        // Load data after adapter is set up
        loadDataFromJson();

        // Initialize EditText for search
        searchEditText = view.findViewById(R.id.searchEditText);
        searchEditText.addTextChangedListener(new TextWatcher() {
            private android.os.Handler handler = new android.os.Handler();
            private Runnable runnable;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No action needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Remove any pending callbacks
                if (runnable != null) {
                    handler.removeCallbacks(runnable);
                }

                // Create new runnable for the search
                runnable = () -> {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> filterSections(s.toString()));
                    }
                };

                // Post the runnable with a delay
                handler.postDelayed(runnable, 300); // 300ms delay
            }

            @Override
            public void afterTextChanged(Editable s) {
                // No action needed
            }
        });

        // Set up toggle button with custom dropdown
        setupToggleButton(view);

        // Set up filter button - no need to modify appearance as XML already has correct style
        MaterialButton filterButton = view.findViewById(R.id.filterButton);
        filterButton.setOnClickListener(v -> {
            if (getParentFragment() != null) {
                ExploreFilterFragment filterFragment = ExploreFilterFragment.newInstance(
                    new ExploreFilterFragment.FilterCallback() {
                        @Override
                        public void onFilterApplied(Filter filter) {
                            currentFilter = filter;
                            // Save the filter state
                            if (getActivity() != null) {
                                Bundle bundle = new Bundle();
                                bundle.putAll(filter.toBundle());
                                getActivity().getSupportFragmentManager().setFragmentResult("filter_result", bundle);
                            }
                            // Reload and filter data with new filter settings
                            loadDataFromJson();
                        }
                    },
                    currentFilter,
                    false
                );
                FragmentTransaction transaction = getParentFragment().getChildFragmentManager().beginTransaction();
                transaction.replace(R.id.explore_container, filterFragment);
                transaction.addToBackStack(null);
                transaction.commit();
            }
        });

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
        Map<String, List<ActivityItem>> continentMap = new HashMap<>();
        List<ActivityItem> budgetItems = new ArrayList<>();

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

            ActivityItem activityItem = new ActivityItem(id, title, description, rating, price, username, thumbnail, location, "10:00 AM", tags);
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
            }
        }

        // Sort all lists based on current filter
        if (currentFilter != null) {
            switch (currentFilter.getSortBy()) {
                case PRICE_HIGH:
                    popularItems.sort((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
                    budgetItems.sort((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
                    for (List<ActivityItem> items : continentMap.values()) {
                        items.sort((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
                    }
                    break;
                case PRICE_LOW:
                    popularItems.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
                    budgetItems.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
                    for (List<ActivityItem> items : continentMap.values()) {
                        items.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
                    }
                    break;
                case RATING_HIGH:
                    popularItems.sort((a, b) -> Double.compare(b.getRating(), a.getRating()));
                    budgetItems.sort((a, b) -> Double.compare(b.getRating(), a.getRating()));
                    for (List<ActivityItem> items : continentMap.values()) {
                        items.sort((a, b) -> Double.compare(b.getRating(), a.getRating()));
                    }
                    break;
                case RATING_LOW:
                    popularItems.sort((a, b) -> Double.compare(a.getRating(), b.getRating()));
                    budgetItems.sort((a, b) -> Double.compare(a.getRating(), b.getRating()));
                    for (List<ActivityItem> items : continentMap.values()) {
                        items.sort((a, b) -> Double.compare(a.getRating(), b.getRating()));
                    }
                    break;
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
                // Capitalize continent names
                String sectionTitle = capitalizeWords(entry.getKey());
                sections.add(new ExploreSection<>(sectionTitle, entry.getValue()));
                allSections.add(new ExploreSection<>(sectionTitle, entry.getValue()));
            }
        }

        if (!budgetItems.isEmpty()) {
            sections.add(new ExploreSection<>("Budget Friendly", budgetItems));
            allSections.add(new ExploreSection<>("Budget Friendly", budgetItems));
        }

        // Notify adapter
        sectionsAdapter.notifyDataSetChanged();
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

        // Check hours filter (if implemented)
        String hours = currentFilter.getHours();
        if (!hours.equals("Any")) {
            // TODO: Implement hours filtering when the data is available
            // For now, we'll skip hours filtering
        }

        return true;
    }

    private void filterSections(String query) {
        sections.clear();
        if (query.isEmpty()) {
            sections.addAll(allSections);
        } else {
            for (ExploreSection<ActivityItem> section : allSections) {
                List<ActivityItem> filteredItems = new ArrayList<>();
                for (ActivityItem item : section.getItems()) {
                    boolean matchesSearch = query.isEmpty() ||
                            item.getTitle().toLowerCase().contains(query.toLowerCase());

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
            toggleText.setText("Itineraries");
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
                    sectionsAdapter.setFilterSelected(false);
                    filterSections(searchEditText.getText().toString());
                } else {
                    // Select the button
                    button.setBackgroundColor(getResources().getColor(R.color.SecondaryBlue));
                    button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
                    button.setTextColor(getResources().getColor(R.color.PrimaryBlue));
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
        // Handle special tags (Popular and continents)
        if (tag.equals("Popular") || 
            tag.equals("Europe") || 
            tag.equals("Asia") || 
            tag.equals("America") || 
            tag.equals("Australia") || 
            tag.equals("Antarctica") || 
            tag.equals("Africa")) {
            
            // Find and add only the matching section
            for (ExploreSection<ActivityItem> section : allSections) {
                if (section.getTitle().equals(tag) || 
                    (tag.equals("Popular") && section.getTitle().equals("Popular")) ||
                    (tag.equals("Europe") && section.getTitle().equals("Europe")) ||
                    (tag.equals("Asia") && section.getTitle().equals("Asia")) ||
                    (tag.equals("America") && section.getTitle().equals("America")) ||
                    (tag.equals("Australia") && section.getTitle().equals("Australia")) ||
                    (tag.equals("Antarctica") && section.getTitle().equals("Antarctica")) ||
                    (tag.equals("Africa") && section.getTitle().equals("Africa"))) {
                    sections.add(section);
                    break;
                }
            }
        } else {
            // For other tags, filter items within each section
            for (ExploreSection<ActivityItem> section : allSections) {
                List<ActivityItem> filteredItems = new ArrayList<>();
                for (ActivityItem item : section.getItems()) {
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

    private void sortSections() {
        if (currentFilter != null) {
            switch (currentFilter.getSortBy()) {
                case PRICE_HIGH:
                    sections.sort((a, b) -> Double.compare(
                        getAveragePrice(b.getItems()),
                        getAveragePrice(a.getItems())
                    ));
                    break;
                case PRICE_LOW:
                    sections.sort((a, b) -> Double.compare(
                        getAveragePrice(a.getItems()),
                        getAveragePrice(b.getItems())
                    ));
                    break;
                case RATING_HIGH:
                    sections.sort((a, b) -> Double.compare(
                        getAverageRating(b.getItems()),
                        getAverageRating(a.getItems())
                    ));
                    break;
                case RATING_LOW:
                    sections.sort((a, b) -> Double.compare(
                        getAverageRating(a.getItems()),
                        getAverageRating(b.getItems())
                    ));
                    break;
            }
        }
        sectionsAdapter.notifyDataSetChanged();
    }

    private double getAveragePrice(List<ActivityItem> items) {
        if (items == null || items.isEmpty()) {
            return 0.0;
        }
        return items.stream()
                   .mapToDouble(ActivityItem::getPrice)
                   .average()
                   .orElse(0.0);
    }

    private double getAverageRating(List<ActivityItem> items) {
        if (items == null || items.isEmpty()) {
            return 0.0;
        }
        return items.stream()
                   .mapToDouble(ActivityItem::getRating)
                   .average()
                   .orElse(0.0);
    }
}