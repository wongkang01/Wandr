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
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class ActivitiesExplorePageFragment extends Fragment implements HorizontalItemAdapter.OnItemClickListener<ActivityItem> {
    private RecyclerView rvSections;
    private ExploreSectionsAdapter<ActivityItem> sectionsAdapter;
    private final List<ExploreSection<ActivityItem>> sections = new ArrayList<>();
    private MaterialButton selectedButton;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore_page, container, false);

        // Initialize RecyclerView
        rvSections = view.findViewById(R.id.rvSections);
        rvSections.setLayoutManager(new LinearLayoutManager(getContext()));
        
        // Set up adapter
        sectionsAdapter = new ExploreSectionsAdapter<ActivityItem>(getContext(), sections, this);
        rvSections.setAdapter(sectionsAdapter);

        // Setup sections
        setupSections();

        // Setup tag buttons
        setupTagButtons(view.findViewById(R.id.tagsLinearLayout));

        return view;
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

    private void filterSectionsByTag(String tag) {
        // Implementation for filtering sections by tag
        sectionsAdapter.notifyDataSetChanged();
    }

    private void filterSections(String query) {
        // Implementation for filtering sections by search query
        sectionsAdapter.notifyDataSetChanged();
    }
} 