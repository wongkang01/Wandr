package com.example.Wandr.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.Wandr.Models.Filter;
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.slider.RangeSlider;

import java.util.List;

public class ExploreFilterFragment extends Fragment {
    private View rootView;
    private RangeSlider priceRangeSlider;
    private TextView tvMinPrice, tvMaxPrice;
    private MaterialButton ratingAny, rating35, rating40, rating45;
    private MaterialButton sortPriceHighToLow, sortPriceLowToHigh, sortRatingHighToLow, sortRatingLowToHigh;
    private MaterialButton applyButton;
    private View toolbar;
    private ImageButton backButton;
    private Filter currentFilter;
    private FilterCallback filterCallback;
    private boolean isItineraryFilter = false;
    private MaterialButton selectedRatingButton;
    private MaterialButton selectedSortButton;

    public interface FilterCallback {
        void onFilterApplied(Filter filter);
    }

    public static ExploreFilterFragment newInstance(FilterCallback callback, Filter initialFilter, boolean isItinerary) {
        ExploreFilterFragment fragment = new ExploreFilterFragment();
        fragment.filterCallback = callback;
        Bundle args = new Bundle();
        if (initialFilter != null) {
            args.putAll(initialFilter.toBundle());
        }
        args.putBoolean("isItineraryFilter", isItinerary);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_explore_filter, container, false);

        // Check if this is an itinerary filter from arguments
        Bundle args = getArguments();
        if (args != null) {
            isItineraryFilter = args.getBoolean("isItineraryFilter", false);
            currentFilter = Filter.fromBundle(args);
        } else {
            currentFilter = new Filter();
        }

        // Initialize views
        toolbar = rootView.findViewById(R.id.toolbar);
        backButton = toolbar.findViewById(R.id.backButton);
        priceRangeSlider = rootView.findViewById(R.id.priceRangeSlider);
        tvMinPrice = rootView.findViewById(R.id.tvMinPrice);
        tvMaxPrice = rootView.findViewById(R.id.tvMaxPrice);

        // Set up UI components
        setupToolbar();
        setupPriceRangeSlider();
        setupRatingButtons();
        setupSortingButtons();
        setupApplyButton();

        // Restore UI state from filter
        restoreFilterState(currentFilter);

        return rootView;
    }

    private void setupToolbar() {
        if (backButton != null) {
            backButton.setOnClickListener(v -> {
                if (getParentFragmentManager() != null) {
                    getParentFragmentManager().popBackStack();
                }
            });
        }
    }

    private void setupPriceRangeSlider() {
        // Set default values
        priceRangeSlider.setValueFrom(0);
        priceRangeSlider.setValueTo(100000);
        priceRangeSlider.setStepSize(10);
        priceRangeSlider.setValues(currentFilter.getMinPrice(), currentFilter.getMaxPrice());
        updatePriceText();

        priceRangeSlider.addOnChangeListener((slider, value, fromUser) -> {
            updatePriceText();
        });
    }

    private void updatePriceText() {
        List<Float> values = priceRangeSlider.getValues();
        float minPrice = values.get(0);
        float maxPrice = values.get(1);

        tvMinPrice.setText(String.format("$%.0f", minPrice));
        tvMaxPrice.setText(String.format("$%.0f", maxPrice));
    }

    private void setupRatingButtons() {
        ratingAny = rootView.findViewById(R.id.ratingAny);
        rating35 = rootView.findViewById(R.id.rating35);
        rating40 = rootView.findViewById(R.id.rating40);
        rating45 = rootView.findViewById(R.id.rating45);

        // Set default state
        resetRatingButtons();
        selectedRatingButton = ratingAny;
        setSelectedButtonStyle(ratingAny);
        currentFilter.setMinRating(0);

        ratingAny.setOnClickListener(v -> {
            resetRatingButtons();
            selectedRatingButton = ratingAny;
            setSelectedButtonStyle(ratingAny);
            currentFilter.setMinRating(0);
        });

        rating35.setOnClickListener(v -> {
            resetRatingButtons();
            selectedRatingButton = rating35;
            setSelectedButtonStyle(rating35);
            currentFilter.setMinRating(3.5f);
        });

        rating40.setOnClickListener(v -> {
            resetRatingButtons();
            selectedRatingButton = rating40;
            setSelectedButtonStyle(rating40);
            currentFilter.setMinRating(4.0f);
        });

        rating45.setOnClickListener(v -> {
            resetRatingButtons();
            selectedRatingButton = rating45;
            setSelectedButtonStyle(rating45);
            currentFilter.setMinRating(4.5f);
        });
    }

    private void resetRatingButtons() {
        resetButtonStyle(ratingAny);
        resetButtonStyle(rating35);
        resetButtonStyle(rating40);
        resetButtonStyle(rating45);
    }

    private void resetButtonStyle(MaterialButton button) {
        if (button != null) {
            button.setBackgroundColor(getResources().getColor(R.color.White));
            button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
            button.setTextColor(getResources().getColor(R.color.SecondaryText));
            button.setStrokeWidth(2);
        }
    }

    private void setSelectedButtonStyle(MaterialButton button) {
        if (button != null) {
            button.setBackgroundColor(getResources().getColor(R.color.SecondaryBlue));
            button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
            button.setTextColor(getResources().getColor(R.color.PrimaryBlue));
            button.setStrokeWidth(2);
        }
    }

    private void setupSortingButtons() {
        sortPriceHighToLow = rootView.findViewById(R.id.sortPriceHighToLow);
        sortPriceLowToHigh = rootView.findViewById(R.id.sortPriceLowToHigh);
        sortRatingHighToLow = rootView.findViewById(R.id.sortRatingHighToLow);
        sortRatingLowToHigh = rootView.findViewById(R.id.sortRatingLowToHigh);

        // Set default state
        resetSortingButtons();
        selectedSortButton = sortPriceHighToLow;
        setSelectedButtonStyle(sortPriceHighToLow);
        currentFilter.setSortBy(Filter.SortBy.PRICE_HIGH);

        sortPriceHighToLow.setOnClickListener(v -> {
            resetSortingButtons();
            selectedSortButton = sortPriceHighToLow;
            setSelectedButtonStyle(sortPriceHighToLow);
            currentFilter.setSortBy(Filter.SortBy.PRICE_HIGH);
        });

        sortPriceLowToHigh.setOnClickListener(v -> {
            resetSortingButtons();
            selectedSortButton = sortPriceLowToHigh;
            setSelectedButtonStyle(sortPriceLowToHigh);
            currentFilter.setSortBy(Filter.SortBy.PRICE_LOW);
        });

        sortRatingHighToLow.setOnClickListener(v -> {
            resetSortingButtons();
            selectedSortButton = sortRatingHighToLow;
            setSelectedButtonStyle(sortRatingHighToLow);
            currentFilter.setSortBy(Filter.SortBy.RATING_HIGH);
        });

        sortRatingLowToHigh.setOnClickListener(v -> {
            resetSortingButtons();
            selectedSortButton = sortRatingLowToHigh;
            setSelectedButtonStyle(sortRatingLowToHigh);
            currentFilter.setSortBy(Filter.SortBy.RATING_LOW);
        });
    }

    private void resetSortingButtons() {
        resetButtonStyle(sortPriceHighToLow);
        resetButtonStyle(sortPriceLowToHigh);
        resetButtonStyle(sortRatingHighToLow);
        resetButtonStyle(sortRatingLowToHigh);
    }

    private void setupApplyButton() {
        applyButton = rootView.findViewById(R.id.applyButton);
        applyButton.setOnClickListener(v -> {
            // Update filter with current values
            List<Float> values = priceRangeSlider.getValues();
            currentFilter.setMinPrice(values.get(0));
            currentFilter.setMaxPrice(values.get(1));

            // Rating is already updated in the button click handlers

            // Notify callback with updated filter
            if (filterCallback != null) {
                filterCallback.onFilterApplied(currentFilter);
            }

            // Go back to previous fragment
            if (getParentFragmentManager() != null) {
                getParentFragmentManager().popBackStack();
            }
        });
    }

    private void restoreFilterState(Filter filter) {
        // Restore price range
        priceRangeSlider.setValues(filter.getMinPrice(), filter.getMaxPrice());
        updatePriceText();

        // Restore rating selection
        float minRating = filter.getMinRating();
        resetRatingButtons();
        if (minRating == 0) {
            selectedRatingButton = ratingAny;
            setSelectedButtonStyle(ratingAny);
        } else if (minRating == 3.5f) {
            selectedRatingButton = rating35;
            setSelectedButtonStyle(rating35);
        } else if (minRating == 4.0f) {
            selectedRatingButton = rating40;
            setSelectedButtonStyle(rating40);
        } else if (minRating == 4.5f) {
            selectedRatingButton = rating45;
            setSelectedButtonStyle(rating45);
        }

        // Restore sorting selection
        resetSortingButtons();
        switch (filter.getSortBy()) {
            case PRICE_HIGH:
                selectedSortButton = sortPriceHighToLow;
                setSelectedButtonStyle(sortPriceHighToLow);
                break;
            case PRICE_LOW:
                selectedSortButton = sortPriceLowToHigh;
                setSelectedButtonStyle(sortPriceLowToHigh);
                break;
            case RATING_HIGH:
                selectedSortButton = sortRatingHighToLow;
                setSelectedButtonStyle(sortRatingHighToLow);
                break;
            case RATING_LOW:
                selectedSortButton = sortRatingLowToHigh;
                setSelectedButtonStyle(sortRatingLowToHigh);
                break;
        }
    }
}