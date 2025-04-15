package com.example.Wandr.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.Wandr.Models.Filter;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.slider.RangeSlider;
import com.example.Wandr.R;
import java.util.List;

public class FilterBottomSheetFragment extends BottomSheetDialogFragment {
    private Filter currentFilter;
    private FilterCallback filterCallback;
    private RangeSlider priceRangeSlider;
    private TextView tvMinPrice, tvMaxPrice;
    private MaterialButton ratingAny, rating35, rating40, rating45;
    private MaterialButton sortPriceHighToLow, sortPriceLowToHigh;
    private MaterialButton sortRatingHighToLow, sortRatingLowToHigh;
    private MaterialButton btnReset, btnApply;
    private MaterialButton selectedRatingButton;
    private MaterialButton selectedSortButton;

    public interface FilterCallback {
        void onFilterApplied(Filter filter);
    }

    public static FilterBottomSheetFragment newInstance(FilterCallback callback, Filter initialFilter) {
        FilterBottomSheetFragment fragment = new FilterBottomSheetFragment();
        fragment.filterCallback = callback;
        Bundle args = new Bundle();
        if (initialFilter != null) {
            args.putAll(initialFilter.toBundle());
        }
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.CustomBottomSheetDialog);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_filter, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize filter first
        if (savedInstanceState != null) {
            currentFilter = (Filter) savedInstanceState.getSerializable("filter");
        } else if (getArguments() != null) {
            currentFilter = Filter.fromBundle(getArguments());
        } else {
            currentFilter = null;
        }

        // Initialize views
        initializeViews(view);

        // Set up price range slider
        setupPriceRangeSlider();

        // Set up rating buttons
        setupRatingButtons();

        // Set up sorting buttons
        setupSortingButtons();

        // Set up action buttons
        setupActionButtons();

        // Update UI with current filter values
        if (currentFilter != null) {
            restoreFilterState(currentFilter);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Clear references to views to prevent memory leaks
        priceRangeSlider = null;
        tvMinPrice = null;
        tvMaxPrice = null;
        ratingAny = null;
        rating35 = null;
        rating40 = null;
        rating45 = null;
        sortPriceHighToLow = null;
        sortPriceLowToHigh = null;
        sortRatingHighToLow = null;
        sortRatingLowToHigh = null;
        btnReset = null;
        btnApply = null;
        selectedRatingButton = null;
        selectedSortButton = null;
    }

    private void initializeViews(View view) {
        priceRangeSlider = view.findViewById(R.id.rangeSliderPrice);
        tvMinPrice = view.findViewById(R.id.tvMinPrice);
        tvMaxPrice = view.findViewById(R.id.tvMaxPrice);
        ratingAny = view.findViewById(R.id.ratingAny);
        rating35 = view.findViewById(R.id.rating35);
        rating40 = view.findViewById(R.id.rating40);
        rating45 = view.findViewById(R.id.rating45);
        sortPriceHighToLow = view.findViewById(R.id.sortPriceHighToLow);
        sortPriceLowToHigh = view.findViewById(R.id.sortPriceLowToHigh);
        sortRatingHighToLow = view.findViewById(R.id.sortRatingHighToLow);
        sortRatingLowToHigh = view.findViewById(R.id.sortRatingLowToHigh);
        btnReset = view.findViewById(R.id.btnReset);
        btnApply = view.findViewById(R.id.btnApply);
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
        // Reset all rating buttons to default state
        resetRatingButtons();
        
        // If filter is null or no rating filter, set Any as default
        if (currentFilter == null || currentFilter.getMinRating() == 0) {
            selectedRatingButton = ratingAny;
            setSelectedButtonStyle(ratingAny);
            if (currentFilter == null) {
                currentFilter = new Filter();
            }
        } else {
            // Restore the previous rating selection
            switch ((int) (currentFilter.getMinRating() * 10)) {
                case 35:
                    selectedRatingButton = rating35;
                    setSelectedButtonStyle(rating35);
                    break;
                case 40:
                    selectedRatingButton = rating40;
                    setSelectedButtonStyle(rating40);
                    break;
                case 45:
                    selectedRatingButton = rating45;
                    setSelectedButtonStyle(rating45);
                    break;
                default:
                    selectedRatingButton = ratingAny;
                    setSelectedButtonStyle(ratingAny);
                    break;
            }
        }

        ratingAny.setOnClickListener(v -> {
            if (selectedRatingButton == ratingAny) {
                // If clicking the already selected button, deselect it
                resetRatingButtons();
                selectedRatingButton = null;
                currentFilter.setMinRating(0);
            } else {
                resetRatingButtons();
                selectedRatingButton = ratingAny;
                setSelectedButtonStyle(ratingAny);
                currentFilter.setMinRating(0);
            }
        });

        rating35.setOnClickListener(v -> {
            if (selectedRatingButton == rating35) {
                // If clicking the already selected button, deselect it
                resetRatingButtons();
                selectedRatingButton = null;
                currentFilter.setMinRating(0);
            } else {
                resetRatingButtons();
                selectedRatingButton = rating35;
                setSelectedButtonStyle(rating35);
                currentFilter.setMinRating(3.5f);
            }
        });

        rating40.setOnClickListener(v -> {
            if (selectedRatingButton == rating40) {
                // If clicking the already selected button, deselect it
                resetRatingButtons();
                selectedRatingButton = null;
                currentFilter.setMinRating(0);
            } else {
                resetRatingButtons();
                selectedRatingButton = rating40;
                setSelectedButtonStyle(rating40);
                currentFilter.setMinRating(4.0f);
            }
        });

        rating45.setOnClickListener(v -> {
            if (selectedRatingButton == rating45) {
                // If clicking the already selected button, deselect it
                resetRatingButtons();
                selectedRatingButton = null;
                currentFilter.setMinRating(0);
            } else {
                resetRatingButtons();
                selectedRatingButton = rating45;
                setSelectedButtonStyle(rating45);
                currentFilter.setMinRating(4.5f);
            }
        });
    }

    private void setupSortingButtons() {
        // Reset all sorting buttons to default state
        resetSortingButtons();
        
        // If filter is null or no sort preference, set to none
        if (currentFilter == null || currentFilter.getSortBy() == Filter.SortBy.NONE) {
            selectedSortButton = null;
            if (currentFilter == null) {
                currentFilter = new Filter();
                currentFilter.setSortBy(Filter.SortBy.NONE);  // Explicitly set to NONE
            }
        } else {
            // Restore the previous sort selection
            switch (currentFilter.getSortBy()) {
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
                case NONE:
                    selectedSortButton = null;
                    break;
            }
        }

        sortPriceHighToLow.setOnClickListener(v -> {
            if (selectedSortButton == sortPriceHighToLow) {
                // If clicking the already selected button, deselect it
                resetSortingButtons();
                selectedSortButton = null;
                currentFilter.setSortBy(Filter.SortBy.NONE);
            } else {
                resetSortingButtons();
                selectedSortButton = sortPriceHighToLow;
                setSelectedButtonStyle(sortPriceHighToLow);
                currentFilter.setSortBy(Filter.SortBy.PRICE_HIGH);
            }
        });

        sortPriceLowToHigh.setOnClickListener(v -> {
            if (selectedSortButton == sortPriceLowToHigh) {
                // If clicking the already selected button, deselect it
                resetSortingButtons();
                selectedSortButton = null;
                currentFilter.setSortBy(Filter.SortBy.NONE);
            } else {
                resetSortingButtons();
                selectedSortButton = sortPriceLowToHigh;
                setSelectedButtonStyle(sortPriceLowToHigh);
                currentFilter.setSortBy(Filter.SortBy.PRICE_LOW);
            }
        });

        sortRatingHighToLow.setOnClickListener(v -> {
            if (selectedSortButton == sortRatingHighToLow) {
                // If clicking the already selected button, deselect it
                resetSortingButtons();
                selectedSortButton = null;
                currentFilter.setSortBy(Filter.SortBy.NONE);
            } else {
                resetSortingButtons();
                selectedSortButton = sortRatingHighToLow;
                setSelectedButtonStyle(sortRatingHighToLow);
                currentFilter.setSortBy(Filter.SortBy.RATING_HIGH);
            }
        });

        sortRatingLowToHigh.setOnClickListener(v -> {
            if (selectedSortButton == sortRatingLowToHigh) {
                // If clicking the already selected button, deselect it
                resetSortingButtons();
                selectedSortButton = null;
                currentFilter.setSortBy(Filter.SortBy.NONE);
            } else {
                resetSortingButtons();
                selectedSortButton = sortRatingLowToHigh;
                setSelectedButtonStyle(sortRatingLowToHigh);
                currentFilter.setSortBy(Filter.SortBy.RATING_LOW);
            }
        });
    }

    private void resetRatingButtons() {
        resetButtonStyle(ratingAny);
        resetButtonStyle(rating35);
        resetButtonStyle(rating40);
        resetButtonStyle(rating45);
    }

    private void resetSortingButtons() {
        resetButtonStyle(sortPriceHighToLow);
        resetButtonStyle(sortPriceLowToHigh);
        resetButtonStyle(sortRatingHighToLow);
        resetButtonStyle(sortRatingLowToHigh);
    }

    private void resetButtonStyle(MaterialButton button) {
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.White)));
        button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
        button.setTextColor(getResources().getColor(R.color.SecondaryText));
    }

    private void setSelectedButtonStyle(MaterialButton button) {
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.SecondaryBlue)));
        button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
        button.setTextColor(getResources().getColor(R.color.PrimaryBlue));
    }

    private void setupActionButtons() {
        btnReset.setOnClickListener(v -> {
            // Reset to null filter
            currentFilter = null;
            // Reset all buttons to default state
            resetRatingButtons();
            resetSortingButtons();
            // Set Any as default rating button
            selectedRatingButton = ratingAny;
            setSelectedButtonStyle(ratingAny);
            selectedSortButton = null;
            // Reset price range slider
            priceRangeSlider.setValues(0f, 100000f);
            updatePriceText();
        });

        btnApply.setOnClickListener(v -> {
            // Update filter with current values
            if (currentFilter == null) {
                currentFilter = new Filter();
                currentFilter.setSortBy(Filter.SortBy.NONE);  // Explicitly set to NONE
            }
            List<Float> values = priceRangeSlider.getValues();
            currentFilter.setMinPrice(values.get(0));
            currentFilter.setMaxPrice(values.get(1));

            // Notify callback with updated filter
            if (filterCallback != null) {
                filterCallback.onFilterApplied(currentFilter);
            }

            dismiss();
        });
    }

    private void restoreFilterState(Filter filter) {
        // Restore price range
        priceRangeSlider.setValues(filter.getMinPrice(), filter.getMaxPrice());
        updatePriceText();

        // Reset all buttons first
        resetRatingButtons();
        resetSortingButtons();

        // Restore rating selection
        float minRating = filter.getMinRating();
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
        } else {
            selectedRatingButton = ratingAny;
            setSelectedButtonStyle(ratingAny);
            currentFilter.setMinRating(0);
        }

        // Restore sorting selection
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
            case NONE:
                selectedSortButton = null;
                break;
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable("filter", currentFilter);
    }
}