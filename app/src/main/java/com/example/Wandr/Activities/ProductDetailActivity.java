package com.example.Wandr.Activities;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.RatingBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.airbnb.lottie.LottieAnimationView;
import com.example.Wandr.Adapters.ProductImageAdapter;
import com.example.Wandr.Adapters.ReviewAdapter;
import com.example.Wandr.Models.Review;
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public class ProductDetailActivity extends AppCompatActivity {
    private ViewPager2 productImageViewPager;
    private TextView productNameText;
    private TextView productPrice;
    private RatingBar productRating;
    private TextView productDescription;
    private TextView quantityText;
    private ProductImageAdapter imageAdapter;
    private ReviewAdapter reviewAdapter;
    private RecyclerView reviewsRecyclerView;
    private View successLayout;
    private LottieAnimationView cartAnimation;
    private TextView successMessage;
    private int quantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        // Initialize views
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        productImageViewPager = findViewById(R.id.productImageViewPager);
        productNameText = findViewById(R.id.productNameText);
        productPrice = findViewById(R.id.productPrice);
        productRating = findViewById(R.id.productRating);
        productDescription = findViewById(R.id.productDescription);
        quantityText = findViewById(R.id.quantityText);
        reviewsRecyclerView = findViewById(R.id.reviewsRecyclerView);
        MaterialButton decreaseQuantityButton = findViewById(R.id.decreaseQuantityButton);
        MaterialButton increaseQuantityButton = findViewById(R.id.increaseQuantityButton);
        MaterialButton addToCartButton = findViewById(R.id.addToCartButton);
        MaterialButton goToCartButton = findViewById(R.id.goToCartButton);
        successLayout = findViewById(R.id.successLayout);
        cartAnimation = successLayout.findViewById(R.id.cartAnimation);
        successMessage = successLayout.findViewById(R.id.successMessage);

        // Setup cart animation
        cartAnimation.setAnimationFromUrl("https://lottie.host/b272ea32-03bd-4e6a-8541-facbbb640cd5/PdoQiyxBvW.lottie");
        cartAnimation.setSpeed(1f);
        cartAnimation.addAnimatorListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {}

            @Override
            public void onAnimationEnd(Animator animation) {
                // Hide immediately when animation ends
                hideSuccessLayout();
            }

            @Override
            public void onAnimationCancel(Animator animation) {}

            @Override
            public void onAnimationRepeat(Animator animation) {}
        });

        // Setup toolbar
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // Get data from intent
        String name = getIntent().getStringExtra("product_name");
        String price = getIntent().getStringExtra("product_price");
        float rating = getIntent().getFloatExtra("product_rating", 0f);
        String description = getIntent().getStringExtra("product_description");
        ArrayList<String> imageUrls = getIntent().getStringArrayListExtra("product_images");

        // Set data to views
        productNameText.setText(name);
        productPrice.setText(price);
        productRating.setRating(rating);
        productDescription.setText(description);

        // Setup image viewpager
        imageAdapter = new ProductImageAdapter(this);
        productImageViewPager.setAdapter(imageAdapter);
        if (imageUrls != null && !imageUrls.isEmpty()) {
            imageAdapter.setImages(imageUrls);
        }

        // Setup quantity buttons
        decreaseQuantityButton.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                updateQuantityText();
            }
        });

        increaseQuantityButton.setOnClickListener(v -> {
            quantity++;
            updateQuantityText();
        });

        // Setup cart buttons
        addToCartButton.setOnClickListener(v -> {
            // TODO: Implement actual cart functionality
            showAddToCartSuccess();
        });

        // Remove goToCartButton since we removed cart functionality
        goToCartButton.setVisibility(View.GONE);

        // Setup reviews
        setupReviews();
    }

    private void showAddToCartSuccess() {
        // Get screen height
        int screenHeight = getResources().getDisplayMetrics().heightPixels;
        
        // Set the success layout height to half the screen
        successLayout.getLayoutParams().height = screenHeight / 2;
        successLayout.requestLayout();

        // Set success message with product name
        String productName = productNameText.getText().toString();
        String quantityText = quantity == 1 ? "item" : "items";
        successMessage.setText(quantity + " " + quantityText + " of\n" + productName + "\nadded to cart");
        
        // Show success layout
        successLayout.setVisibility(View.VISIBLE);
        successLayout.setAlpha(0f);
        successLayout.setTranslationY(screenHeight / 2);

        // Start animations
        successLayout.animate()
                .alpha(1f)
                .translationY(0)
                .setDuration(400)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        // Start Lottie animation after slide-up
                        cartAnimation.playAnimation();
                    }
                });
    }

    private void hideSuccessLayout() {
        int screenHeight = getResources().getDisplayMetrics().heightPixels;
        successLayout.animate()
                .alpha(0f)
                .translationY(screenHeight / 2)
                .setDuration(300)
                .setInterpolator(new android.view.animation.AccelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        successLayout.setVisibility(View.INVISIBLE);
                        // Reset layout for next time
                        successLayout.setAlpha(1f);
                        successLayout.setTranslationY(0);
                    }
                });
    }

    private void updateQuantityText() {
        quantityText.setText(String.valueOf(quantity));
    }

    private void setupReviews() {
        reviewAdapter = new ReviewAdapter();
        reviewsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        reviewsRecyclerView.setAdapter(reviewAdapter);

        // TODO: Replace with actual reviews from backend
        List<Review> demoReviews = new ArrayList<>();
        demoReviews.add(new Review("John Doe", 4.5f, "Great product! Exactly what I needed.", "2024-03-15"));
        demoReviews.add(new Review("Jane Smith", 5.0f, "Excellent service and fast delivery.", "2024-03-14"));
        demoReviews.add(new Review("Mike Johnson", 4.0f, "Good quality but a bit pricey.", "2024-03-13"));
        
        reviewAdapter.setReviews(demoReviews);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 