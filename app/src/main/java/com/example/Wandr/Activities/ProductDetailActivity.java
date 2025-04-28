package com.example.Wandr.Activities;

import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.bumptech.glide.Glide;
import com.example.Wandr.Adapters.ReviewAdapterNew;
import com.example.Wandr.Models.CartManager;
import com.example.Wandr.Models.Product;
import com.example.Wandr.R;
import com.example.Wandr.core.SettingsBaseActivity;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.Locale;

public class ProductDetailActivity extends SettingsBaseActivity {
    private static final String TAG = "ProductDetailActivity";
    private Product product;
    private TextView tvQuantity;
    private int currentQuantity = 1;
    private ReviewAdapterNew reviewAdapter;
    private String currentCurrency = "USD";
    private double exchangeRate = 1.0;

    @Override
    protected void initializeViews() {
        setContentView(R.layout.activity_product_detail);
        rootView = findViewById(android.R.id.content);

        // Get currency information from intent
        currentCurrency = getIntent().getStringExtra("current_currency");
        exchangeRate = getIntent().getDoubleExtra("exchange_rate", 1.0);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Get product ID from intent
        String productId = getIntent().getStringExtra("product_id");
        android.util.Log.d("ProductDetailActivity", "Received product ID: " + productId);
        if (productId == null) {
            Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load product details
        loadProductDetails(productId);

        // Set up quantity controls
        setupQuantityControls();

        // Set up add to cart button
        setupAddToCartButton();

        // Set up go to cart button
        setupGoToCartButton();

        // Set up reviews
        setupReviews();
    }

    private void loadProductDetails(String productId) {
        try {
            String jsonString = loadJsonFromAsset("products.json");
            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(jsonString, JsonObject.class);
            Product[] products = gson.fromJson(jsonObject.getAsJsonArray("products"), Product[].class);
            
            android.util.Log.d("ProductDetailActivity", "Searching for product with ID: " + productId);
            android.util.Log.d("ProductDetailActivity", "Total products loaded: " + products.length);
            
            // Find the product with matching ID
            for (Product p : products) {
                android.util.Log.d("ProductDetailActivity", "Checking product: " + p.getId() + " - " + p.getName());
                if (p.getId().equals(productId)) {
                    product = p;
                    android.util.Log.d("ProductDetailActivity", "Found matching product: " + p.getName());
                    break;
                }
            }

            if (product == null) {
                android.util.Log.e("ProductDetailActivity", "Product not found with ID: " + productId);
                Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // Convert and format the price
            double convertedPrice = product.getPrice() * exchangeRate;
            product.setConvertedPrice(convertedPrice);
            NumberFormat formatter = NumberFormat.getCurrencyInstance(getLocaleForCurrency(currentCurrency));
            product.setFormattedPrice(formatter.format(convertedPrice));

            // Update UI with product details
            updateUI();
        } catch (Exception e) {
            Log.e(TAG, "Error loading product details", e);
            Toast.makeText(this, "Error loading product details", Toast.LENGTH_SHORT).show();
            finish();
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

    private void updateUI() {
        // Set product image
        ImageView ivProduct = findViewById(R.id.ivProduct);
        Glide.with(this)
                .load(product.getImage())
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.error_image)
                .into(ivProduct);

        // Set product name
        TextView tvProductName = findViewById(R.id.tvProductName);
        tvProductName.setText(product.getName());

        // Set product price
        TextView tvProductPrice = findViewById(R.id.tvProductPrice);
        tvProductPrice.setText(product.getFormattedPrice());

        // Set product rating
        RatingBar rbProductRating = findViewById(R.id.rbProductRating);
        rbProductRating.setRating((float) product.getRating());

        // Set rating count
        TextView tvRatingCount = findViewById(R.id.tvRatingCount);
        int reviewCount = product.getReviews() != null ? product.getReviews().size() : 0;
        tvRatingCount.setText(String.format("(%d ratings)", reviewCount));

        // Set product description
        TextView tvProductDescription = findViewById(R.id.tvProductDescription);
        tvProductDescription.setText(product.getDescription());

        // Update reviews
        if (reviewAdapter != null) {
            reviewAdapter.submitList(product.getReviews());
        }
    }

    private void setupQuantityControls() {
        tvQuantity = findViewById(R.id.tvQuantity);
        MaterialButton btnDecrease = findViewById(R.id.btnDecreaseQuantity);
        MaterialButton btnIncrease = findViewById(R.id.btnIncreaseQuantity);

        btnDecrease.setOnClickListener(v -> {
            if (currentQuantity > 1) {
                currentQuantity--;
                tvQuantity.setText(String.valueOf(currentQuantity));
            }
        });

        btnIncrease.setOnClickListener(v -> {
            currentQuantity++;
            tvQuantity.setText(String.valueOf(currentQuantity));
        });
    }

    private void setupAddToCartButton() {
        MaterialButton btnAddToCart = findViewById(R.id.btnAddToCart);
        btnAddToCart.setOnClickListener(v -> {
            // Add item to cart with the current quantity
            CartManager.getInstance().addItemWithQuantity(product, currentQuantity);
            
            // Show bottom sheet
            BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
            View bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_add_to_cart, null);
            
            // Set up Lottie animation
            LottieAnimationView lottieAnimation = bottomSheetView.findViewById(R.id.lottieAnimation);
            lottieAnimation.setAnimationFromUrl("https://lottie.host/b272ea32-03bd-4e6a-8541-facbbb640cd5/PdoQiyxBvW.lottie");
            lottieAnimation.setSpeed(1f);
            lottieAnimation.setRepeatCount(0); // Don't loop the animation
            lottieAnimation.playAnimation();
            
            // Set confirmation message
            TextView tvConfirmationMessage = bottomSheetView.findViewById(R.id.tvConfirmationMessage);
            tvConfirmationMessage.setText(String.format("%d of %s has been added to cart", currentQuantity, product.getName()));
            
            bottomSheetDialog.setContentView(bottomSheetView);
            bottomSheetDialog.show();
            
            // Dismiss after 3 seconds (1 second for animation + 2 seconds display time)
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (bottomSheetDialog.isShowing()) {
                    bottomSheetDialog.dismiss();
                }
            }, 3000);
        });
    }

    private void setupGoToCartButton() {
        MaterialButton btnGoToCart = findViewById(R.id.btnGoToCart);
        btnGoToCart.setOnClickListener(v -> {
            Intent intent = new Intent(this, CartActivity.class);
            startActivity(intent);
            finish(); // Close the product detail activity
        });
    }

    private void setupReviews() {
        RecyclerView rvReviews = findViewById(R.id.rvReviews);
        rvReviews.setLayoutManager(new LinearLayoutManager(this));
        reviewAdapter = new ReviewAdapterNew(this);
        rvReviews.setAdapter(reviewAdapter);
        
        // Set initial reviews if product is already loaded
        if (product != null && product.getReviews() != null) {
            reviewAdapter.submitList(product.getReviews());
        }
    }

    private String loadJsonFromAsset(String fileName) {
        String json = null;
        try {
            InputStream is = getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException e) {
            Log.e(TAG, "Error loading JSON from asset", e);
        }
        return json;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 