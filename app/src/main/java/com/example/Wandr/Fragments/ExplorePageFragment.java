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

import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Activities.ActPageActivity;
import com.example.Wandr.Activities.UserActivity;
import com.example.Wandr.Adapters.ExploreSectionsAdapter;
import com.example.Wandr.Adapters.HorizontalItemAdapter;
import com.example.Wandr.Adapters.UserSearchAdapter;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.ExploreSection;
import com.example.Wandr.Models.Filter;
import com.example.Wandr.Models.UserSearchItem;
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
        HorizontalItemAdapter.OnItemClickListener<ActivityItem>,
        UserSearchAdapter.OnUserClickListener {
    
    private RecyclerView rvSections;
    private RecyclerView rvUserSearch;
    private ExploreSectionsAdapter<ActivityItem> sectionsAdapter;
    private UserSearchAdapter userSearchAdapter;
    private List<ExploreSection<ActivityItem>> sections;
    private List<ExploreSection<ActivityItem>> allSections;
    private List<UserSearchItem> userSearchResults;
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
        userSearchResults = new ArrayList<>();

        // Initialize RecyclerViews
        rvSections = view.findViewById(R.id.rvSections);
        rvUserSearch = view.findViewById(R.id.rvUserSearch);
        
        rvSections.setLayoutManager(new LinearLayoutManager(getContext()));
        rvUserSearch.setLayoutManager(new LinearLayoutManager(getContext()));

        // Set up adapters
        sectionsAdapter = new ExploreSectionsAdapter<>(getContext(), sections, this);
        userSearchAdapter = new UserSearchAdapter(getContext(), userSearchResults, this);
        
        rvSections.setAdapter(sectionsAdapter);
        rvUserSearch.setAdapter(userSearchAdapter);

        // Initialize EditText for search
        searchEditText = view.findViewById(R.id.searchEditText);
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No action needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString();
                filterSections(query);
                searchUsers(query);
            }

            @Override
            public void afterTextChanged(Editable s) {
                // No action needed
            }
        });

        // Set up toggle button with custom dropdown
        setupToggleButton(view);

        // Set up filter button
        MaterialButton filterButton = view.findViewById(R.id.filterButton);
        filterButton.setOnClickListener(v -> {
            if (getParentFragment() != null) {
                ExploreFilterFragment filterFragment = new ExploreFilterFragment();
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

        // Load and filter data
        loadDataFromJson();

        // Dynamically add tag buttons based on tags
        LinearLayout tagsContainer = view.findViewById(R.id.tagsLinearLayout);
        addTagButtons(tagsContainer);

        return view;
    }

    private void searchUsers(String query) {
        if (query.isEmpty()) {
            userSearchResults.clear();
            userSearchAdapter.notifyDataSetChanged();
            rvUserSearch.setVisibility(View.GONE);
            rvSections.setVisibility(View.VISIBLE);
            return;
        }

        try {
            String jsonString = loadJSONFromAsset("sample_responses/users.json");
            if (jsonString != null) {
                JSONObject rootObject = new JSONObject(jsonString);
                JSONArray dataArray = rootObject.getJSONArray("data");
                
                List<UserSearchItem> filteredUsers = new ArrayList<>();
                
                for (int i = 0; i < dataArray.length(); i++) {
                    JSONObject userObject = dataArray.getJSONObject(i);
                    String username = userObject.getString("username");
                    
                    if (username.toLowerCase().contains(query.toLowerCase())) {
                        String uuid = userObject.getString("uuid");
                        String profilePicture = userObject.getString("profile_picture");
                        
                        UserSearchItem user = new UserSearchItem(uuid, username, profilePicture);
                        filteredUsers.add(user);
                    }
                }
                
                userSearchResults.clear();
                userSearchResults.addAll(filteredUsers);
                userSearchAdapter.notifyDataSetChanged();
                
                // Show/hide appropriate views
                rvUserSearch.setVisibility(filteredUsers.isEmpty() ? View.GONE : View.VISIBLE);
                rvSections.setVisibility(filteredUsers.isEmpty() ? View.VISIBLE : View.GONE);
                
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onUserClick(UserSearchItem user) {
        Intent intent = new Intent(getContext(), UserActivity.class);
        intent.putExtra("user_id", user.getUuid());
        startActivity(intent);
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
                    filterSections(searchEditText.getText().toString());
                }
            });

            // Add the button to the layout
            container.addView(buttonView);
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
        List<ActivityItem> midRangeItems = new ArrayList<>();
        List<ActivityItem> luxuryItems = new ArrayList<>();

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
            } else if (price < 50) {
                midRangeItems.add(activityItem);
            } else {
                luxuryItems.add(activityItem);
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

    private void filterByTag(String tag) {
        sections.clear();
        if (tag.isEmpty()) {
            sections.addAll(allSections);
        } else {
            for (ExploreSection<ActivityItem> section : allSections) {
                List<ActivityItem> filteredItems = new ArrayList<>();
                for (ActivityItem item : section.getItems()) {
                    // Check if the item has the selected tag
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

    private void filterSections(String query) {
        sections.clear();
        if (query.isEmpty() && selectedButton == null) {
            sections.addAll(allSections);
        } else {
            for (ExploreSection<ActivityItem> section : allSections) {
                List<ActivityItem> filteredItems = new ArrayList<>();
                for (ActivityItem item : section.getItems()) {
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
        MaterialButton toggleButton = view.findViewById(R.id.toggleButton);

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
            toggleButton.setText("Itineraries");
            // Update button style for Itineraries
            toggleButton.setBackgroundColor(getResources().getColor(android.R.color.transparent));
            toggleButton.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(android.R.color.transparent)));
            toggleButton.setTextColor(getResources().getColor(R.color.PrimaryText));
            toggleButton.setTextSize(16);
            toggleButton.setTypeface(toggleButton.getTypeface(), android.graphics.Typeface.BOLD);
            toggleButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(android.R.color.transparent)));
            toggleButton.setStrokeWidth(0);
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
}