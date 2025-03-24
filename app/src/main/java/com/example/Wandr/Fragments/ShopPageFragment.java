package com.example.Wandr.Fragments;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Toast;
import android.widget.Spinner;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Adapters.ProductAdapter;
import com.example.Wandr.Models.Product;
import com.example.Wandr.R;
import com.example.Wandr.Utils.CartManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.example.Wandr.Utils.CurrencyConverter;
import com.example.Wandr.Adapters.CurrencySpinnerAdapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Arrays;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ShopPageFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
class CurrencyAdapter extends ArrayAdapter<String> {
    private int selectedPosition = 0;
    private Context context;

    public CurrencyAdapter(Context context, List<String> currencies) {
        super(context, android.R.layout.simple_spinner_item, currencies);
        setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.context = context;
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = super.getView(position, convertView, parent);
        TextView textView = (TextView) view;
        // Set text color to blue and increase size
        textView.setTextColor(context.getResources().getColor(R.color.PrimaryBlue));
        textView.setTextSize(16);
        textView.setTypeface(textView.getTypeface(), android.graphics.Typeface.BOLD);
        // Remove the background highlight
        view.setBackgroundResource(0);
        return view;
    }
}

public class ShopPageFragment extends Fragment implements ProductAdapter.OnProductClickListener, CartManager.OnCartChangeListener {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private View view;
    private EditText searchEditText;
    private RecyclerView featuredProductsRecyclerView;
    private RecyclerView allProductsRecyclerView;
    private ExtendedFloatingActionButton shoppingCartFab;
    private ImageButton filterButton;
    private ProductAdapter featuredAdapter;
    private ProductAdapter allProductsAdapter;
    private List<Product> allProducts;
    private List<Product> featuredProducts;
    private String selectedCategory = null;
    private String currentSort = "default"; // default, price_low_high, price_high_low, rating_high_low, rating_low_high
    private CartManager cartManager;
    private Spinner currencySpinner;
    private String selectedCurrency = "USD";
    private static final List<String> SUPPORTED_CURRENCIES = Arrays.asList(
        "USD", "EUR", "GBP", "JPY", "AUD", "CAD", "CHF", "CNY", "INR"
    );
    private CurrencyAdapter currencyAdapter;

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
        view = inflater.inflate(R.layout.fragment_shop_page, container, false);
        initializeViews(view);
        setupRecyclerViews();
        setupSearchBar();
        loadProducts();
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize CartManager
        cartManager = CartManager.getInstance();
        cartManager.setCartChangeListener(this);

        // Initialize views
        searchEditText = view.findViewById(R.id.searchEditText);
        featuredProductsRecyclerView = view.findViewById(R.id.featuredProductsRecyclerView);
        allProductsRecyclerView = view.findViewById(R.id.allProductsRecyclerView);
        shoppingCartFab = view.findViewById(R.id.shoppingCartFab);
        filterButton = view.findViewById(R.id.filterButton);
        currencySpinner = view.findViewById(R.id.currencySpinner);

        // Set up currency spinner
        setupCurrencySpinner();

        // Update cart button text
        updateCartButtonText();

        // Set up filter button click listener
        filterButton.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(requireContext(), v);
            popup.getMenuInflater().inflate(R.menu.shop_filter_menu, popup.getMenu());
            
            // Apply custom style to the PopupMenu
            popup.getMenu().setGroupDividerEnabled(true);
            
            // Remove checkable behavior
            popup.getMenu().setGroupCheckable(0, false, false);
            popup.getMenu().setGroupCheckable(1, false, false);

            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                
                // Handle category selection
                if (itemId == R.id.category_all) {
                    selectedCategory = null;
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_electronics) {
                    selectedCategory = "Electronics";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_clothing) {
                    selectedCategory = "Clothing";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_books) {
                    selectedCategory = "Books";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_sports) {
                    selectedCategory = "Sports";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_adapters) {
                    selectedCategory = "Adapters";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_esims) {
                    selectedCategory = "eSIMs";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_insurance) {
                    selectedCategory = "Insurance";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_hotels) {
                    selectedCategory = "Hotels";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_transport) {
                    selectedCategory = "Transport";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                }
                // Handle sort selection
                else if (itemId == R.id.sort_price_low_to_high) {
                    currentSort = "price_low_high";
                    sortProducts();
                    return true;
                } else if (itemId == R.id.sort_price_high_to_low) {
                    currentSort = "price_high_low";
                    sortProducts();
                    return true;
                } else if (itemId == R.id.sort_rating_high_to_low) {
                    currentSort = "rating_high_low";
                    sortProducts();
                    return true;
                } else if (itemId == R.id.sort_rating_low_to_high) {
                    currentSort = "rating_low_high";
                    sortProducts();
                    return true;
                }
                return false;
            });

            popup.show();
        });

        // Set up cart button click listener
        shoppingCartFab.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.frameLayout, new CartFragment())
                        .addToBackStack(null)
                        .commit();
            }
        });
    }

    private void initializeViews(View view) {
        searchEditText = view.findViewById(R.id.searchEditText);
        featuredProductsRecyclerView = view.findViewById(R.id.featuredProductsRecyclerView);
        allProductsRecyclerView = view.findViewById(R.id.allProductsRecyclerView);
        shoppingCartFab = view.findViewById(R.id.shoppingCartFab);
        filterButton = view.findViewById(R.id.filterButton);
        currencySpinner = view.findViewById(R.id.currencySpinner);

        // Set up filter button click listener
        filterButton.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(requireContext(), v);
            popup.getMenuInflater().inflate(R.menu.shop_filter_menu, popup.getMenu());
            
            // Apply custom style to the PopupMenu
            popup.getMenu().setGroupDividerEnabled(true);
            
            // Remove checkable behavior
            popup.getMenu().setGroupCheckable(0, false, false);
            popup.getMenu().setGroupCheckable(1, false, false);

            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                
                // Handle category selection
                if (itemId == R.id.category_all) {
                    selectedCategory = null;
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_electronics) {
                    selectedCategory = "Electronics";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_clothing) {
                    selectedCategory = "Clothing";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_books) {
                    selectedCategory = "Books";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_sports) {
                    selectedCategory = "Sports";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_adapters) {
                    selectedCategory = "Adapters";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_esims) {
                    selectedCategory = "eSIMs";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_insurance) {
                    selectedCategory = "Insurance";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_hotels) {
                    selectedCategory = "Hotels";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                } else if (itemId == R.id.category_transport) {
                    selectedCategory = "Transport";
                    filterProducts(searchEditText.getText().toString());
                    return true;
                }
                // Handle sort selection
                else if (itemId == R.id.sort_price_low_to_high) {
                    currentSort = "price_low_high";
                    sortProducts();
                    return true;
                } else if (itemId == R.id.sort_price_high_to_low) {
                    currentSort = "price_high_low";
                    sortProducts();
                    return true;
                } else if (itemId == R.id.sort_rating_high_to_low) {
                    currentSort = "rating_high_low";
                    sortProducts();
                    return true;
                } else if (itemId == R.id.sort_rating_low_to_high) {
                    currentSort = "rating_low_high";
                    sortProducts();
                    return true;
                }
                return false;
            });

            popup.show();
        });

        // Set up cart button click listener
        shoppingCartFab.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.frameLayout, new CartFragment())
                        .addToBackStack(null)
                        .commit();
            }
        });
    }

    private void setupRecyclerViews() {
        // Initialize adapters
        featuredAdapter = new ProductAdapter(this);
        allProductsAdapter = new ProductAdapter(this);

        // Set up featured products RecyclerView
        featuredProductsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        featuredProductsRecyclerView.setAdapter(featuredAdapter);
        new PagerSnapHelper().attachToRecyclerView(featuredProductsRecyclerView);

        // Set up all products RecyclerView
        allProductsRecyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        allProductsRecyclerView.setAdapter(allProductsAdapter);

        // Set initial currency
        featuredAdapter.setSelectedCurrency(selectedCurrency);
        allProductsAdapter.setSelectedCurrency(selectedCurrency);
        // Featured products - horizontal scroll
        setupFeaturedProductsRecyclerView();

        // All products - grid layout with snap behavior
        allProductsAdapter = new ProductAdapter(this);
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getContext(), 2);
        allProductsRecyclerView.setLayoutManager(gridLayoutManager);
        allProductsRecyclerView.setAdapter(allProductsAdapter);

        // Attach PagerSnapHelper for snapping behavior
        PagerSnapHelper snapHelper = new PagerSnapHelper();
        snapHelper.attachToRecyclerView(allProductsRecyclerView);

        // Set the height of each item to match the screen height
        allProductsRecyclerView.post(() -> {
            int screenHeight = allProductsRecyclerView.getHeight();
            ViewGroup.LayoutParams params = allProductsRecyclerView.getLayoutParams();
            params.height = screenHeight;
            allProductsRecyclerView.setLayoutParams(params);
        });
    }

    private void setupFeaturedProductsRecyclerView() {
        featuredProductsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        featuredAdapter = new ProductAdapter(this);
        featuredProductsRecyclerView.setAdapter(featuredAdapter);

        // Attach PagerSnapHelper for snapping behavior
        PagerSnapHelper snapHelper = new PagerSnapHelper();
        snapHelper.attachToRecyclerView(featuredProductsRecyclerView);

        // Set the width of each item to match the screen width
        featuredProductsRecyclerView.post(() -> {
            int screenWidth = featuredProductsRecyclerView.getWidth();
            ViewGroup.LayoutParams params = featuredProductsRecyclerView.getLayoutParams();
            params.width = screenWidth;
            featuredProductsRecyclerView.setLayoutParams(params);
        });
    }

    private void setupSearchBar() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                filterProducts(s.toString());
            }
        });
    }

    private void loadProducts() {
        // Create sample products
        allProducts = new ArrayList<>();
        
        // Featured Products
        allProducts.add(new Product("1", "Premium Wireless Headphones", "High-quality wireless headphones with noise cancellation", 199.99, "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800&auto=format&fit=crop&q=60", "Electronics", true, 4.8));
        allProducts.add(new Product("2", "Smart Watch Pro", "Advanced smartwatch with health tracking", 299.99, "https://images.unsplash.com/photo-1579586337278-3befd40fd17a?w=800&auto=format&fit=crop&q=60", "Electronics", true, 4.6));
        allProducts.add(new Product("3", "Running Shoes", "Comfortable running shoes for professional athletes", 129.99, "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=800&auto=format&fit=crop&q=60", "Sports", true, 4.7));
        
        // Regular Products
        allProducts.add(new Product("4", "Classic T-Shirt", "Comfortable cotton t-shirt", 24.99, "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=800&auto=format&fit=crop&q=60", "Clothing", false, 4.2));
        allProducts.add(new Product("5", "Programming Guide", "Comprehensive programming book", 49.99, "https://images.unsplash.com/photo-1516116216624-53e697fedbea?w=800&auto=format&fit=crop&q=60", "Books", false, 4.5));
        allProducts.add(new Product("6", "Yoga Mat", "Premium non-slip yoga mat", 39.99, "https://images.unsplash.com/photo-1545205597-3d9d02c29597?w=800&auto=format&fit=crop&q=60", "Sports", false, 4.3));
        allProducts.add(new Product("7", "Wireless Mouse", "Ergonomic wireless mouse", 29.99, "https://images.unsplash.com/photo-1527814050087-3793815479db?w=800&auto=format&fit=crop&q=60", "Electronics", false, 4.4));
        allProducts.add(new Product("8", "Denim Jeans", "Classic fit denim jeans", 59.99, "https://images.unsplash.com/photo-1542272604-787c3835535d?w=800&auto=format&fit=crop&q=60", "Clothing", false, 4.1));
        allProducts.add(new Product("9", "Novel Collection", "Best-selling novel series", 79.99, "https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?w=800&auto=format&fit=crop&q=60", "Books", false, 4.6));
        allProducts.add(new Product("10", "Basketball", "Professional basketball", 29.99, "https://images.unsplash.com/photo-1519861531473-9200262188bf?w=800&auto=format&fit=crop&q=60", "Sports", false, 4.2));

        // Adapters
        allProducts.add(new Product("11", "Universal Power Adapter", "Compatible with multiple countries", 29.99, "https://images.unsplash.com/photo-1587825140708-dfaf72ae4b04?w=800&auto=format&fit=crop&q=60", "Adapters", true, 4.7));
        allProducts.add(new Product("12", "USB-C Fast Charger", "Quick charging adapter for modern devices", 39.99, "https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=800&auto=format&fit=crop&q=60", "Adapters", false, 4.5));
        allProducts.add(new Product("13", "Multi-Port Travel Adapter", "Multiple ports for simultaneous charging", 49.99, "https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=800&auto=format&fit=crop&q=60", "Adapters", false, 4.6));
        allProducts.add(new Product("14", "Compact Power Adapter", "Space-saving design for travel", 34.99, "https://images.unsplash.com/photo-1587825140708-dfaf72ae4b04?w=800&auto=format&fit=crop&q=60", "Adapters", false, 4.4));

        // eSIMs
        allProducts.add(new Product("15", "Global eSIM 7 Days", "Unlimited data for 7 days", 29.99, "https://images.unsplash.com/photo-1512941937669-90a1b58e7e9c?w=800&auto=format&fit=crop&q=60", "eSIMs", true, 4.8));
        allProducts.add(new Product("16", "Europe eSIM 14 Days", "Unlimited data across Europe", 49.99, "https://images.unsplash.com/photo-1512941937669-90a1b58e7e9c?w=800&auto=format&fit=crop&q=60", "eSIMs", false, 4.7));
        allProducts.add(new Product("17", "Asia eSIM 10 Days", "Unlimited data in major Asian countries", 39.99, "https://images.unsplash.com/photo-1512941937669-90a1b58e7e9c?w=800&auto=format&fit=crop&q=60", "eSIMs", false, 4.6));
        allProducts.add(new Product("18", "Worldwide eSIM 30 Days", "Unlimited data for 30 days", 99.99, "https://images.unsplash.com/photo-1512941937669-90a1b58e7e9c?w=800&auto=format&fit=crop&q=60", "eSIMs", false, 4.9));

        // Travel Insurance
        allProducts.add(new Product("19", "Basic Travel Insurance", "Essential coverage for your trip", 29.99, "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=800&auto=format&fit=crop&q=60", "Insurance", true, 4.6));
        allProducts.add(new Product("20", "Premium Travel Insurance", "Comprehensive coverage with medical benefits", 59.99, "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=800&auto=format&fit=crop&q=60", "Insurance", false, 4.7));
        allProducts.add(new Product("21", "Family Travel Insurance", "Coverage for the whole family", 89.99, "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=800&auto=format&fit=crop&q=60", "Insurance", false, 4.8));
        allProducts.add(new Product("22", "Adventure Travel Insurance", "Coverage for extreme sports and activities", 79.99, "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=800&auto=format&fit=crop&q=60", "Insurance", false, 4.5));

        // Hotel Bookings
        allProducts.add(new Product("23", "Luxury Hotel Package", "5-star accommodation with breakfast", 299.99, "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=800&auto=format&fit=crop&q=60", "Hotels", true, 4.9));
        allProducts.add(new Product("24", "Boutique Hotel Stay", "Unique boutique hotel experience", 199.99, "https://images.unsplash.com/photo-1582719508461-905c673771fd?w=800&auto=format&fit=crop&q=60", "Hotels", false, 4.7));
        allProducts.add(new Product("25", "Resort Package", "All-inclusive resort stay", 399.99, "https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=800&auto=format&fit=crop&q=60", "Hotels", false, 4.8));
        allProducts.add(new Product("26", "City Center Hotel", "Conveniently located city hotel", 149.99, "https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=800&auto=format&fit=crop&q=60", "Hotels", false, 4.6));

        // Transport Bookings
        allProducts.add(new Product("27", "Airport Transfer Service", "Private airport transfer", 49.99, "https://images.unsplash.com/photo-1449965408869-eaa3f722e40d?w=800&auto=format&fit=crop&q=60", "Transport", true, 4.7));
        allProducts.add(new Product("28", "City Tour Package", "Guided city tour with transport", 79.99, "https://images.unsplash.com/photo-1449965408869-eaa3f722e40d?w=800&auto=format&fit=crop&q=60", "Transport", false, 4.6));
        allProducts.add(new Product("29", "Intercity Transfer", "Comfortable intercity travel", 89.99, "https://images.unsplash.com/photo-1449965408869-eaa3f722e40d?w=800&auto=format&fit=crop&q=60", "Transport", false, 4.5));
        allProducts.add(new Product("30", "Luxury Car Service", "Premium car with professional driver", 129.99, "https://images.unsplash.com/photo-1449965408869-eaa3f722e40d?w=800&auto=format&fit=crop&q=60", "Transport", false, 4.8));

        // Update adapters with initial data
        updateProductLists();
    }

    private void updateProductLists() {
        // Update featured products
        List<Product> featuredProducts = new ArrayList<>();
        for (Product product : allProducts) {
            if (product.isFeatured()) {
                featuredProducts.add(product);
            }
        }
        featuredAdapter.setProducts(featuredProducts);
        featuredAdapter.setSelectedCurrency(selectedCurrency);
        featuredAdapter.notifyDataSetChanged();

        // Update all products
        allProductsAdapter.setProducts(allProducts);
        allProductsAdapter.setSelectedCurrency(selectedCurrency);
        allProductsAdapter.notifyDataSetChanged();
    }

    private void filterProducts(String query) {
        List<Product> filteredProducts = new ArrayList<>();
        for (Product product : allProducts) {
            boolean matchesSearch = query.isEmpty() || 
                                  product.getName().toLowerCase().contains(query.toLowerCase());
            boolean matchesCategory = selectedCategory == null || 
                                    product.getCategory().equals(selectedCategory);
            
            if (matchesSearch && matchesCategory) {
                filteredProducts.add(product);
            }
        }
        
        // Apply current sorting to filtered products
        switch (currentSort) {
            case "price_low_high":
                Collections.sort(filteredProducts, (p1, p2) -> Double.compare(p1.getPrice(), p2.getPrice()));
                break;
            case "price_high_low":
                Collections.sort(filteredProducts, (p1, p2) -> Double.compare(p2.getPrice(), p1.getPrice()));
                break;
            case "rating_high_low":
                Collections.sort(filteredProducts, (p1, p2) -> Double.compare(p2.getRating(), p1.getRating()));
                break;
            case "rating_low_high":
                Collections.sort(filteredProducts, (p1, p2) -> Double.compare(p1.getRating(), p2.getRating()));
                break;
        }
        
        allProductsAdapter.setProducts(filteredProducts);
    }

    private void sortProducts() {
        List<Product> sortedProducts = new ArrayList<>(allProducts);
        
        switch (currentSort) {
            case "price_low_high":
                Collections.sort(sortedProducts, (p1, p2) -> Double.compare(p1.getPrice(), p2.getPrice()));
                break;
            case "price_high_low":
                Collections.sort(sortedProducts, (p1, p2) -> Double.compare(p2.getPrice(), p1.getPrice()));
                break;
            case "rating_high_low":
                Collections.sort(sortedProducts, (p1, p2) -> Double.compare(p2.getRating(), p1.getRating()));
                break;
            case "rating_low_high":
                Collections.sort(sortedProducts, (p1, p2) -> Double.compare(p1.getRating(), p2.getRating()));
                break;
        }
        
        allProductsAdapter.setProducts(sortedProducts);
    }

    @Override
    public void onProductClick(Product product) {
        ProductDetailsFragment productDetailsFragment = ProductDetailsFragment.newInstance(product);
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.frameLayout, productDetailsFragment)
                    .addToBackStack(null)
                    .commit();
        }
    }

    private void updateCartButtonText() {
        int itemCount = cartManager.getItemCount();
        if (itemCount > 0) {
            shoppingCartFab.setText("Cart (" + itemCount + ")");
        } else {
            shoppingCartFab.setText("Cart");
        }
    }

    @Override
    public void onCartChanged() {
        updateCartButtonText();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        cartManager.setCartChangeListener(null);
    }

    private void setupCurrencySpinner() {
        currencyAdapter = new CurrencyAdapter(requireContext(), SUPPORTED_CURRENCIES);
        currencySpinner.setAdapter(currencyAdapter);
        
        int initialPosition = SUPPORTED_CURRENCIES.indexOf(selectedCurrency);
        if (initialPosition >= 0) {
            currencySpinner.setSelection(initialPosition);
            currencyAdapter.setSelectedPosition(initialPosition);
        }

        currencySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCurrency = parent.getItemAtPosition(position).toString();
                ShopPageFragment.this.selectedCurrency = selectedCurrency;
                if (currencyAdapter != null) {
                    currencyAdapter.setSelectedPosition(position);
                }
                updateProductLists();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
}