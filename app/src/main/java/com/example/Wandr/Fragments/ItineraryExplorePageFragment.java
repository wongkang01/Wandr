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

            import androidx.annotation.NonNull;
            import androidx.fragment.app.Fragment;
            import androidx.recyclerview.widget.LinearLayoutManager;
            import androidx.recyclerview.widget.RecyclerView;

            import com.example.Wandr.Activities.ItineraryPageActivity;
            import com.example.Wandr.Adapters.ExploreSectionsAdapter;
            import com.example.Wandr.Adapters.HorizontalItemAdapter;
            import com.example.Wandr.Models.ExploreSection;
            import com.example.Wandr.Models.ItineraryItem;
            import com.example.Wandr.Models.User;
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

            public class ItineraryExplorePageFragment extends Fragment implements HorizontalItemAdapter.OnItemClickListener<ItineraryItem> {
                private RecyclerView rvSections;
                private ExploreSectionsAdapter<ItineraryItem> sectionsAdapter;
                private List<ExploreSection<ItineraryItem>> sections;
                private List<ExploreSection<ItineraryItem>> allSections;
                private EditText searchEditText;
                private MaterialButton selectedButton;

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

                    // Load data
                    loadDataFromJson();

                    // Dynamically add tag buttons based on tags
                    LinearLayout tagsContainer = view.findViewById(R.id.tagsLinearLayout);
                    addTagButtons(tagsContainer);

                    return view;
                }

                private void addTagButtons(LinearLayout container) {
                    // Create a list of predefined tags for itineraries
                    List<String> predefinedTags = new ArrayList<>();
                    predefinedTags.add("Popular");
                    predefinedTags.add("Budget Friendly");
                    predefinedTags.add("Mid-Range");
                    predefinedTags.add("Luxury Experiences");
                    predefinedTags.add("Asia");
                    predefinedTags.add("Europe");
                    predefinedTags.add("North America");
                    predefinedTags.add("South America");
                    predefinedTags.add("Africa");
                    predefinedTags.add("Oceania");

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
                    String jsonString = loadJSONFromAsset("sample_responses/itineraries.json");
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
            
            // Price sections
            if (!budgetItems.isEmpty()) {
                sections.add(new ExploreSection("Budget Friendly", budgetItems));
            }
            
            if (!midRangeItems.isEmpty()) {
                sections.add(new ExploreSection("Mid-Range", midRangeItems));
            }
            
            if (!luxuryItems.isEmpty()) {
                sections.add(new ExploreSection("Luxury Experiences", luxuryItems));
            }

            // Store all sections for filtering
            allSections.addAll(sections);
            
            // Notify adapter of data change
            sectionsAdapter.notifyDataSetChanged();

        } catch (IOException | JSONException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Error loading data", Toast.LENGTH_SHORT).show();
        }
    }

    private void filterSections(String query) {
        sections.clear();
        if (query.isEmpty() && selectedButton == null) {
            sections.addAll(allSections);
        } else {
            for (ExploreSection section : allSections) {
                List<ActivityItem> filteredItems = new ArrayList<>();
                for (ActivityItem item : section.getActivities()) {
                    boolean matchesSearch = query.isEmpty() || 
                        item.getTitle().toLowerCase().contains(query.toLowerCase());
                    
                    // Check if the section title matches the selected button text
                    boolean matchesTag = selectedButton == null || 
                        section.getTitle().equals(selectedButton.getText().toString());
                    
                    if (matchesSearch && matchesTag) {
                        filteredItems.add(item);
                    }
                    return json;
                }

                private void parseJSON(String jsonString) throws JSONException {
                    JSONObject rootObject = new JSONObject(jsonString);
                    JSONArray dataArray = rootObject.getJSONArray("data");

                    // Create lists to store all items for different sections
                    List<ItineraryItem> allItems = new ArrayList<>();
                    List<ItineraryItem> popularItems = new ArrayList<>();
                    Map<String, List<ItineraryItem>> continentMap = new HashMap<>();
                    List<ItineraryItem> budgetItems = new ArrayList<>();
                    List<ItineraryItem> midRangeItems = new ArrayList<>();
                    List<ItineraryItem> luxuryItems = new ArrayList<>();

                    // Process all itineraries
                    for (int i = 0; i < dataArray.length(); i++) {
                        JSONObject itineraryObject = dataArray.getJSONObject(i);

                        // Extract data
                        String id = itineraryObject.getString("itinerary_id");
                        String title = itineraryObject.getString("title");
                        String description = itineraryObject.getString("description");
                        double rating = itineraryObject.getDouble("rating");
                        String username = itineraryObject.getJSONObject("user").getString("username");
                        String thumbnail = itineraryObject.getString("thumbnail");
                        String priceRange = itineraryObject.getString("price_rage"); // Note the typo in the JSON field
                        String location = ""; // Location is not provided in the JSON for itineraries

                        // Get tags
                        List<String> tags = new ArrayList<>();
                        JSONArray tagsArray = itineraryObject.getJSONArray("tags");
                        for (int j = 0; j < tagsArray.length(); j++) {
                            tags.add(tagsArray.getString(j));
                        }

                        // Create itinerary item
                        ItineraryItem itineraryItem = new ItineraryItem(id, title, description, rating, username, thumbnail, location, tags, priceRange);
                        allItems.add(itineraryItem);

                        // Add to sections based on criteria
                        if (rating >= 4.5) {
                            popularItems.add(itineraryItem);
                        }

                        // Add to continent sections based on tags
                        for (String tag : tags) {
                            String lowercaseTag = tag.toLowerCase();
                            if (lowercaseTag.contains("asia") || lowercaseTag.equals("japan") ||
                                lowercaseTag.equals("china") || lowercaseTag.equals("india")) {
                                continentMap.computeIfAbsent("Asia", k -> new ArrayList<>()).add(itineraryItem);
                            } else if (lowercaseTag.contains("europe") || lowercaseTag.equals("france") ||
                                       lowercaseTag.equals("italy") || lowercaseTag.equals("spain")) {
                                continentMap.computeIfAbsent("Europe", k -> new ArrayList<>()).add(itineraryItem);
                            } else if (lowercaseTag.contains("north america") || lowercaseTag.equals("usa") ||
                                       lowercaseTag.equals("canada") || lowercaseTag.equals("mexico")) {
                                continentMap.computeIfAbsent("North America", k -> new ArrayList<>()).add(itineraryItem);
                            } else if (lowercaseTag.contains("south america") || lowercaseTag.equals("brazil") ||
                                       lowercaseTag.equals("peru") || lowercaseTag.equals("argentina")) {
                                continentMap.computeIfAbsent("South America", k -> new ArrayList<>()).add(itineraryItem);
                            } else if (lowercaseTag.contains("africa") || lowercaseTag.equals("egypt") ||
                                       lowercaseTag.equals("south africa") || lowercaseTag.equals("morocco")) {
                                continentMap.computeIfAbsent("Africa", k -> new ArrayList<>()).add(itineraryItem);
                            } else if (lowercaseTag.contains("oceania") || lowercaseTag.equals("australia") ||
                                       lowercaseTag.equals("new zealand")) {
                                continentMap.computeIfAbsent("Oceania", k -> new ArrayList<>()).add(itineraryItem);
                            }
                        }

                        // Add to price sections
                        switch (priceRange) {
                            case "$":
                            case "$$":
                                budgetItems.add(itineraryItem);
                                break;
                            case "$$$":
                                midRangeItems.add(itineraryItem);
                                break;
                            case "$$$$":
                            case "$$$$$":
                                luxuryItems.add(itineraryItem);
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

                    for (Map.Entry<String, List<ItineraryItem>> entry : continentMap.entrySet()) {
                        if (!entry.getValue().isEmpty()) {
                            sections.add(new ExploreSection<>(entry.getKey(), entry.getValue()));
                            allSections.add(new ExploreSection<>(entry.getKey(), entry.getValue()));
                        }
                    }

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

                    // Notify adapter
                    sectionsAdapter.notifyDataSetChanged();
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
                                    item.getTitle().toLowerCase().contains(query.toLowerCase());

                                // Check if the section title matches the selected button text
                                boolean matchesTag = selectedButton == null ||
                                    section.getTitle().equals(selectedButton.getText().toString());

                                if (matchesSearch && matchesTag) {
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
                public void onItemClick(ItineraryItem item) {
                    // Navigate to the ItineraryPageActivity with the selected item's ID
                    Intent intent = new Intent(getContext(), ItineraryPageActivity.class);
                    intent.putExtra("itinerary_id", item.getId());
                    startActivity(intent);

                    // Show a toast for debugging
                    Toast.makeText(getContext(), "Clicked: " + item.getTitle(), Toast.LENGTH_SHORT).show();
                }
            }