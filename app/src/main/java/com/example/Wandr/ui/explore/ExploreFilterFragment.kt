package com.example.wandr.ui.explore

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.wandr.R
import com.example.wandr.databinding.FragmentExploreFilterBinding
import com.google.android.material.slider.RangeSlider

class ExploreFilterFragment : Fragment() {
    private var _binding: FragmentExploreFilterBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExploreFilterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupPriceRangeSlider()
        setupSortChips()
        setupApplyButton()
    }

    private fun setupToolbar() {
        binding.toolbar.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupPriceRangeSlider() {
        binding.priceRangeSlider.addOnChangeListener { slider, _, _ ->
            val values = slider.values
            val minPrice = values[0].toInt()
            val maxPrice = values[1].toInt()
            binding.priceRangeText.text = "$$minPrice - $$maxPrice"
        }
    }

    private fun setupSortChips() {
        binding.sortChipGroup.setOnCheckedChangeListener { group, checkedId ->
            // Handle sort selection
            when (checkedId) {
                R.id.priceHighToLow -> {
                    // Sort by price high to low
                }
                R.id.priceLowToHigh -> {
                    // Sort by price low to high
                }
                R.id.ratingHighToLow -> {
                    // Sort by rating high to low
                }
                R.id.ratingLowToHigh -> {
                    // Sort by rating low to high
                }
            }
        }
    }

    private fun setupApplyButton() {
        binding.applyButton.setOnClickListener {
            // Get selected sort option
            val selectedChipId = binding.sortChipGroup.checkedChipId
            val sortOption = when (selectedChipId) {
                R.id.priceHighToLow -> "price_high_to_low"
                R.id.priceLowToHigh -> "price_low_to_high"
                R.id.ratingHighToLow -> "rating_high_to_low"
                R.id.ratingLowToHigh -> "rating_low_to_high"
                else -> null
            }

            // Get price range
            val priceRange = binding.priceRangeSlider.values

            // TODO: Apply filters and navigate back with results
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 