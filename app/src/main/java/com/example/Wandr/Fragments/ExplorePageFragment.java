package com.example.Wandr.Fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Adapters.ExploreSectionsAdapter;
import com.example.Wandr.Adapters.HorizontalItemAdapter;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.ExploreSection;
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;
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

public class ExplorePageFragment extends Fragment implements HorizontalItemAdapter.OnItemClickListener {
    private RecyclerView rvSections;
    private ExploreSectionsAdapter sectionsAdapter;
    private List<ExploreSection> sections;
    private List<ExploreSection> allSections;
    private EditText searchEditText;
    private ChipGroup chipGroup;
    private MaterialButton selectedButton;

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

        // Initialize ChipGroup for filter tags
        chipGroup = view.findViewById(R.id.chipGroup);

        // Load data from JSON
        loadDataFromJson();

        // Dynamically add buttons based on tags
        LinearLayout tagsLinearLayout = view.findViewById(R.id.tagsLinearLayout);
        addTagButtons(tagsLinearLayout);

        return view;
    }

    private void addTagButtons(LinearLayout tagsLinearLayout) {
        Set<String> tags = getAllTags(); // Method to get all unique tags
        for (String tag : tags) {
            MaterialButton button = new MaterialButton(getContext());
            button.setText(tag);
            button.setCornerRadius(32); // Make the buttons rounder
            button.setBackgroundColor(getResources().getColor(R.color.SecondaryBlue));
            button.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) button.getLayoutParams();
            params.setMargins(8, 0, 8, 0); // Add margin between the buttons
            button.setLayoutParams(params);
            button.setPadding(16, 8, 16, 8); // Make the buttons shorter
            button.setOnClickListener(v -> {
                if (selectedButton != null) {
                    selectedButton.setBackgroundColor(getResources().getColor(R.color.SecondaryBlue));
                }
                if (selectedButton == button) {
                    selectedButton = null;
                    filterByTag("");
                } else {
                    button.setBackgroundColor(getResources().getColor(R.color.PrimaryBlue));
                    selectedButton = button;
                    filterByTag(tag);
                }
            });
            tagsLinearLayout.addView(button);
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

    @Override
    public void onItemClick(ActivityItem item) {
        // Handle item click
        Toast.makeText(getContext(), "Selected: " + item.getTitle(), Toast.LENGTH_SHORT).show();
    }
}