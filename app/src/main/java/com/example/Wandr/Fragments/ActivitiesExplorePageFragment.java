package com.example.Wandr.Fragments;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Adapters.ExploreSectionsAdapter;
import com.example.Wandr.Adapters.HorizontalItemAdapter;
import com.example.Wandr.Models.ExploreSection;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class ActivitiesExplorePageFragment extends Fragment implements HorizontalItemAdapter.OnItemClickListener<ActivityItem> {
    private RecyclerView rvSections;
    private ExploreSectionsAdapter<ActivityItem> sectionsAdapter;
    private final List<ExploreSection<ActivityItem>> sections = new ArrayList<>();
    private MaterialButton selectedButton;
    private EditText searchEditText;
    private TextInputLayout searchBarLayout;
    private List<ExploreSection<ActivityItem>> allSections = new ArrayList<>();
    private LinearLayoutManager horizontalLayoutManager;
    private GridLayoutManager gridLayoutManager;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore_page, container, false);

        // Initialize RecyclerView with horizontal layout by default
        rvSections = view.findViewById(R.id.rvSections);
        horizontalLayoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        gridLayoutManager = new GridLayoutManager(getContext(), 2);
        rvSections.setLayoutManager(horizontalLayoutManager);
        
        // Set up adapter
        sectionsAdapter = new ExploreSectionsAdapter<ActivityItem>(getContext(), sections, this);
        rvSections.setAdapter(sectionsAdapter);

        // Setup search bar
        searchBarLayout = view.findViewById(R.id.searchBarLayout);
        searchEditText = view.findViewById(R.id.searchEditText);
        setupSearchBar();

        // Setup sections
        setupSections();

        // Setup tag buttons
        setupTagButtons(view.findViewById(R.id.tagsLinearLayout));

        return view;
    }

    private void setupSearchBar() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterSections(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterSections(String query) {
        sections.clear();

        // Use horizontal layout ONLY when there's no search and no selected tag
        if (query.isEmpty() && selectedButton == null) {
            sections.addAll(allSections);
            rvSections.setLayoutManager(horizontalLayoutManager);
            sectionsAdapter.notifyDataSetChanged();
            return;
        }

        // Use grid layout for all other cases (search or tag selection)
        gridLayoutManager = new GridLayoutManager(getContext(), 2);
        gridLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        rvSections.setLayoutManager(gridLayoutManager);

        // Filter based on search query and selected tag
        for (ExploreSection<ActivityItem> section : allSections) {
            List<ActivityItem> filteredItems = new ArrayList<>();
            for (ActivityItem item : section.getItems()) {
                boolean matchesSearch = query.isEmpty() ||
                        item.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                        item.getDescription().toLowerCase().contains(query.toLowerCase()) ||
                        item.getLocation().toLowerCase().contains(query.toLowerCase());
                boolean matchesTag = selectedButton == null ||
                        item.getTags().contains(selectedButton.getText().toString());

                if (matchesSearch && matchesTag) {
                    filteredItems.add(item);
                }
            }
            if (!filteredItems.isEmpty()) {
                // Always maintain the original section title
                sections.add(new ExploreSection<>(section.getTitle(), filteredItems));
            }
        }
        sectionsAdapter.notifyDataSetChanged();
    }

    private void setupSections() {
        allSections.add(new ExploreSection<ActivityItem>("Popular", new ArrayList<ActivityItem>()));
        allSections.add(new ExploreSection<ActivityItem>("Food & Drinks", new ArrayList<ActivityItem>()));
        allSections.add(new ExploreSection<ActivityItem>("Attractions", new ArrayList<ActivityItem>()));
        allSections.add(new ExploreSection<ActivityItem>("Museums", new ArrayList<ActivityItem>()));
        allSections.add(new ExploreSection<ActivityItem>("Shopping", new ArrayList<ActivityItem>()));
        allSections.add(new ExploreSection<ActivityItem>("Green", new ArrayList<ActivityItem>()));
        
        sections.addAll(allSections);
        sectionsAdapter.notifyDataSetChanged();
    }

    private void setupTagButtons(LinearLayout tagsContainer) {
        String[] tags = {"Popular", "Food & Drinks", "Attractions", "Museums", "Shopping", "Green"};
        
        for (String tag : tags) {
            MaterialButton button = new MaterialButton(getContext());
            button.setText(tag);
            button.setClickable(true);
            button.setFocusable(true);
            button.setBackgroundColor(getResources().getColor(R.color.White));
            button.setStrokeColor(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#E0E0E0")));
            button.setStrokeWidth(1);
            button.setTextColor(getResources().getColor(R.color.SecondaryText));
            
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 16, 0);
            button.setLayoutParams(params);
            
            button.setOnClickListener(v -> {
                if (selectedButton != null && selectedButton == button) {
                    // If clicking the same button, deselect it
                    selectedButton.setBackgroundColor(getResources().getColor(R.color.White));
                    selectedButton.setTextColor(getResources().getColor(R.color.SecondaryText));
                    selectedButton = null;
                } else {
                    // If clicking a different button, update selection
                    if (selectedButton != null) {
                        selectedButton.setBackgroundColor(getResources().getColor(R.color.White));
                        selectedButton.setTextColor(getResources().getColor(R.color.SecondaryText));
                    }
                    selectedButton = button;
                    button.setBackgroundColor(getResources().getColor(R.color.PrimaryBlue));
                    button.setTextColor(getResources().getColor(R.color.White));
                }
                filterSections(searchEditText.getText().toString());
            });
            
            tagsContainer.addView(button);
        }
    }

    @Override
    public void onItemClick(ActivityItem item) {
        // Handle item click
        // TODO: Implement navigation to activity details
    }
} 