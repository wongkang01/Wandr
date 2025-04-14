package com.example.Wandr.Fragments;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Adapters.ExploreSectionsAdapter;
import com.example.Wandr.Adapters.HorizontalItemAdapter;
import com.example.Wandr.Models.ExploreSection;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.Filter;
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ActivitiesExplorePageFragment extends Fragment 
    implements HorizontalItemAdapter.OnItemClickListener<ActivityItem>, 
    FilterBottomSheetFragment.FilterCallback,
    ExploreSectionsAdapter.TagFilterListener {
    private RecyclerView rvSections;
    private ExploreSectionsAdapter<ActivityItem> sectionsAdapter;
    private final List<ExploreSection<ActivityItem>> sections = new ArrayList<>();
    private MaterialButton selectedButton;
    private Filter currentFilter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore_page, container, false);

        // Initialize RecyclerView
        rvSections = view.findViewById(R.id.rvSections);
        rvSections.setLayoutManager(new LinearLayoutManager(getContext()));
        
        // Set up adapter
        setupRecyclerView();

        // Setup tag buttons
        setupTagButtons(view.findViewById(R.id.tagsLinearLayout));

        return view;
    }

    private void setupRecyclerView() {
        rvSections = getView().findViewById(R.id.rvSections);
        rvSections.setLayoutManager(new LinearLayoutManager(getContext()));
        
        sectionsAdapter = new ExploreSectionsAdapter<>(
            getContext(),
            this, // Pass the fragment as the TagFilterListener
            sections,
            this::onItemClick
        );
        
        rvSections.setAdapter(sectionsAdapter);
    }

    private void setupSections() {
        sections.add(new ExploreSection<ActivityItem>("Popular", new ArrayList<ActivityItem>()));
        sections.add(new ExploreSection<ActivityItem>("Food & Drinks", new ArrayList<ActivityItem>()));
        sections.add(new ExploreSection<ActivityItem>("Attractions", new ArrayList<ActivityItem>()));
        sections.add(new ExploreSection<ActivityItem>("Museums", new ArrayList<ActivityItem>()));
        sections.add(new ExploreSection<ActivityItem>("Shopping", new ArrayList<ActivityItem>()));
        sections.add(new ExploreSection<ActivityItem>("Green", new ArrayList<ActivityItem>()));
        
        sectionsAdapter.notifyDataSetChanged();
    }

    @Override
    public void onItemClick(ActivityItem item) {
        // Handle item click
        // TODO: Implement navigation to activity details
    }

    private void setupTagButtons(LinearLayout container) {
        container.removeAllViews(); // Clear existing buttons

        List<String> predefinedTags = new ArrayList<>();
        predefinedTags.add("Popular");
        predefinedTags.add("Food & Drinks");
        predefinedTags.add("Attractions");
        predefinedTags.add("Museums");
        predefinedTags.add("Shopping");
        predefinedTags.add("Green");
        predefinedTags.add("America");
        predefinedTags.add("Asia");
        predefinedTags.add("Australia");
        predefinedTags.add("Europe");
        predefinedTags.add("Antarctica");
        predefinedTags.add("Africa");

        for (String tag : predefinedTags) {
            View buttonView = getLayoutInflater().inflate(R.layout.item_tag_button, container, false);
            MaterialButton button = buttonView.findViewById(R.id.tagButton);
            button.setText(tag);

            button.setOnClickListener(v -> {
                if (selectedButton != null && selectedButton != button) {
                    resetButtonStyle(selectedButton);
                }

                if (selectedButton == button) {
                    resetButtonStyle(button);
                    selectedButton = null;
                    sectionsAdapter.setFilterSelected(false);
                    filterSections("");
                } else {
                    setSelectedButtonStyle(button);
                    selectedButton = button;
                    sectionsAdapter.setFilterSelected(true);
                    filterSectionsByTag(tag);
                }
            });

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

    @Override
    public void filterSections(String query) {
        sections.clear();

        if (query.isEmpty() && selectedButton == null) {
            // Copy all sections using new instances to avoid reference issues
            for (ExploreSection<ActivityItem> section : sections) {
                sections.add(new ExploreSection<>(section.getTitle(), new ArrayList<>(section.getItems())));
            }
            sectionsAdapter.setFilterSelected(false);
        } else {
            // Search through sections and create new filtered sections
            Set<String> addedItemIds = new HashSet<>();

            for (ExploreSection<ActivityItem> section : sections) {
                List<ActivityItem> filteredItems = new ArrayList<>();

                for (ActivityItem item : section.getItems()) {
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

    @Override
    public void filterSectionsByTag(String tag) {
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
            for (ExploreSection<ActivityItem> section : sections) {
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

            for (ExploreSection<ActivityItem> section : sections) {
                List<ActivityItem> filteredItems = new ArrayList<>();

                for (ActivityItem item : section.getItems()) {
                    if (item.getTags().contains(tag) && processedIds.add(item.getId())) {
                        filteredItems.add(item);
                    }
                }

                if (!filteredItems.isEmpty()) {
                    // Create a new section to avoid references to sections
                    sections.add(new ExploreSection<>(section.getTitle(), filteredItems));
                }
            }
        }

        sectionsAdapter.notifyDataSetChanged();
    }

    @Override
    public void onFilterApplied(Filter filter) {
        currentFilter = filter;
        // TODO: Apply the filter to the sections
        // For now, just update the adapter
        sectionsAdapter.notifyDataSetChanged();
    }
} 