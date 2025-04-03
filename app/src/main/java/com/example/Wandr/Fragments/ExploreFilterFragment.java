package com.example.Wandr.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.Wandr.Models.Filter;
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.slider.RangeSlider;

import java.util.List;

public class ExploreFilterFragment extends Fragment {
    private View rootView;
    private RangeSlider priceRangeSlider;
    private TextView priceRangeText;
    private MaterialButton ratingAny, rating35, rating40, rating45;
    private MaterialButton hoursAny, hoursOpenNow, hoursCustom;
    private MaterialButton applyButton;
    private View toolbar;

    // Filter state
    private Filter currentFilter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                           Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_explore_filter, container, false);
        
        // Initialize filter
        currentFilter = new Filter();
        
        // Initialize views
        toolbar = rootView.findViewById(R.id.toolbar);
        priceRangeSlider = rootView.findViewById(R.id.priceRangeSlider);
        priceRangeText = rootView.findViewById(R.id.priceRangeText);
        
        // Initialize rating buttons
        ratingAny = rootView.findViewById(R.id.ratingAny);
        rating35 = rootView.findViewById(R.id.rating35);
        rating40 = rootView.findViewById(R.id.rating40);
        rating45 = rootView.findViewById(R.id.rating45);
        
        // Initialize hours buttons
        hoursAny = rootView.findViewById(R.id.hoursAny);
        hoursOpenNow = rootView.findViewById(R.id.hoursOpenNow);
        hoursCustom = rootView.findViewById(R.id.hoursCustom);
        
        applyButton = rootView.findViewById(R.id.applyButton);
        
        // Set up toolbar click listener for back navigation
        toolbar.setOnClickListener(v -> navigateBack());
        
        // Set up price range slider
        setupPriceRangeSlider();
        
        // Set up filter buttons
        setupRatingButtons();
        setupHoursButtons();
        
        // Set up apply button
        setupApplyButton();
        
        // Restore previous filter state if exists
        if (getArguments() != null) {
            restoreFilterState(Filter.fromBundle(getArguments()));
        }
        
        return rootView;
    }
    
    private void setupPriceRangeSlider() {
        // Initialize the slider with default values
        priceRangeSlider.setValues(0f, 1000f);
        
        // Set initial filter values
        currentFilter.setMinPrice(0f);
        currentFilter.setMaxPrice(1000f);
        
        priceRangeSlider.addOnChangeListener((slider, value, fromUser) -> {
            try {
                List<Float> values = slider.getValues();
                if (values != null && values.size() >= 2) {
                    float minPrice = values.get(0);
                    float maxPrice = values.get(1);
                    
                    // Ensure min price is not greater than max price
                    if (minPrice <= maxPrice) {
                        currentFilter.setMinPrice(minPrice);
                        currentFilter.setMaxPrice(maxPrice);
                        updatePriceRangeText();
                    }
                }
            } catch (Exception e) {
                // If there's any error, reset to default values
                slider.setValues(0f, 1000f);
                currentFilter.setMinPrice(0f);
                currentFilter.setMaxPrice(1000f);
                updatePriceRangeText();
            }
        });
        
        // Initialize price range text
        updatePriceRangeText();
    }
    
    private void updatePriceRangeText() {
        priceRangeText.setText(String.format("$%.0f - $%.0f", currentFilter.getMinPrice(), currentFilter.getMaxPrice()));
    }
    
    private void setupRatingButtons() {
        MaterialButton[] ratingButtons = {ratingAny, rating35, rating40, rating45};
        
        for (MaterialButton button : ratingButtons) {
            button.setOnClickListener(v -> {
                // Reset all buttons
                for (MaterialButton b : ratingButtons) {
                    resetButtonStyle(b);
                }
                
                // Handle selection
                if (button == ratingAny) {
                    currentFilter.setMinRating(0);
                } else if (button == rating35) {
                    currentFilter.setMinRating(3.5f);
                    setSelectedButtonStyle(button);
                } else if (button == rating40) {
                    currentFilter.setMinRating(4.0f);
                    setSelectedButtonStyle(button);
                } else if (button == rating45) {
                    currentFilter.setMinRating(4.5f);
                    setSelectedButtonStyle(button);
                }
            });
        }
    }
    
    private void setupHoursButtons() {
        MaterialButton[] hoursButtons = {hoursAny, hoursOpenNow, hoursCustom};
        
        for (MaterialButton button : hoursButtons) {
            button.setOnClickListener(v -> {
                // Reset all buttons
                for (MaterialButton b : hoursButtons) {
                    resetButtonStyle(b);
                }
                
                // Handle selection
                if (button != hoursAny) {
                    setSelectedButtonStyle(button);
                }
                currentFilter.setHours(button.getText().toString());
            });
        }
    }
    
    private void resetButtonStyle(MaterialButton button) {
        button.setBackgroundColor(getResources().getColor(R.color.White));
        button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
        button.setTextColor(getResources().getColor(R.color.SecondaryText));
    }
    
    private void setSelectedButtonStyle(MaterialButton button) {
        button.setBackgroundColor(getResources().getColor(R.color.SecondaryBlue));
        button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
        button.setTextColor(getResources().getColor(R.color.PrimaryBlue));
    }
    
    private void restoreFilterState(Filter filter) {
        // Restore price range
        priceRangeSlider.setValues(filter.getMinPrice(), filter.getMaxPrice());
        
        // Restore rating
        if (filter.getMinRating() == 3.5f) {
            setSelectedButtonStyle(rating35);
        } else if (filter.getMinRating() == 4.0f) {
            setSelectedButtonStyle(rating40);
        } else if (filter.getMinRating() == 4.5f) {
            setSelectedButtonStyle(rating45);
        }
        
        // Restore hours
        String hours = filter.getHours();
        if (hours.equals("Open now")) {
            setSelectedButtonStyle(hoursOpenNow);
        } else if (hours.equals("Custom")) {
            setSelectedButtonStyle(hoursCustom);
        }
    }
    
    private void setupApplyButton() {
        applyButton.setOnClickListener(v -> {
            if (getParentFragment() != null) {
                ExplorePageFragment exploreFragment = new ExplorePageFragment();
                exploreFragment.setArguments(currentFilter.toBundle());
                
                FragmentTransaction transaction = getParentFragment().getChildFragmentManager().beginTransaction();
                transaction.replace(R.id.explore_container, exploreFragment);
                transaction.commit();
            }
        });
    }
    
    private void navigateBack() {
        if (getParentFragment() != null) {
            FragmentTransaction transaction = getParentFragment().getChildFragmentManager().beginTransaction();
            transaction.replace(R.id.explore_container, new ExplorePageFragment());
            transaction.commit();
        }
    }
} 