package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
    private RecyclerView rvSections; // This is the correct ID from your layout
    private ExploreSectionsAdapter sectionsAdapter;
    private List<ExploreSection> sections;

    public ExplorePageFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sections = new ArrayList<>();
        loadDataFromJson();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                           Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore_page, container, false);
        
        // Initialize RecyclerView with correct ID
        rvSections = view.findViewById(R.id.rvSections);
        rvSections.setLayoutManager(new LinearLayoutManager(getContext()));
        
        // Set up adapter
        sectionsAdapter = new ExploreSectionsAdapter(getContext(), sections, this);
        rvSections.setAdapter(sectionsAdapter);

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
            
            // Process each activity and create ActivityItem objects
            for (int i = 0; i < dataArray.length(); i++) {
                JSONObject activityObj = dataArray.getJSONObject(i);
                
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
            }
            
            // Create location-based sections
            Map<String, List<ActivityItem>> locationMap = new HashMap<>();
            
            // Group activities by location (based on tags)
            for (int i = 0; i < dataArray.length(); i++) {
                JSONObject activityObj = dataArray.getJSONObject(i);
                String title = activityObj.getString("title");
                
                if (activityObj.has("tags")) {
                    JSONArray tags = activityObj.getJSONArray("tags");
                    
                    for (int j = 0; j < tags.length(); j++) {
                        String tag = tags.getString(j);
                        // Use tags as location categories (excluding continents)
                        if (!tag.equalsIgnoreCase("europe") && 
                            !tag.equalsIgnoreCase("asia") && 
                            !tag.equalsIgnoreCase("africa")) {
                            
                            // Capitalize tag name
                            String locationCategory = tag.substring(0, 1).toUpperCase() + tag.substring(1);
                            
                            if (!locationMap.containsKey(locationCategory)) {
                                locationMap.put(locationCategory, new ArrayList<>());
                            }
                            
                            // Find the ActivityItem for this title
                            for (ActivityItem activity : allActivities) {
                                if (activity.getTitle().equals(title)) {
                                    locationMap.get(locationCategory).add(activity);
                                    break;
                                }
                            }
                        }
                    }
                }
            }
            
            // Create sections for locations
            for (Map.Entry<String, List<ActivityItem>> entry : locationMap.entrySet()) {
                sections.add(new ExploreSection("Explore " + entry.getKey(), entry.getValue()));
            }
            
            // Create price-based sections
            createPriceSections(allActivities);
            
            // Create rating-based section
            createTopRatedSection(allActivities);
            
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
            sections.add(new ExploreSection("Budget Friendly", budget));
        }
        
        if (!midRange.isEmpty()) {
            sections.add(new ExploreSection("Mid-Range", midRange));
        }
        
        if (!luxury.isEmpty()) {
            sections.add(new ExploreSection("Luxury Experiences", luxury));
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
            // Add top rated section at the beginning
            sections.add(0, new ExploreSection("Top Rated", topRated));
        }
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