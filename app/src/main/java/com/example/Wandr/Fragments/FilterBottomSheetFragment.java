package com.example.Wandr.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.Wandr.Models.Filter;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.slider.RangeSlider;
import com.example.Wandr.R;
import java.util.Arrays;
import java.util.List;

public class FilterBottomSheetFragment extends BottomSheetDialogFragment {
    private Filter currentFilter;
    private FilterCallback callback;
    private RangeSlider priceRangeSlider;
    private AutoCompleteTextView hoursDropdown;
    private TextView tvMinPrice, tvMaxPrice;
    private Chip ratingAny, rating35, rating40, rating45;
    private Chip sortPriceHighToLow, sortPriceLowToHigh;
    private Chip sortRatingHighToLow, sortRatingLowToHigh;
    private MaterialButton btnReset, btnApply;
    private Chip selectedRatingChip;
    private Chip selectedSortChip;

    public interface FilterCallback {
        void onFilterApplied(Filter filter);
    }

    public static FilterBottomSheetFragment newInstance(FilterCallback callback, Filter currentFilter) {
        FilterBottomSheetFragment fragment = new FilterBottomSheetFragment();
        fragment.callback = callback;
        fragment.currentFilter = currentFilter != null ? currentFilter : new Filter();
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_filter, container, false);

        // Initialize views
        priceRangeSlider = view.findViewById(R.id.priceRangeSlider);
        hoursDropdown = view.findViewById(R.id.hoursDropdown);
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

        // Set up hours dropdown
        List<String> hoursOptions = Arrays.asList("Any", "Morning", "Afternoon", "Evening", "Night");
        ArrayAdapter<String> hoursAdapter = new ArrayAdapter<>(requireContext(), 
            android.R.layout.simple_dropdown_item_1line, hoursOptions);
        hoursDropdown.setAdapter(hoursAdapter);

        // Set up price range slider
        setupPriceRangeSlider();

        // Set up rating chips
        setupRatingChips();

        // Set up sorting chips
        setupSortingChips();

        // Set up reset button
        btnReset.setOnClickListener(v -> {
            currentFilter = new Filter();
            restoreFilterState(currentFilter);
        });

        // Set up apply button
        btnApply.setOnClickListener(v -> {
            if (callback != null) {
                callback.onFilterApplied(currentFilter);
            }
            dismiss();
        });

        // Update UI with current filter values
        restoreFilterState(currentFilter);

        return view;
    }

    private void setupPriceRangeSlider() {
        priceRangeSlider.setValueFrom(0);
        priceRangeSlider.setValueTo(100000);
        priceRangeSlider.setStepSize(10);
        priceRangeSlider.setValues(currentFilter.getMinPrice(), currentFilter.getMaxPrice());
        updatePriceText();

        priceRangeSlider.addOnChangeListener((slider, value, fromUser) -> {
            updatePriceText();
            currentFilter.setMinPrice(priceRangeSlider.getValues().get(0));
            currentFilter.setMaxPrice(priceRangeSlider.getValues().get(1));
        });
    }

    private void updatePriceText() {
        List<Float> values = priceRangeSlider.getValues();
        float minPrice = values.get(0);
        float maxPrice = values.get(1);

        tvMinPrice.setText(String.format("$%.0f", minPrice));
        tvMaxPrice.setText(String.format("$%.0f", maxPrice));
    }

    private void setupRatingChips() {
        ChipGroup ratingGroup = (ChipGroup) ratingAny.getParent();
        ratingGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == View.NO_ID) return;
            
            Chip selectedChip = group.findViewById(checkedId);
            if (selectedChip != null) {
                selectedRatingChip = selectedChip;
                float minRating = 0f;
                if (selectedChip == rating35) minRating = 3.5f;
                else if (selectedChip == rating40) minRating = 4.0f;
                else if (selectedChip == rating45) minRating = 4.5f;
                currentFilter.setMinRating(minRating);
            }
        });
    }

    private void setupSortingChips() {
        ChipGroup sortingGroup = (ChipGroup) sortPriceHighToLow.getParent();
        sortingGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == View.NO_ID) return;
            
            Chip selectedChip = group.findViewById(checkedId);
            if (selectedChip != null) {
                selectedSortChip = selectedChip;
                if (selectedChip == sortPriceHighToLow) currentFilter.setSortBy(Filter.SortBy.PRICE_HIGH);
                else if (selectedChip == sortPriceLowToHigh) currentFilter.setSortBy(Filter.SortBy.PRICE_LOW);
                else if (selectedChip == sortRatingHighToLow) currentFilter.setSortBy(Filter.SortBy.RATING_HIGH);
                else if (selectedChip == sortRatingLowToHigh) currentFilter.setSortBy(Filter.SortBy.RATING_LOW);
            }
        });
    }

    private void restoreFilterState(Filter filter) {
        // Restore price range
        priceRangeSlider.setValues(filter.getMinPrice(), filter.getMaxPrice());
        updatePriceText();

        // Restore rating selection
        float minRating = filter.getMinRating();
        if (minRating == 0) ratingAny.setChecked(true);
        else if (minRating == 3.5f) rating35.setChecked(true);
        else if (minRating == 4.0f) rating40.setChecked(true);
        else if (minRating == 4.5f) rating45.setChecked(true);

        // Restore sorting selection
        switch (filter.getSortBy()) {
            case PRICE_HIGH:
                sortPriceHighToLow.setChecked(true);
                break;
            case PRICE_LOW:
                sortPriceLowToHigh.setChecked(true);
                break;
            case RATING_HIGH:
                sortRatingHighToLow.setChecked(true);
                break;
            case RATING_LOW:
                sortRatingLowToHigh.setChecked(true);
                break;
        }

        // Restore hours
        hoursDropdown.setText(filter.getHours(), false);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Clear references to views to prevent memory leaks
        priceRangeSlider = null;
        hoursDropdown = null;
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
        selectedRatingChip = null;
        selectedSortChip = null;
    }
}