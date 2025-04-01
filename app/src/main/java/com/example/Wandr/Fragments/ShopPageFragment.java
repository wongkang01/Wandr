package com.example.Wandr.Fragments;

import android.animation.LayoutTransition;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;

import com.example.Wandr.Activities.ProductDetailActivity;
import com.example.Wandr.Adapters.ShopAdapter;
import com.example.Wandr.Adapters.FeaturedProductAdapter;
import com.example.Wandr.Adapters.CategoryAdapter;
import com.example.Wandr.Models.Product;
import com.example.Wandr.R;
import com.example.Wandr.utils.CurrencyConverter;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.android.material.button.MaterialButton;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ShopPageFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ShopPageFragment extends Fragment 
    implements ShopAdapter.OnItemClickListener, FeaturedProductAdapter.OnItemClickListener,
               CategoryAdapter.OnCategoryClickListener {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private static final String PREF_NAME = "ShopPrefs";
    private static final String SEARCH_HISTORY_KEY = "searchHistory";
    private static final int MAX_HISTORY_ITEMS = 5;

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private RecyclerView shopRecyclerView;
    private RecyclerView featuredRecyclerView;
    private RecyclerView categoryRecyclerView;
    private ShopAdapter shopAdapter;
    private FeaturedProductAdapter featuredAdapter;
    private List<Product> products;
    private List<Product> featuredProducts;
    private List<Product> filteredProducts;
    private TextInputEditText searchEditText;
    private TextInputLayout searchLayout;
    private CategoryAdapter categoryAdapter;
    private Set<String> searchHistory;
    private String selectedCategory = null;

    // Filter and sort states
    private Double minPrice = null;
    private Double maxPrice = null;
    private Double minRating = null;
    private SortOption currentSortOption = SortOption.NONE;

    private enum SortOption {
        NONE,
        PRICE_LOW_TO_HIGH,
        PRICE_HIGH_TO_LOW,
        RATING_HIGH_TO_LOW,
        RATING_LOW_TO_HIGH
    }

    private List<String> categories;

    private static final String[] CURRENCIES = {"USD", "EUR", "GBP", "JPY", "AUD", "CAD", "CHF", "CNY", "INR"};
    private String currentCurrency = "USD";
    private double currentRate = 1.0;

    public ShopPageFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment ShopFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static ShopPageFragment newInstance(String param1, String param2) {
        ShopPageFragment fragment = new ShopPageFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
        setHasOptionsMenu(true);
        
        // Initialize products once here
        initializeProducts();
        filteredProducts = new ArrayList<>(products);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                           Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_shop_page, container, false);
        
        // Just find the views here
        shopRecyclerView = view.findViewById(R.id.shopRecyclerView);
        featuredRecyclerView = view.findViewById(R.id.featuredRecyclerView);
        categoryRecyclerView = view.findViewById(R.id.categoryRecyclerView);
        searchEditText = view.findViewById(R.id.searchEditText);
        searchLayout = view.findViewById(R.id.searchLayout);

        // Add filter menu button
        MaterialButton filterButton = view.findViewById(R.id.filterButton);
        filterButton.setOnClickListener(v -> showFilterDialog());

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Set up currency button
        MaterialButton currencyButton = view.findViewById(R.id.currencyButton);
        currencyButton.setText(currentCurrency);
        currencyButton.setOnClickListener(v -> showCurrencyConverterDialog());

        // Set up all the views and adapters
        setupRecyclerViews();
        loadSearchHistory();
        setupSearch();
        setupCategories();
        setupClearButton();
    }

    private void setupRecyclerViews() {
        // Setup main product list (vertical)
        LinearLayoutManager shopLayoutManager = new LinearLayoutManager(getContext());
        shopRecyclerView.setLayoutManager(shopLayoutManager);
        SnapHelper shopSnapHelper = new LinearSnapHelper();
        shopSnapHelper.attachToRecyclerView(shopRecyclerView);

        // Setup featured products (horizontal with paging)
        LinearLayoutManager featuredLayoutManager = new LinearLayoutManager(
            getContext(), 
            LinearLayoutManager.HORIZONTAL, 
            false
        );
        featuredRecyclerView.setLayoutManager(featuredLayoutManager);
        SnapHelper featuredSnapHelper = new PagerSnapHelper();
        featuredSnapHelper.attachToRecyclerView(featuredRecyclerView);

        // Setup categories (horizontal with regular snapping)
        LinearLayoutManager categoryLayoutManager = new LinearLayoutManager(
            getContext(), 
            LinearLayoutManager.HORIZONTAL, 
            false
        );
        categoryRecyclerView.setLayoutManager(categoryLayoutManager);
        SnapHelper categorySnapHelper = new LinearSnapHelper();
        categorySnapHelper.attachToRecyclerView(categoryRecyclerView);

        // Set up animations
        DefaultItemAnimator animator = new DefaultItemAnimator();
        animator.setAddDuration(300);
        animator.setRemoveDuration(300);
        
        shopRecyclerView.setItemAnimator(animator);
        featuredRecyclerView.setItemAnimator(animator);
        categoryRecyclerView.setItemAnimator(animator);

        // Add padding for better snapping visuals
        int horizontalPadding = getResources().getDimensionPixelSize(R.dimen.recycler_view_padding);
        featuredRecyclerView.setPadding(horizontalPadding, 0, horizontalPadding, 0);
        featuredRecyclerView.setClipToPadding(false);
        
        categoryRecyclerView.setPadding(horizontalPadding, 0, horizontalPadding, 0);
        categoryRecyclerView.setClipToPadding(false);

        // Initialize adapters
        shopAdapter = new ShopAdapter(requireContext(), filteredProducts);
        featuredAdapter = new FeaturedProductAdapter(requireContext(), featuredProducts);

        // Set click listeners
        shopAdapter.setOnItemClickListener(this);
        featuredAdapter.setOnItemClickListener(this);

        // Set adapters to RecyclerViews
        shopRecyclerView.setAdapter(shopAdapter);
        featuredRecyclerView.setAdapter(featuredAdapter);
    }

    private void setupClearButton() {
        searchLayout.setEndIconOnClickListener(v -> {
            searchEditText.setText("");
            filterProducts("");
        });
    }

    private void setupCategories() {
        Set<String> categorySet = new HashSet<>();
        for (Product product : products) {
            categorySet.add(product.getCategory());
        }
        categories = new ArrayList<>(categorySet);
        categoryAdapter = new CategoryAdapter(categories, this);
        categoryRecyclerView.setAdapter(categoryAdapter);
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString();
                filterProducts(query);
                if (!query.isEmpty()) {
                    addToSearchHistory(query);
                }
            }
        });
    }

    private void showFilterDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_filter, null);
        AlertDialog dialog = new AlertDialog.Builder(requireContext())
            .setTitle("Filter & Sort")
            .setView(dialogView)
            .setPositiveButton("Apply", (dialogInterface, i) -> {
                // Get filter values from dialog
                RadioGroup priceRangeGroup = dialogView.findViewById(R.id.priceRangeGroup);
                RadioGroup ratingGroup = dialogView.findViewById(R.id.ratingGroup);
                RadioGroup sortGroup = dialogView.findViewById(R.id.sortGroup);

                // Apply price filter
                int priceRangeId = priceRangeGroup.getCheckedRadioButtonId();
                if (priceRangeId == R.id.priceUnder50) {
                    minPrice = null;
                    maxPrice = 50.0;
                } else if (priceRangeId == R.id.price50to100) {
                    minPrice = 50.0;
                    maxPrice = 100.0;
                } else if (priceRangeId == R.id.price100to200) {
                    minPrice = 100.0;
                    maxPrice = 200.0;
                } else if (priceRangeId == R.id.priceOver200) {
                    minPrice = 200.0;
                    maxPrice = null;
                } else if (priceRangeId == R.id.priceAny) {
                    minPrice = null;
                    maxPrice = null;
                }

                // Apply rating filter
                int ratingId = ratingGroup.getCheckedRadioButtonId();
                if (ratingId == R.id.rating4Plus) {
                    minRating = 4.0;
                } else if (ratingId == R.id.rating3Plus) {
                    minRating = 3.0;
                } else if (ratingId == R.id.rating2Plus) {
                    minRating = 2.0;
                } else if (ratingId == R.id.ratingAny) {
                    minRating = null;
                }

                // Apply sort option
                int sortId = sortGroup.getCheckedRadioButtonId();
                if (sortId == R.id.sortPriceLowHigh) {
                    currentSortOption = SortOption.PRICE_LOW_TO_HIGH;
                } else if (sortId == R.id.sortPriceHighLow) {
                    currentSortOption = SortOption.PRICE_HIGH_TO_LOW;
                } else if (sortId == R.id.sortRatingHighLow) {
                    currentSortOption = SortOption.RATING_HIGH_TO_LOW;
                } else if (sortId == R.id.sortRatingLowHigh) {
                    currentSortOption = SortOption.RATING_LOW_TO_HIGH;
                } else if (sortId == R.id.sortNone) {
                    currentSortOption = SortOption.NONE;
                }

                filterProducts(searchEditText.getText().toString());
            })
            .setNegativeButton("Cancel", null)
            .create();

        dialog.show();
    }

    private void filterProducts(String query) {
        filteredProducts.clear();
        String lowercaseQuery = query.toLowerCase();

        for (Product product : products) {
            boolean matchesSearch = query.isEmpty() ||
                    product.getName().toLowerCase().contains(lowercaseQuery) ||
                    product.getDescription().toLowerCase().contains(lowercaseQuery);

            boolean matchesCategory = selectedCategory == null ||
                    product.getCategory().equals(selectedCategory);

            boolean matchesPrice = (minPrice == null || product.getPrice() >= minPrice) &&
                    (maxPrice == null || product.getPrice() <= maxPrice);

            boolean matchesRating = minRating == null || product.getRating() >= minRating;

            if (matchesSearch && matchesCategory && matchesPrice && matchesRating) {
                filteredProducts.add(product);
            }
        }

        // Apply sorting
        switch (currentSortOption) {
            case PRICE_LOW_TO_HIGH:
                filteredProducts.sort((p1, p2) -> Double.compare(p1.getPrice(), p2.getPrice()));
                break;
            case PRICE_HIGH_TO_LOW:
                filteredProducts.sort((p1, p2) -> Double.compare(p2.getPrice(), p1.getPrice()));
                break;
            case RATING_HIGH_TO_LOW:
                filteredProducts.sort((p1, p2) -> Double.compare(p2.getRating(), p1.getRating()));
                break;
            case RATING_LOW_TO_HIGH:
                filteredProducts.sort((p1, p2) -> Double.compare(p1.getRating(), p2.getRating()));
                break;
        }

        shopAdapter.updateProducts(filteredProducts);
    }

    private void loadSearchHistory() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String historyJson = prefs.getString(SEARCH_HISTORY_KEY, "[]");
        Type type = new TypeToken<Set<String>>(){}.getType();
        searchHistory = new Gson().fromJson(historyJson, type);
    }

    private void addToSearchHistory(String query) {
        if (searchHistory == null) {
            searchHistory = new HashSet<>();
        }

        searchHistory.add(query);
        if (searchHistory.size() > MAX_HISTORY_ITEMS) {
            searchHistory.remove(searchHistory.iterator().next());
        }

        SharedPreferences prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String historyJson = new Gson().toJson(searchHistory);
        prefs.edit().putString(SEARCH_HISTORY_KEY, historyJson).apply();
    }

    private void initializeProducts() {
        products = new ArrayList<>();
        featuredProducts = new ArrayList<>();

        // E-SIM Products
        Product globalEsim = new Product(
                "Global Travel eSIM",
                39.99,
                "https://images.unsplash.com/photo-1585007600263-71228e40c8d1?w=800&auto=format&fit=crop",
                "30-day global eSIM with 10GB data coverage in 100+ countries",
                "e-sim"
        );
        globalEsim.setRating(4.8f);

        Product europeEsim = new Product(
                "Europe Travel eSIM",
                29.99,
                "https://images.unsplash.com/photo-1560964645-5296b5099677?w=800&auto=format&fit=crop",
                "15-day European eSIM with unlimited data in EU countries",
                "e-sim"
        );
        europeEsim.setRating(4.7f);

        Product asiaEsim = new Product(
                "Asia Explorer eSIM",
                34.99,
                "https://images.unsplash.com/photo-1524741978410-350ba91a70d7?w=800&auto=format&fit=crop",
                "20-day Asian coverage with 15GB data in major Asian countries",
                "e-sim"
        );
        asiaEsim.setRating(4.6f);

        Product americasEsim = new Product(
                "Americas eSIM Package",
                32.99,
                "https://images.unsplash.com/photo-1579532537598-459ecdaf39cc?w=800&auto=format&fit=crop",
                "25-day coverage across North and South America with 12GB data",
                "e-sim"
        );
        americasEsim.setRating(4.5f);

        // Hotel Products
        Product luxuryHotel = new Product(
                "Luxury Hotel Collection",
                299.99,
                "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=800&auto=format&fit=crop",
                "Access to premium 5-star hotels worldwide with exclusive benefits",
                "hotel"
        );
        luxuryHotel.setRating(4.9f);

        Product boutiqueHotel = new Product(
                "Boutique Hotel Package",
                199.99,
                "https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=800&auto=format&fit=crop",
                "Curated selection of unique boutique hotels in prime locations",
                "hotel"
        );
        boutiqueHotel.setRating(4.7f);

        Product resortPackage = new Product(
                "Beach Resort Package",
                249.99,
                "https://images.unsplash.com/photo-1582610116397-edb318620f90?w=800&auto=format&fit=crop",
                "All-inclusive beach resort stays with premium amenities",
                "hotel"
        );
        resortPackage.setRating(4.8f);

        Product cityHotel = new Product(
                "City Center Hotels",
                179.99,
                "https://images.unsplash.com/photo-1590073242678-70ee3fc28e8e?w=800&auto=format&fit=crop",
                "Premium hotels in prime city center locations worldwide",
                "hotel"
        );
        cityHotel.setRating(4.6f);

        // Insurance Products
        Product comprehensiveInsurance = new Product(
                "Comprehensive Travel Insurance",
                89.99,
                "https://images.unsplash.com/photo-1450101499163-c8848c66ca85?w=800&auto=format&fit=crop",
                "Full coverage including medical, cancellation, and luggage protection",
                "insurance"
        );
        comprehensiveInsurance.setRating(4.9f);

        Product medicalInsurance = new Product(
                "Medical Travel Insurance",
                49.99,
                "https://images.unsplash.com/photo-1631815589968-fdb09a223b1e?w=800&auto=format&fit=crop",
                "Extensive medical coverage for international travel",
                "insurance"
        );
        medicalInsurance.setRating(4.8f);

        Product adventureInsurance = new Product(
                "Adventure Sports Insurance",
                69.99,
                "https://images.unsplash.com/photo-1551632811-561732d1e306?w=800&auto=format&fit=crop",
                "Specialized coverage for extreme sports and adventure activities",
                "insurance"
        );
        adventureInsurance.setRating(4.7f);

        Product businessInsurance = new Product(
                "Business Travel Insurance",
                59.99,
                "https://images.unsplash.com/photo-1520607162513-77705c0f0d4a?w=800&auto=format&fit=crop",
                "Tailored insurance for business travelers with equipment coverage",
                "insurance"
        );
        businessInsurance.setRating(4.6f);

        // Concierge Service Products
        Product vipConcierge = new Product(
                "VIP Travel Concierge",
                199.99,
                "https://images.unsplash.com/photo-1621293954908-907159247fc8?w=800&auto=format&fit=crop",
                "24/7 premium concierge service with personal travel assistant",
                "Concierge service"
        );
        vipConcierge.setRating(4.9f);

        Product airportConcierge = new Product(
                "Airport Fast Track Service",
                79.99,
                "https://images.unsplash.com/photo-1436491865332-7a61a109cc05?w=800&auto=format&fit=crop",
                "Priority airport assistance and fast-track immigration service",
                "Concierge service"
        );
        airportConcierge.setRating(4.8f);

        Product localConcierge = new Product(
                "Local Expert Concierge",
                89.99,
                "https://images.unsplash.com/photo-1534870439272-475575042b61?w=800&auto=format&fit=crop",
                "Personal local guide and concierge for authentic experiences",
                "Concierge service"
        );
        localConcierge.setRating(4.7f);

        Product luxuryTransport = new Product(
                "Luxury Transport Service",
                149.99,
                "https://images.unsplash.com/photo-1635013973782-5aa5c2ec7a3b?w=800&auto=format&fit=crop",
                "Premium transportation service with luxury vehicles worldwide",
                "Concierge service"
        );
        luxuryTransport.setRating(4.8f);

        // Add featured products (one from each category)
        featuredProducts.add(globalEsim);
        featuredProducts.add(luxuryHotel);
        featuredProducts.add(comprehensiveInsurance);
        featuredProducts.add(vipConcierge);

        // Add all products to main list
        // E-SIMs
        products.add(globalEsim);
        products.add(europeEsim);
        products.add(asiaEsim);
        products.add(americasEsim);

        // Hotels
        products.add(luxuryHotel);
        products.add(boutiqueHotel);
        products.add(resortPackage);
        products.add(cityHotel);

        // Insurance
        products.add(comprehensiveInsurance);
        products.add(medicalInsurance);
        products.add(adventureInsurance);
        products.add(businessInsurance);

        // Concierge Services
        products.add(vipConcierge);
        products.add(airportConcierge);
        products.add(localConcierge);
        products.add(luxuryTransport);
    }

    @Override
    public void onItemClick(Product product) {
        Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
        intent.putExtra("product_name", product.getName());
        intent.putExtra("product_price", product.getFormattedPrice());
        intent.putExtra("product_rating", product.getRating());
        intent.putExtra("product_description", product.getDescription());
        intent.putStringArrayListExtra("product_images", new ArrayList<>(product.getImageUrls()));
        startActivity(intent);
    }

    @Override
    public void onCategoryClick(String category) {
        selectedCategory = category;
        filterProducts(searchEditText.getText().toString());
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        // No menu needed
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        return false;
    }

    private void showCurrencyConverterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_currency_converter, null);
        builder.setView(dialogView);

        Spinner currencySpinner = dialogView.findViewById(R.id.currencySpinner);
        TextView currentRateText = dialogView.findViewById(R.id.currentRateText);
        MaterialButton applyButton = dialogView.findViewById(R.id.applyButton);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, CURRENCIES);
        currencySpinner.setAdapter(adapter);

        // Set selection to current currency
        int currentPosition = 0;
        for (int i = 0; i < CURRENCIES.length; i++) {
            if (CURRENCIES[i].equals(currentCurrency)) {
                currentPosition = i;
                break;
            }
        }
        currencySpinner.setSelection(currentPosition);

        AlertDialog dialog = builder.create();

        currencySpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String selectedCurrency = CURRENCIES[position];
                if (!selectedCurrency.equals(currentCurrency)) {
                    CurrencyConverter.getExchangeRate(currentCurrency, selectedCurrency, new CurrencyConverter.CurrencyConversionCallback() {
                        @Override
                        public void onSuccess(double rate) {
                            currentRate = rate;
                            String rateText = String.format("Current Rate: 1 %s = %.2f %s", currentCurrency, rate, selectedCurrency);
                            currentRateText.setText(rateText);
                        }

                        @Override
                        public void onError(String message) {
                            Toast.makeText(getContext(), "Error: " + message, Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        applyButton.setOnClickListener(v -> {
            String newCurrency = CURRENCIES[currencySpinner.getSelectedItemPosition()];
            if (!newCurrency.equals(currentCurrency)) {
                currentCurrency = newCurrency;
                updatePrices();
            }
            dialog.dismiss();
        });

        dialog.show();
    }

    private void updatePrices() {
        // Update the currency button text
        if (getView() != null) {
            MaterialButton currencyButton = getView().findViewById(R.id.currencyButton);
            if (currencyButton != null) {
                currencyButton.setText(currentCurrency);
            }
        }
        
        // Update all product prices in the RecyclerView
        if (shopRecyclerView != null && shopRecyclerView.getAdapter() != null) {
            shopRecyclerView.getAdapter().notifyDataSetChanged();
        }
    }

    // Add this method to get the current exchange rate for price conversions
    public double getCurrentRate() {
        return currentRate;
    }

    // Add this method to get the current currency symbol
    public String getCurrentCurrency() {
        return currentCurrency;
    }
}