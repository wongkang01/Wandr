package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.widget.TextView;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.LinearSnapHelper;

import com.example.Wandr.Activities.CartActivity;
import com.example.Wandr.Adapters.FeaturedProductAdapter;
import com.example.Wandr.Adapters.ProductAdapter;
import com.example.Wandr.Adapters.CurrencyAdapter;
import com.example.Wandr.Adapters.CartAdapter;
import com.example.Wandr.Models.Product;
import com.example.Wandr.Models.CartManager;
import com.example.Wandr.R;
import com.example.Wandr.databinding.FragmentShopPageBinding;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.RangeSlider;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import com.example.Wandr.Activities.ProductDetailActivity;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ShopPageFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ShopPageFragment extends Fragment implements ProductAdapter.OnProductClickListener, FeaturedProductAdapter.OnProductClickListener, CurrencyAdapter.OnCurrencyClickListener, CartAdapter.CartItemClickListener, CartManager.CartUpdateListener {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final String EXCHANGE_RATE_API_KEY = "fd28ce28d457ce5aab65df61";
    private static final String BASE_CURRENCY = "USD";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private String currentCurrency = BASE_CURRENCY;
    private double currentExchangeRate = 1.0;

    private FragmentShopPageBinding binding;
    private ProductAdapter productAdapter;
    private FeaturedProductAdapter featuredProductAdapter;
    private List<Product> products;
    private List<Product> filteredProducts;
    private List<Product> featuredProducts;
    private TextInputEditText searchEditText;
    private final List<String> currencies = Arrays.asList("USD", "EUR", "GBP", "JPY", "AUD", "CAD", "CHF", "CNY");

    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();
    private JsonObject exchangeRates;

    private CartManager cartManager;
    private CartAdapter cartAdapter;
    private BottomSheetDialog cartBottomSheet;
    private TextView tvCartItemCount;
    private TextView tvTotalPrice;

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
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentShopPageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize cart manager
        cartManager = CartManager.getInstance();
        cartManager.addListener(this);

        // Initialize views using binding
        binding.rvProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvFeatured.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        // Add snapping behavior
        PagerSnapHelper featuredSnapHelper = new PagerSnapHelper();
        featuredSnapHelper.attachToRecyclerView(binding.rvFeatured);
        
        LinearSnapHelper productsSnapHelper = new LinearSnapHelper();
        productsSnapHelper.attachToRecyclerView(binding.rvProducts);

        // Set up cart button
        setupCartButton();

        // Set up currency button
        setupCurrencyButton();

        // Initialize search functionality
        setupSearchFunctionality();

        // Load products from JSON
        loadProductsFromJson();

        setupFilterButton();

        fetchExchangeRates();

        // Initialize searchEditText
        searchEditText = binding.searchEditText;
    }

    private void loadProductsFromJson() {
        try {
            String jsonString = loadJsonFromAsset("products.json");
            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(jsonString, JsonObject.class);
            Product[] productsArray = gson.fromJson(jsonObject.getAsJsonArray("products"), Product[].class);
            
            products = new ArrayList<>(Arrays.asList(productsArray));
            filteredProducts = new ArrayList<>(products);
            
            // Sort products by purchase count and get top 7 for featured section
            featuredProducts = new ArrayList<>(products);
            Collections.sort(featuredProducts, (p1, p2) -> Integer.compare(p2.getPurchaseCount(), p1.getPurchaseCount()));
            featuredProducts = featuredProducts.subList(0, Math.min(7, featuredProducts.size()));
            
            // Set up adapters
            productAdapter = new ProductAdapter(getContext(), filteredProducts, this);
            featuredProductAdapter = new FeaturedProductAdapter(getContext(), featuredProducts, this);
            
            binding.rvProducts.setAdapter(productAdapter);
            binding.rvFeatured.setAdapter(featuredProductAdapter);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Error loading products", Toast.LENGTH_SHORT).show();
        }
    }

    private String loadJsonFromAsset(String fileName) {
        String json = null;
        try {
            InputStream is = requireContext().getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return json;
    }

    private void filterProducts(String query) {
        List<Product> filteredProducts = new ArrayList<>();
        for (Product product : products) {
            if (product.getName().toLowerCase().contains(query.toLowerCase())) {
                filteredProducts.add(product);
            }
        }
        
        // Update UI based on search results
        if (filteredProducts.isEmpty() && !query.isEmpty()) {
            // No products found - show message and hide other sections
            binding.tvNoProducts.setVisibility(View.VISIBLE);
            binding.rvProducts.setVisibility(View.GONE);
            binding.allProductsHeader.setVisibility(View.GONE);
            
            // Hide featured section with animation
            binding.tvFeaturedTitle.animate()
                .alpha(0f)
                .setDuration(300)
                .withEndAction(() -> binding.tvFeaturedTitle.setVisibility(View.GONE))
                .start();

            binding.featuredSection.animate()
                .alpha(0f)
                .setDuration(300)
                .withEndAction(() -> binding.featuredSection.setVisibility(View.GONE))
                .start();
        } else {
            // Products found or empty query - restore normal view
            binding.tvNoProducts.setVisibility(View.GONE);
            binding.rvProducts.setVisibility(View.VISIBLE);
            binding.allProductsHeader.setVisibility(View.VISIBLE);
            
            // Handle featured section visibility based on query
            if (query.isEmpty()) {
                binding.tvFeaturedTitle.setVisibility(View.VISIBLE);
                binding.tvFeaturedTitle.setAlpha(0f);
                binding.tvFeaturedTitle.animate()
                    .alpha(1f)
                    .setDuration(300)
                    .start();

                binding.featuredSection.setVisibility(View.VISIBLE);
                binding.featuredSection.setAlpha(0f);
                binding.featuredSection.animate()
                    .alpha(1f)
                    .setDuration(300)
                    .start();
            } else {
                binding.tvFeaturedTitle.animate()
                    .alpha(0f)
                    .setDuration(300)
                    .withEndAction(() -> binding.tvFeaturedTitle.setVisibility(View.GONE))
                    .start();

                binding.featuredSection.animate()
                    .alpha(0f)
                    .setDuration(300)
                    .withEndAction(() -> binding.featuredSection.setVisibility(View.GONE))
                    .start();
            }
        }
        
        productAdapter.submitList(filteredProducts);
    }

    private void setupFilterButton() {
        binding.btnFilterBottom.setOnClickListener(v -> showFilterBottomSheet());
    }

    private void showFilterBottomSheet() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext());
        View bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_filter, null);
        
        // Initialize views
        ChipGroup chipGroupSort = bottomSheetView.findViewById(R.id.chipGroupSort);
        ChipGroup chipGroupType = bottomSheetView.findViewById(R.id.chipGroupType);
        RangeSlider rangeSliderPrice = bottomSheetView.findViewById(R.id.rangeSliderPrice);
        TextView tvMinPrice = bottomSheetView.findViewById(R.id.tvMinPrice);
        TextView tvMaxPrice = bottomSheetView.findViewById(R.id.tvMaxPrice);
        MaterialButton btnReset = bottomSheetView.findViewById(R.id.btnReset);
        MaterialButton btnApply = bottomSheetView.findViewById(R.id.btnApply);

        // Set up price range slider with initial values
        rangeSliderPrice.setValues(0f, 500f);
        tvMinPrice.setText("$0");
        tvMaxPrice.setText("$500");

        rangeSliderPrice.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                List<Float> values = slider.getValues();
                tvMinPrice.setText(String.format("$%.0f", values.get(0)));
                tvMaxPrice.setText(String.format("$%.0f", values.get(1)));
            }
        });

        // Set up reset button
        btnReset.setOnClickListener(v -> {
            chipGroupSort.clearCheck();
            chipGroupType.clearCheck();
            rangeSliderPrice.setValues(0f, 500f);
            tvMinPrice.setText("$0");
            tvMaxPrice.setText("$500");
        });

        // Set up apply button
        btnApply.setOnClickListener(v -> {
            applyFilters(chipGroupSort, chipGroupType, rangeSliderPrice);
            bottomSheetDialog.dismiss();
        });

        bottomSheetDialog.setContentView(bottomSheetView);
        bottomSheetDialog.show();
    }

    private void applyFilters(ChipGroup chipGroupSort, ChipGroup chipGroupType, RangeSlider rangeSliderPrice) {
        List<Product> filteredProducts = new ArrayList<>(products);
        
        // Apply type filter
        int selectedTypeChipId = chipGroupType.getCheckedChipId();
        if (selectedTypeChipId != View.NO_ID) {
            Chip selectedChip = chipGroupType.findViewById(selectedTypeChipId);
            String selectedType = selectedChip.getText().toString();
            if (!selectedType.equals("All")) {
                filteredProducts.removeIf(product -> !product.getType().equals(selectedType));
            }
        }

        // Apply price range filter
        float minPrice = rangeSliderPrice.getValues().get(0);
        float maxPrice = rangeSliderPrice.getValues().get(1);
        filteredProducts.removeIf(product -> 
            product.getPrice() < minPrice || product.getPrice() > maxPrice);

        // Apply sorting
        int selectedSortChipId = chipGroupSort.getCheckedChipId();
        if (selectedSortChipId != View.NO_ID) {
            Chip selectedChip = chipGroupSort.findViewById(selectedSortChipId);
            String sortType = selectedChip.getText().toString();
            switch (sortType) {
                case "Price: Low to High":
                    filteredProducts.sort((p1, p2) -> Double.compare(p1.getPrice(), p2.getPrice()));
                    break;
                case "Price: High to Low":
                    filteredProducts.sort((p1, p2) -> Double.compare(p2.getPrice(), p1.getPrice()));
                    break;
                case "Rating: High to Low":
                    filteredProducts.sort((p1, p2) -> Double.compare(p2.getRating(), p1.getRating()));
                    break;
                case "Rating: Low to High":
                    filteredProducts.sort((p1, p2) -> Double.compare(p1.getRating(), p2.getRating()));
                    break;
            }
        }

        // Update the adapter with filtered products
        productAdapter.submitList(filteredProducts);
    }

    private void setupCurrencyButton() {
        binding.btnCurrency.setText(currentCurrency.trim());
        binding.btnCurrency.setOnClickListener(v -> showCurrencySelector());
    }

    private void showCurrencySelector() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext());
        View bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_currency_selection, null);
        
        RecyclerView rvCurrencies = bottomSheetView.findViewById(R.id.rvCurrencies);
        rvCurrencies.setLayoutManager(new LinearLayoutManager(getContext()));
        
        CurrencyAdapter adapter = new CurrencyAdapter(currencies, currentCurrency, this);
        rvCurrencies.setAdapter(adapter);
        
        bottomSheetDialog.setContentView(bottomSheetView);
        bottomSheetDialog.show();
    }

    @Override
    public void onCurrencyClick(String currency) {
        if (!currency.equals(currentCurrency)) {
            currentCurrency = currency;
            binding.btnCurrency.setText(currency.trim());
            
            if (exchangeRates != null) {
                updatePrices();
            } else {
                // If exchange rates haven't been fetched yet, fetch them
                fetchExchangeRates();
            }
        }
    }

    private void updateCurrencyButton() {
        binding.btnCurrency.setText(currentCurrency.trim());
    }

    private void fetchExchangeRates() {
        Request request = new Request.Builder()
                .url("https://api.exchangerate-api.com/v4/latest/USD")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                if (isAdded() && getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), "Failed to fetch exchange rates", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (!isAdded() || getActivity() == null) {
                    return;
                }

                if (response.isSuccessful()) {
                    String responseBody = response.body().string();
                    exchangeRates = gson.fromJson(responseBody, JsonObject.class)
                            .getAsJsonObject("rates");
                    
                    getActivity().runOnUiThread(() -> {
                        if (isAdded() && getActivity() != null) {
                            updatePrices();
                        }
                    });
                }
                response.close();
            }
        });
    }

    private void updatePrices() {
        if (!isAdded() || getContext() == null || exchangeRates == null) {
            return;
        }

        try {
            double rate = exchangeRates.get(currentCurrency).getAsDouble();
            NumberFormat formatter = NumberFormat.getCurrencyInstance(getLocaleForCurrency(currentCurrency));

            // Update featured products
            List<Product> featuredProducts = featuredProductAdapter.getCurrentList();
            for (Product product : featuredProducts) {
                double convertedPrice = product.getPrice() * rate;
                product.setConvertedPrice(convertedPrice);
                product.setFormattedPrice(formatter.format(convertedPrice));
            }
            featuredProductAdapter.submitList(featuredProducts);
            featuredProductAdapter.updateCurrency(currentCurrency, rate);

            // Update all products
            List<Product> allProducts = productAdapter.getCurrentList();
            for (Product product : allProducts) {
                double convertedPrice = product.getPrice() * rate;
                product.setConvertedPrice(convertedPrice);
                product.setFormattedPrice(formatter.format(convertedPrice));
            }
            productAdapter.submitList(allProducts);
            productAdapter.updateCurrency(currentCurrency, rate);

            // Update cart total if it's visible
            if (cartBottomSheet != null && cartBottomSheet.isShowing()) {
                updateCartTotal();
            }
        } catch (Exception e) {
            if (isAdded() && getContext() != null) {
                Toast.makeText(getContext(), "Error updating prices. Please try again.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private Locale getLocaleForCurrency(String currencyCode) {
        switch (currencyCode) {
            case "USD": return Locale.US;
            case "EUR": return Locale.GERMANY;
            case "GBP": return Locale.UK;
            case "JPY": return Locale.JAPAN;
            case "AUD": return new Locale("en", "AU");
            case "CAD": return new Locale("en", "CA");
            case "CHF": return new Locale("de", "CH");
            case "CNY": return Locale.CHINA;
            default: return Locale.US;
        }
    }

    private void setupSearchFunctionality() {
        binding.searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString();
                filterProducts(query);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupCartButton() {
        binding.btnFloatingCart.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), CartActivity.class);
            startActivity(intent);
        });
        updateCartItemCount();
    }

    private void updateCartItemCount() {
        int count = cartManager.getItemCount();
        if (count > 0) {
            binding.tvFloatingCartItemCount.setVisibility(View.VISIBLE);
            binding.tvFloatingCartItemCount.setText(String.valueOf(count));
        } else {
            binding.tvFloatingCartItemCount.setVisibility(View.GONE);
        }
    }

    private void showCartBottomSheet() {
        if (cartBottomSheet == null) {
            cartBottomSheet = new BottomSheetDialog(requireContext());
            View bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_cart, null);
            
            RecyclerView rvCartItems = bottomSheetView.findViewById(R.id.rvCartItems);
            rvCartItems.setLayoutManager(new LinearLayoutManager(getContext()));
            
            cartAdapter = new CartAdapter(getContext(), this);
            rvCartItems.setAdapter(cartAdapter);
            
            tvTotalPrice = bottomSheetView.findViewById(R.id.tvTotalPrice);
            ImageButton btnClose = bottomSheetView.findViewById(R.id.btnClose);
            MaterialButton btnCheckout = bottomSheetView.findViewById(R.id.btnCheckout);
            
            btnClose.setOnClickListener(v -> cartBottomSheet.dismiss());
            btnCheckout.setOnClickListener(v -> {
                // TODO: Implement checkout functionality
                Toast.makeText(getContext(), "Checkout functionality coming soon!", Toast.LENGTH_SHORT).show();
            });
            
            cartBottomSheet.setContentView(bottomSheetView);
        }
        
        cartAdapter.submitList(cartManager.getCartItems());
        updateCartTotal();
        cartBottomSheet.show();
    }

    private void updateCartTotal() {
        if (tvTotalPrice != null) {
            String totalPrice = String.format("%.2f", cartManager.getTotalConvertedPrice());
            tvTotalPrice.setText(totalPrice);
        }
    }

    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
        intent.putExtra("product_id", product.getId());
        intent.putExtra("current_currency", currentCurrency);
        intent.putExtra("exchange_rate", exchangeRates != null ? exchangeRates.get(currentCurrency).getAsDouble() : 1.0);
        startActivity(intent);
    }

    @Override
    public void onQuantityChanged(Product product, int newQuantity) {
        cartManager.updateQuantity(product, newQuantity);
    }

    @Override
    public void onItemRemoved(Product product) {
        cartManager.removeItem(product);
    }

    @Override
    public void onCartUpdated() {
        updateCartItemCount();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (cartManager != null) {
            cartManager.removeListener(this);
        }
        binding = null;
    }

    private void setupProductCard(Product product, View view) {
        view.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
            intent.putExtra("product_id", product.getId());
            startActivity(intent);
        });
    }
}