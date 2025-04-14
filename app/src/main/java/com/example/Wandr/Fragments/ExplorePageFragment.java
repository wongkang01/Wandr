package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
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
import com.google.android.material.textfield.TextInputLayout;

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
import java.util.Set;
import java.util.HashSet;

import android.animation.ValueAnimator;
import android.animation.LayoutTransition;

public class ExplorePageFragment extends Fragment 
    implements HorizontalItemAdapter.OnItemClickListener<ActivityItem>, 
    FilterBottomSheetFragment.FilterCallback,
    ExploreSectionsAdapter.TagFilterListener {
    
    private RecyclerView rvSections;
    private ExploreSectionsAdapter<ActivityItem> sectionsAdapter;
    private List<ExploreSection<ActivityItem>> sections;
    private List<ExploreSection<ActivityItem>> allSections;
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

        // Add scroll listener for collapsing behavior
        rvSections.addOnScrollListener(new RecyclerView.OnScrollListener() {
            private boolean isVisible = true;
            private static final float HIDE_THRESHOLD = 20;
            private static final float SHOW_THRESHOLD = -20;

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                // Get the first visible item position
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                int firstVisibleItemPosition = layoutManager != null ? 
                    layoutManager.findFirstVisibleItemPosition() : 0;

                if (isVisible && (dy > HIDE_THRESHOLD || firstVisibleItemPosition > 0)) {
                    // Hide the toggle button
                    hideTopBar();
                    isVisible = false;
                } else if (!isVisible && dy < SHOW_THRESHOLD && firstVisibleItemPosition == 0) {
                    // Show the toggle button only when at the top
                    showTopBar();
                    isVisible = true;
                }
            }

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                
                // When scrolling stops, check position to ensure correct state
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                    int firstVisibleItemPosition = layoutManager != null ? 
                        layoutManager.findFirstVisibleItemPosition() : 0;
                    
                    if (firstVisibleItemPosition > 0 && isVisible) {
                        hideTopBar();
                        isVisible = false;
                    } else if (firstVisibleItemPosition == 0 && !isVisible) {
                        showTopBar();
                        isVisible = true;
                    }
                }
            }
        });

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

    private void setupRecyclerView(View view) {
        rvSections = view.findViewById(R.id.rvSections);
        rvSections.setLayoutManager(new LinearLayoutManager(getContext()));
        
        sectionsAdapter = new ExploreSectionsAdapter<>(
            getContext(),
            this, // Pass the fragment as the TagFilterListener
            sections,
            this::onItemClick
        );
        
        rvSections.setAdapter(sectionsAdapter);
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

    private void hideTopBar() {
        View toggleButton = getView().findViewById(R.id.toggleButton);
        View searchBarLayout = getView().findViewById(R.id.searchBarLayout);
        View filterButton = getView().findViewById(R.id.filterButton);
        LinearLayout parentLayout = (LinearLayout) getView().findViewById(R.id.topBarLayout).findViewById(R.id.toggleButton).getParent();

        // Create and configure LayoutTransition
        LayoutTransition transition = new LayoutTransition();
        transition.setDuration(300);
        transition.enableTransitionType(LayoutTransition.CHANGING);
        transition.enableTransitionType(LayoutTransition.APPEARING);
        transition.enableTransitionType(LayoutTransition.DISAPPEARING);
        parentLayout.setLayoutTransition(transition);

        // Ensure search bar is on top
        searchBarLayout.setElevation(4f);
        toggleButton.setElevation(1f);
        filterButton.setElevation(1f);

        // Hide toggle button and filter button
        toggleButton.setVisibility(View.GONE);
        filterButton.setVisibility(View.GONE);

        // Animate search bar weight change
        ValueAnimator weightAnimator = ValueAnimator.ofFloat(2f, 4f);
        weightAnimator.setDuration(300);
        weightAnimator.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        weightAnimator.addUpdateListener(animation -> {
            float weight = (float) animation.getAnimatedValue();
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) searchBarLayout.getLayoutParams();
            params.weight = weight;
            searchBarLayout.setLayoutParams(params);
        });
        weightAnimator.start();

        // Animate search bar corner radius
        ValueAnimator cornerRadiusAnimator = ValueAnimator.ofFloat(24f, 12f);
        cornerRadiusAnimator.setDuration(300);
        cornerRadiusAnimator.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        cornerRadiusAnimator.addUpdateListener(animation -> {
            float radius = (float) animation.getAnimatedValue();
            ((TextInputLayout) searchBarLayout).setBoxCornerRadii(radius, radius, radius, radius);
        });
        cornerRadiusAnimator.start();
    }

    private void showTopBar() {
        View toggleButton = getView().findViewById(R.id.toggleButton);
        View searchBarLayout = getView().findViewById(R.id.searchBarLayout);
        View filterButton = getView().findViewById(R.id.filterButton);
        LinearLayout parentLayout = (LinearLayout) getView().findViewById(R.id.topBarLayout).findViewById(R.id.toggleButton).getParent();

        // Create and configure LayoutTransition
        LayoutTransition transition = new LayoutTransition();
        transition.setDuration(300);
        transition.enableTransitionType(LayoutTransition.CHANGING);
        transition.enableTransitionType(LayoutTransition.APPEARING);
        transition.enableTransitionType(LayoutTransition.DISAPPEARING);
        parentLayout.setLayoutTransition(transition);

        // Keep search bar on top
        searchBarLayout.setElevation(4f);
        toggleButton.setElevation(1f);
        filterButton.setElevation(1f);

        // Show toggle button and filter button
        toggleButton.setVisibility(View.VISIBLE);
        filterButton.setVisibility(View.VISIBLE);

        // Animate search bar weight change back to original
        ValueAnimator weightAnimator = ValueAnimator.ofFloat(4f, 2f);
        weightAnimator.setDuration(300);
        weightAnimator.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        weightAnimator.addUpdateListener(animation -> {
            float weight = (float) animation.getAnimatedValue();
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) searchBarLayout.getLayoutParams();
            params.weight = weight;
            searchBarLayout.setLayoutParams(params);
        });
        weightAnimator.start();

        // Animate search bar corner radius back to original
        ValueAnimator cornerRadiusAnimator = ValueAnimator.ofFloat(12f, 24f);
        cornerRadiusAnimator.setDuration(300);
        cornerRadiusAnimator.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        cornerRadiusAnimator.addUpdateListener(animation -> {
            float radius = (float) animation.getAnimatedValue();
            ((TextInputLayout) searchBarLayout).setBoxCornerRadii(radius, radius, radius, radius);
        });
        cornerRadiusAnimator.start();
    }

    private void setupSearch(View view) {
        searchBarLayout = view.findViewById(R.id.searchBarLayout);
        searchEditText = view.findViewById(R.id.searchEditText);
        
        // Set up modern search bar styling
        searchBarLayout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        searchBarLayout.setBoxCornerRadii(12f, 12f, 12f, 12f);
        searchBarLayout.setHint("Search activities...");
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
                this,
                currentFilter
            );
            bottomSheet.show(getChildFragmentManager(), "FilterBottomSheet");
        });
    }

    @Override
    public void onFilterApplied(Filter filter) {
        currentFilter = filter;
        loadDataFromJson();
    }

    @Override
    public void filterSections(String query) {
        sections.clear();

        if (query.isEmpty()) {
            // Copy all sections using new instances to avoid reference issues
            for (ExploreSection<ActivityItem> section : allSections) {
                sections.add(new ExploreSection<>(section.getTitle(), new ArrayList<>(section.getItems())));
            }
        } else {
            // Search through sections and create new filtered sections
            Set<String> addedItemIds = new HashSet<>();

            for (ExploreSection<ActivityItem> section : allSections) {
                List<ActivityItem> filteredItems = new ArrayList<>();

                for (ActivityItem item : section.getItems()) {
                    boolean matchesSearch = item.getTitle().toLowerCase().contains(query.toLowerCase()) ||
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

    @Override
    public void filterSectionsByTag(String tag) {
        // This method is required by the interface but not used since we removed tags
        // We can keep it empty or implement it if needed in the future
    }
}