package com.example.Wandr.Fragments;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Adapters.ExploreSectionsAdapter;
import com.example.Wandr.Adapters.HorizontalItemAdapter;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.ExploreSection;
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;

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

public class ExplorePageFragment extends Fragment implements HorizontalItemAdapter.OnItemClickListener {
    private RecyclerView rvSections;
    private ExploreSectionsAdapter sectionsAdapter;
    private List<ExploreSection> sections;
    private List<ExploreSection> allSections;
    private EditText searchEditText;
    private MaterialButton selectedButton;
    private Set<Integer> selectedFilters = new HashSet<>();
    private PopupMenu currentPopupMenu;
    private Set<String> selectedPriceFilters = new HashSet<>();
    private Set<String> selectedRatingFilters = new HashSet<>();
    private AlertDialog filterDialog;

    public ExplorePageFragment() {
        // Required empty public constructor
    }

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

        // Set up toggle button
        setupToggleButton(view);

        // Set up filter/sort button
        setupFilterSortButton(view);

        // Load data from JSON
        loadDataFromJson();

        // Dynamically add buttons based on tags
        LinearLayout tagsLinearLayout = view.findViewById(R.id.tagsLinearLayout);
        addTagButtons(tagsLinearLayout);

        return view;
    }

    private void addTagButtons(LinearLayout tagsLinearLayout) {
        Set<String> tags = getAllTags();
        for (String tag : tags) {
            // Inflate the custom layout
            View buttonView = getLayoutInflater().inflate(R.layout.item_tag_button, tagsLinearLayout, false);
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
                    filterByTag("");
                } else {
                    // Select the button
                    button.setBackgroundColor(getResources().getColor(R.color.SecondaryBlue));
                    button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
                    button.setTextColor(getResources().getColor(R.color.PrimaryBlue));
                    selectedButton = button;
                    filterByTag(tag);
                }
            });
            
            // Add the button to the layout
            tagsLinearLayout.addView(buttonView);
        }
    }

    private Set<String> getAllTags() {
        Set<String> tags = new HashSet<>();
        for (ExploreSection section : allSections) {
            for (ActivityItem item : section.getItems()) {
                tags.addAll(item.getTags());
            }
        }
        return tags;
    }

    private void loadDataFromJson() {
        String jsonString = loadJSONFromAsset("sample_responses/activities.json");
        if (jsonString != null) {
            parseJSON(jsonString);
        }
    }

    private String loadJSONFromAsset(String fileName) {
        String json;
        try {
            InputStream is = getContext().getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
        return json;
    }

    private void parseJSON(String jsonString) {
        try {
            JSONObject rootObject = new JSONObject(jsonString);
            JSONArray dataArray = rootObject.getJSONArray("data");

            // Store all activity items
            List<ActivityItem> allActivities = new ArrayList<>();

            // Process each activity
            for (int i = 0; i < dataArray.length(); i++) {
                JSONObject activityObject = dataArray.getJSONObject(i);
                String id = activityObject.getString("activity_id");
                String title = activityObject.getString("title");
                String description = activityObject.getString("description");
                double rating = activityObject.getDouble("rating");
                double price = activityObject.getDouble("price");
                String username = activityObject.getJSONObject("user").getString("username");
                String thumbnail = activityObject.getString("thumbnail");
                String location = activityObject.getString("location");
                List<String> tags = new ArrayList<>();
                JSONArray tagsArray = activityObject.getJSONArray("tags");
                for (int j = 0; j < tagsArray.length(); j++) {
                    tags.add(tagsArray.getString(j));
                }

                ActivityItem activityItem = new ActivityItem(id, title, description, rating, price, username, thumbnail, location, tags);
                allActivities.add(activityItem);
            }

            // Create sections from activities
            createPriceSections(allActivities);
            createContinentSections(allActivities);
            createTopRatedSection(allActivities);

            // Notify adapter of data changes
            sectionsAdapter.notifyDataSetChanged();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void createContinentSections(List<ActivityItem> allActivities) {
        Map<String, List<ActivityItem>> continentMap = new HashMap<>();

        for (ActivityItem activity : allActivities) {
            for (String tag : activity.getTags()) {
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
                        continentMap.get(tag).add(activity);
                        break;
                }
            }
        }

        for (Map.Entry<String, List<ActivityItem>> entry : continentMap.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                ExploreSection section = new ExploreSection(entry.getKey(), entry.getValue());
                sections.add(section);
                allSections.add(section);
            }
        }
    }

    private void createPriceSections(List<ActivityItem> allActivities) {
        List<ActivityItem> budget = new ArrayList<>();
        List<ActivityItem> midRange = new ArrayList<>();
        List<ActivityItem> luxury = new ArrayList<>();

        for (ActivityItem activity : allActivities) {
            double price = activity.getPrice();

            if (price < 20) {
                budget.add(activity);
            } else if (price < 50) {
                midRange.add(activity);
            } else {
                luxury.add(activity);
            }
        }

        if (!budget.isEmpty()) {
            ExploreSection section = new ExploreSection("Budget Friendly", budget);
            sections.add(section);
            allSections.add(section);
        }

        if (!midRange.isEmpty()) {
            ExploreSection section = new ExploreSection("Mid-Range", midRange);
            sections.add(section);
            allSections.add(section);
        }

        if (!luxury.isEmpty()) {
            ExploreSection section = new ExploreSection("Luxury Experiences", luxury);
            sections.add(section);
            allSections.add(section);
        }
    }

    private void createTopRatedSection(List<ActivityItem> allActivities) {
        List<ActivityItem> topRated = new ArrayList<>();

        for (ActivityItem activity : allActivities) {
            if (activity.getRating() >= 4.5) {
                topRated.add(activity);
            }
        }

        if (!topRated.isEmpty()) {
            ExploreSection section = new ExploreSection("Top Rated", topRated);
            sections.add(0, section);
            allSections.add(0, section);
        }
    }

    private void filterByTag(String tag) {
        sections.clear();
        if (tag.isEmpty()) {
            sections.addAll(allSections);
        } else {
            for (ExploreSection section : allSections) {
                List<ActivityItem> filteredItems = new ArrayList<>();
                for (ActivityItem item : section.getItems()) {
                    if (item.getTags().contains(tag.toLowerCase())) {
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

    private void filterSections(String query) {
        sections.clear();
        if (query.isEmpty()) {
            sections.addAll(allSections);
        } else {
            for (ExploreSection section : allSections) {
                List<ActivityItem> filteredItems = new ArrayList<>();
                for (ActivityItem item : section.getItems()) {
                    if (item.getTitle().toLowerCase().contains(query.toLowerCase())) {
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

    private void setupToggleButton(View view) {
        MaterialButton toggleButton = view.findViewById(R.id.toggleButton);
        
        toggleButton.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(requireContext(), v);
            popup.getMenu().add("Activities");
            popup.getMenu().add("Itineraries");
            
            popup.setOnMenuItemClickListener(item -> {
                String selected = item.getTitle().toString();
                toggleButton.setText(selected);
                if (selected.equals("Itineraries")) {
                    // Switch to ItineraryExplorePageFragment
                    ItineraryExplorePageFragment itineraryFragment = new ItineraryExplorePageFragment();
                    requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.frameLayout, itineraryFragment)
                        .addToBackStack(null)
                        .commit();
                }
                return true;
            });
            
            popup.show();
        });
    }

    private void setupFilterSortButton(View view) {
        MaterialButton filterSortButton = view.findViewById(R.id.filterSortButton);
        
        filterSortButton.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(requireContext(), v);
            popup.getMenuInflater().inflate(R.menu.menu_explore, popup.getMenu());
            
            // Set checked state for filter items based on current filters
            for (String filter : selectedPriceFilters) {
                MenuItem item = null;
                switch (filter) {
                    case "budget":
                        item = popup.getMenu().findItem(R.id.filter_price_budget);
                        break;
                    case "mid":
                        item = popup.getMenu().findItem(R.id.filter_price_mid);
                        break;
                    case "luxury":
                        item = popup.getMenu().findItem(R.id.filter_price_luxury);
                        break;
                }
                if (item != null) {
                    item.setChecked(true);
                }
            }
            
            for (String filter : selectedRatingFilters) {
                MenuItem item = null;
                switch (filter) {
                    case "high":
                        item = popup.getMenu().findItem(R.id.filter_rating_high);
                        break;
                    case "mid":
                        item = popup.getMenu().findItem(R.id.filter_rating_mid);
                        break;
                    case "low":
                        item = popup.getMenu().findItem(R.id.filter_rating_low);
                        break;
                }
                if (item != null) {
                    item.setChecked(true);
                }
            }
            
            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                
                if (itemId == R.id.sort_rating_high) {
                    sortByRating(true);
                } else if (itemId == R.id.sort_rating_low) {
                    sortByRating(false);
                } else if (itemId == R.id.sort_price_high) {
                    sortByPrice(true);
                } else if (itemId == R.id.sort_price_low) {
                    sortByPrice(false);
                } else if (itemId == R.id.filter_price_budget) {
                    toggleFilter("budget", selectedPriceFilters, item);
                    applyFilters();
                } else if (itemId == R.id.filter_price_mid) {
                    toggleFilter("mid", selectedPriceFilters, item);
                    applyFilters();
                } else if (itemId == R.id.filter_price_luxury) {
                    toggleFilter("luxury", selectedPriceFilters, item);
                    applyFilters();
                } else if (itemId == R.id.filter_rating_high) {
                    toggleFilter("high", selectedRatingFilters, item);
                    applyFilters();
                } else if (itemId == R.id.filter_rating_mid) {
                    toggleFilter("mid", selectedRatingFilters, item);
                    applyFilters();
                } else if (itemId == R.id.filter_rating_low) {
                    toggleFilter("low", selectedRatingFilters, item);
                    applyFilters();
                } else if (itemId == R.id.clear_filters) {
                    clearAllFilters();
                }
                return true;
            });
            
            popup.show();
        });
    }

    private void toggleFilter(String filter, Set<String> filterSet, MenuItem item) {
        if (item.isChecked()) {
            filterSet.remove(filter);
            item.setChecked(false);
        } else {
            filterSet.add(filter);
            item.setChecked(true);
        }
    }

    private void applyFilters() {
        sections.clear();
        for (ExploreSection section : allSections) {
            List<ActivityItem> filteredItems = new ArrayList<>();
            for (ActivityItem item : section.getItems()) {
                boolean matchesPrice = selectedPriceFilters.isEmpty();
                boolean matchesRating = selectedRatingFilters.isEmpty();

                // Check price filters
                if (!selectedPriceFilters.isEmpty()) {
                    if (selectedPriceFilters.contains("budget") && item.getPrice() <= 50) {
                        matchesPrice = true;
                    }
                    if (selectedPriceFilters.contains("mid") && item.getPrice() > 50 && item.getPrice() <= 150) {
                        matchesPrice = true;
                    }
                    if (selectedPriceFilters.contains("luxury") && item.getPrice() > 150) {
                        matchesPrice = true;
                    }
                }

                // Check rating filters
                if (!selectedRatingFilters.isEmpty()) {
                    if (selectedRatingFilters.contains("high") && item.getRating() >= 4.5) {
                        matchesRating = true;
                    }
                    if (selectedRatingFilters.contains("mid") && item.getRating() >= 3.5 && item.getRating() < 4.5) {
                        matchesRating = true;
                    }
                    if (selectedRatingFilters.contains("low") && item.getRating() < 3.5) {
                        matchesRating = true;
                    }
                }

                if (matchesPrice && matchesRating) {
                    filteredItems.add(item);
                }
            }
            if (!filteredItems.isEmpty()) {
                sections.add(new ExploreSection(section.getTitle(), filteredItems));
            }
        }
        sectionsAdapter.notifyDataSetChanged();
    }

    private void clearAllFilters() {
        selectedPriceFilters.clear();
        selectedRatingFilters.clear();
        sections.clear();
        sections.addAll(allSections);
        sectionsAdapter.notifyDataSetChanged();
    }

    private void sortByRating(boolean highToLow) {
        for (ExploreSection section : sections) {
            List<ActivityItem> items = section.getItems();
            items.sort((a, b) -> {
                if (highToLow) {
                    return Double.compare(b.getRating(), a.getRating());
                } else {
                    return Double.compare(a.getRating(), b.getRating());
                }
            });
        }
        sectionsAdapter.notifyDataSetChanged();
    }

    private void sortByPrice(boolean highToLow) {
        for (ExploreSection section : sections) {
            List<ActivityItem> items = section.getItems();
            items.sort((a, b) -> {
                if (highToLow) {
                    return Double.compare(b.getPrice(), a.getPrice());
                } else {
                    return Double.compare(a.getPrice(), b.getPrice());
                }
            });
        }
        sectionsAdapter.notifyDataSetChanged();
    }

    @Override
    public void onItemClick(ActivityItem item) {
        // Handle item click
        Toast.makeText(getContext(), "Selected: " + item.getTitle(), Toast.LENGTH_SHORT).show();
    }
}