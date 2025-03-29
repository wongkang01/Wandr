package com.example.Wandr.Fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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

public class ExplorePageFragment extends Fragment implements HorizontalItemAdapter.OnItemClickListener {
    private RecyclerView rvSections;
    private ExploreSectionsAdapter sectionsAdapter;
    private List<ExploreSection> sections;
    private List<ExploreSection> allSections;
    private EditText searchEditText;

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

        // Load data from JSON
        loadDataFromJson();

        return view;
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
            return json;
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    private void parseJSON(String jsonString) {
        try {
            JSONObject rootObject = new JSONObject(jsonString);
            JSONArray dataArray = rootObject.getJSONArray("data");

            // Store all activity items
            List<ActivityItem> allActivities = new ArrayList<>();

            // Create a map for continent-based sections
            Map<String, List<ActivityItem>> continentMap = new HashMap<>();

            // Process each activity
            for (int i = 0; i < dataArray.length(); i++) {
                JSONObject activityObj = dataArray.getJSONObject(i);

                // Create ActivityItem
                String id = activityObj.getString("activity_id");
                String title = activityObj.getString("title");
                String description = activityObj.getString("description");
                double rating = activityObj.getDouble("rating");
                double price = activityObj.getDouble("price");
                String location = activityObj.getString("location");
                String thumbnail = activityObj.optString("thumbnail", "");

                // Get username
                String username = "Unknown";
                if (activityObj.has("user")) {
                    JSONObject userObj = activityObj.getJSONObject("user");
                    username = userObj.getString("username");
                }

                ActivityItem item = new ActivityItem(id, title, description, rating,
                        price, username, thumbnail, location);
                allActivities.add(item);

                // Group by continent tags
                if (activityObj.has("tags")) {
                    JSONArray tags = activityObj.getJSONArray("tags");

                    for (int j = 0; j < tags.length(); j++) {
                        String tag = tags.getString(j);

                        // Only consider continental tags
                        if (tag.equalsIgnoreCase("europe") ||
                                tag.equalsIgnoreCase("asia") ||
                                tag.equalsIgnoreCase("africa") ||
                                tag.equalsIgnoreCase("north america") ||
                                tag.equalsIgnoreCase("south america") ||
                                tag.equalsIgnoreCase("australia") ||
                                tag.equalsIgnoreCase("antarctica")) {

                            // Capitalize tag for display
                            String formattedTag = tag.substring(0, 1).toUpperCase() + tag.substring(1);

                            // Create section list if it doesn't exist
                            if (!continentMap.containsKey(formattedTag)) {
                                continentMap.put(formattedTag, new ArrayList<>());
                            }

                            // Add the item to this continent's list
                            continentMap.get(formattedTag).add(item);
                        }
                    }
                }
            }

            // Create sections from continents
            for (String continent : new String[]{"Asia", "Australia", "Europe", "North America", "South America", "Africa", "Antarctica"}) {
                if (continentMap.containsKey(continent)) {
                    ExploreSection section = new ExploreSection("Explore " + continent, continentMap.get(continent));
                    sections.add(section);
                    allSections.add(section);
                }
            }

            // Add other sections based on price and rating
            createPriceSections(allActivities);
            createTopRatedSection(allActivities);

            // Notify adapter of data changes
            sectionsAdapter.notifyDataSetChanged();

        } catch (JSONException e) {
            e.printStackTrace();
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

    private void filterSections(String query) {
        sections.clear();
        if (query.isEmpty()) {
            sections.addAll(allSections);
        } else {
            for (ExploreSection section : allSections) {
                List<ActivityItem> filteredItems = new ArrayList<>();
                for (ActivityItem item : section.getItems()) {
                    if (item.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                            item.getDescription().toLowerCase().contains(query.toLowerCase())) {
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

        // In a real app, you'd launch a details activity:
        // Intent intent = new Intent(getContext(), ActivityDetailActivity.class);
        // intent.putExtra("activity_id", item.getId());
        // intent.putExtra("activity_title", item.getTitle());
        // intent.putExtra("activity_description", item.getDescription());
        // intent.putExtra("activity_rating", item.getRating());
        // intent.putExtra("activity_price", item.getPrice());
        // intent.putExtra("activity_thumbnail", item.getThumbnail());
        // startActivity(intent);
    }
}