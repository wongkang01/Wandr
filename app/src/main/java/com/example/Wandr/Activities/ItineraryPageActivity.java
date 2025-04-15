package com.example.Wandr.Activities;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.RatingBar;
import android.widget.LinearLayout;


import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.button.MaterialButton;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.example.Wandr.R;
import com.example.Wandr.Utils.SwipeGestureListener;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class ItineraryPageActivity extends AppCompatActivity implements SwipeGestureListener.SwipeCallback {
    private static final String TAG = "ItineraryPageActivity";

    private TextView tvItineraryTitle;
    private ImageView ivItineraryHeader;
    private TextView tvLocation;
    private TextView tvTagsTitle;
    private LinearLayout llTagsContainer;
    private TextView tvDescriptionTitle;
    private ImageView[] stars = new ImageView[5];

    private RatingBar ratingBar;
    private RatingBar priceRatingBar;

    private TextView tvPriceIndicator;
    private MaterialButton btnLike;
    private MaterialButton btnShare;
    private MaterialButton btnAdd;
    private ImageButton btnBack;
    private ConstraintLayout clTimelineContainer;
    private View contentContainer;

    private String itineraryId;
    private boolean isLiked = false;
    private GestureDetector gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_itinerary_page);

//        // Set status bar color to white
//        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
//        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
//        getWindow().setStatusBarColor(Color.WHITE);
//        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
//
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.clMain), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
//            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
//            return insets;
//        });

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.clMain), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        } else {
            Log.d(TAG, "Setting up window insets for pre-Vanilla Ice Cream devices");
            CollapsingToolbarLayout appbar = findViewById(R.id.ctlHeader);
            ViewGroup.LayoutParams params = appbar.getLayoutParams();
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            int appBarColor = ContextCompat.getColor(this, R.color.White);
            getWindow().setStatusBarColor(appBarColor);
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.clMain), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        View toolbarContent = ((androidx.appcompat.widget.Toolbar) findViewById(R.id.toolbar)).getChildAt(0);
        if (toolbarContent != null) {
            ViewCompat.setOnApplyWindowInsetsListener(toolbarContent, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(0, systemBars.top, 0, 0);
                return insets;
            });
        }

        itineraryId = getIntent().getStringExtra("itinerary_id");
        if (itineraryId == null) {
            // For testing purposes, use a default itinerary ID
            itineraryId = "itinerary_123";
        }

        initViews();
        setupListeners();
        contentContainer.setVisibility(View.GONE);
        loadItineraryData();

        gestureDetector = new GestureDetector(this, new SwipeGestureListener(this));
        View rootView = findViewById(R.id.clMain);
        rootView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                v.performClick();
            }
            return gestureDetector.onTouchEvent(event);
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }
        });
    }

    @Override
    public void onSwipeLeft() {
        // Not needed for this implementation
    }

    @Override
    public void onSwipeRight() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    private void initViews() {
        tvItineraryTitle = findViewById(R.id.tvItineraryTitle);
        ivItineraryHeader = findViewById(R.id.ivItineraryHeader);
//        tvLocation = findViewById(R.id.tvLocation);
        llTagsContainer = findViewById(R.id.llTagsContainer); // Now a LinearLayout instead of ChipGroup
        tvTagsTitle = findViewById(R.id.tvTagsTitle);
        tvDescriptionTitle = findViewById(R.id.tvDescriptionTitle);
        contentContainer = findViewById(R.id.contentContainer);
        clTimelineContainer = findViewById(R.id.clTimelineContainer);

//        stars[0] = findViewById(R.id.star_1);
//        stars[1] = findViewById(R.id.star_2);
//        stars[2] = findViewById(R.id.star_3);
//        stars[3] = findViewById(R.id.star_4);
//        stars[4] = findViewById(R.id.star_5);
        ratingBar = findViewById(R.id.ratingBar);

        priceRatingBar = findViewById(R.id.priceRatingBar);


//        tvPriceIndicator = findViewById(R.id.tvPriceIndicator);
        btnLike = findViewById(R.id.btnLike);
        btnShare = findViewById(R.id.btnShare);
        btnAdd = findViewById(R.id.btnAdd);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        btnLike.setOnClickListener(v -> toggleLike());

        btnShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Check out this itinerary!");
            String shareText = String.format("I found this amazing itinerary on Wandr: %s",
                    tvItineraryTitle.getText());
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });

        btnAdd.setOnClickListener(v -> {
            Toast.makeText(this, "Add to Favorites", Toast.LENGTH_SHORT).show();
            // Implement add to favorites functionality
        });
    }

    private void loadItineraryData() {
        try {
            JSONObject itineraryData = loadItineraryFromJson();
            if (itineraryData != null) {
                displayItineraryData(itineraryData);
                contentContainer.setVisibility(View.VISIBLE);
            } else {
                showError("Itinerary not found");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error loading itinerary data");
        }
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        if (message.equals("Itinerary not found") || message.equals("Error loading itinerary data")) {
            finish();
        }
    }

    private JSONObject loadItineraryFromJson() {
        try {
            String jsonData = loadJSONFromAsset("sample_responses/itinerary_by_id.json");
            if (jsonData != null) {
                JSONObject json = new JSONObject(jsonData);
                JSONArray itineraries = json.getJSONArray("data");

                for (int i = 0; i < itineraries.length(); i++) {
                    JSONObject itinerary = itineraries.getJSONObject(i);
                    if (itineraryId.equals(itinerary.getString("itinerary_id"))) {
                        return itinerary;
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    private String loadJSONFromAsset(String filename) {
        String json;
        try {
            InputStream is = getAssets().open(filename);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
        return json;
    }


    // Inside the displayItineraryData method
    private void displayItineraryData(JSONObject itineraryData) {
        try {
            // Set title
            String title = itineraryData.getString("title");
            tvItineraryTitle.setText(title);

            // Load thumbnail image
            String thumbnail = itineraryData.getString("thumbnail");
            Glide.with(this)
                    .load(thumbnail)
                    .centerCrop()
                    .error(R.drawable.placeholder_image)
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                            Toast.makeText(ItineraryPageActivity.this, "Could not load image", Toast.LENGTH_SHORT).show();
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                            return false;
                        }
                    })
                    .into(ivItineraryHeader);

            // Set description
            String description = itineraryData.getString("description");
            tvDescriptionTitle.setText(description);

            // Set rating
            float rating = (float) itineraryData.getDouble("rating");
            displayRating(rating);

            // Set price indicator
//            String priceRange = itineraryData.getString("price_rage");
//            tvPriceIndicator.setText(priceRange);
            // Set price rating based on price_rage string
            String priceRange = itineraryData.getString("price_rage");
            displayPrice(priceRange);

            // Set tags
            JSONArray tags = itineraryData.getJSONArray("tags");
            displayTags(tags);

            // Display timeline (days and activities)
            if (itineraryData.has("timeline")) {
                JSONArray timeline = itineraryData.getJSONArray("timeline");
                displayTimeline(timeline);
            }

            contentContainer.setVisibility(View.VISIBLE);

        } catch (JSONException e) {
            e.printStackTrace();
            showError("Error parsing itinerary data");
        }
    }

    private void displayRating(float rating) {
//        for (int i = 0; i < 5; i++) {
//            if (rating >= i + 1) {
//                stars[i].setImageResource(R.drawable.star_filled_24px);
//            } else if (rating > i && rating < i + 1) {
//                stars[i].setImageResource(R.drawable.star_half_24px);
//            } else {
//                stars[i].setImageResource(R.drawable.star_24px);
//            }
//        }
        ratingBar.setRating(rating);
    }
private void displayPrice(String priceRange) {
    float priceRating = 1.0f; // Default to 1 (lowest price rating)

    if (priceRange != null && !priceRange.isEmpty()) {
        // Count the number of $ symbols
        int dollarCount = priceRange.length() - priceRange.replace("$", "").length();

        // Map to a 3-star rating
        if (dollarCount <= 1) {
            priceRating = 1.0f;
        } else if (dollarCount == 2) {
            priceRating = 2.0f;
        } else { // 3 or more $ symbols
            priceRating = 3.0f;
        }
    }

    priceRatingBar.setRating(priceRating);
}


//    private void displayTags(JSONArray tags) throws JSONException {
//        llTagsContainer.removeAllViews();
//        for (int i = 0; i < tags.length(); i++) {
//            String tag = tags.getString(i);
//            Chip chip = new Chip(this);
//            chip.setText(capitalize(tag));
//            chip.setClickable(false);
//            chip.setFocusable(false);
//            llTagsContainer.addView(chip);
//        }
//    }
    private void displayTags(JSONArray tags) throws JSONException {
        llTagsContainer.removeAllViews();

        for (int i = 0; i < tags.length(); i++) {
            String tag = tags.getString(i);

            // Create a MaterialButton
            MaterialButton button = new MaterialButton(this);
            button.setText(capitalize(tag));
            button.setClickable(true);
            button.setFocusable(true);

            // Set appearance
            button.setBackgroundColor(getResources().getColor(R.color.White));
            button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
            button.setStrokeWidth(1);
            button.setTextColor(getResources().getColor(R.color.SecondaryText));

            // Add margins
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 16, 0);
            button.setLayoutParams(params);

            // Add to container
            llTagsContainer.addView(button);
        }
    }

    // Helper method to capitalize tag text
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

   private void displayTimeline(JSONArray timeline) {
        try {
            // Clear existing views
            clTimelineContainer.removeAllViews();

            // Add a title for the timeline section
            TextView sectionTitle = new TextView(this);
            sectionTitle.setId(View.generateViewId());
            sectionTitle.setText("Daily Activities");
            sectionTitle.setTextAppearance(R.style.SectionHeader); // Use your existing style
            sectionTitle.setPadding(0, 16, 0, 16); // Add some padding

            ConstraintLayout.LayoutParams sectionParams = new ConstraintLayout.LayoutParams(
                    ConstraintLayout.LayoutParams.MATCH_PARENT,
                    ConstraintLayout.LayoutParams.WRAP_CONTENT
            );
            clTimelineContainer.addView(sectionTitle, sectionParams);

            ConstraintSet constraintSet = new ConstraintSet();
            constraintSet.clone(clTimelineContainer);
            constraintSet.connect(sectionTitle.getId(), ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, 0);
            constraintSet.connect(sectionTitle.getId(), ConstraintSet.TOP, ConstraintSet.PARENT_ID, ConstraintSet.TOP, 0);
            constraintSet.connect(sectionTitle.getId(), ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 0);
            constraintSet.applyTo(clTimelineContainer);

            // Track the last added view to establish proper constraints
            int lastViewId = sectionTitle.getId();

            // Process each day in the timeline
            for (int i = 0; i < timeline.length(); i++) {
                JSONObject dayObj = timeline.getJSONObject(i);
                int dayNumber = dayObj.getInt("day");
                JSONArray activities = dayObj.getJSONArray("activities");

                // Create a day header
                TextView dayHeader = new TextView(this);
                dayHeader.setId(View.generateViewId());
                dayHeader.setText(String.format("Day %d", dayNumber));
                dayHeader.setTextSize(16);
                dayHeader.setTextAppearance(R.style.SectionHeader);
                dayHeader.setPadding(0, 24, 0, 8);

                ConstraintLayout.LayoutParams dayParams = new ConstraintLayout.LayoutParams(
                        ConstraintLayout.LayoutParams.MATCH_PARENT,
                        ConstraintLayout.LayoutParams.WRAP_CONTENT
                );
                clTimelineContainer.addView(dayHeader, dayParams);

                // Set constraints for day header
                constraintSet.clone(clTimelineContainer);
                constraintSet.connect(dayHeader.getId(), ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, 0);
                constraintSet.connect(dayHeader.getId(), ConstraintSet.TOP, lastViewId, ConstraintSet.BOTTOM, 16);
                constraintSet.applyTo(clTimelineContainer);

                lastViewId = dayHeader.getId();

                // Create activity cards for this day
                for (int j = 0; j < activities.length(); j++) {
                    JSONObject activity = activities.getJSONObject(j);
                    String activityId = activity.getString("activity_id");
                    String activityTitle = activity.getString("title");
                    String thumbnailUrl = activity.getString("thumbnail");

                    // Create a CardView for the activity
                    CardView activityCard = new CardView(this);
                    activityCard.setId(View.generateViewId());
                    activityCard.setRadius(dpToPx(16));
                    activityCard.setCardElevation(0);
                    activityCard.setUseCompatPadding(false);

                    int cardHeight = dpToPx(60);

                    // Create main layout inside card
                    ConstraintLayout cardInnerLayout = new ConstraintLayout(this);
                    cardInnerLayout.setLayoutParams(new ConstraintLayout.LayoutParams(
                            ConstraintLayout.LayoutParams.MATCH_PARENT,
                            ConstraintLayout.LayoutParams.MATCH_PARENT));

                    // Create and add image view
                    ImageView imageView = new ImageView(this);
                    imageView.setId(View.generateViewId());
                    imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

                    ConstraintLayout.LayoutParams imageParams = new ConstraintLayout.LayoutParams(
                            ConstraintLayout.LayoutParams.MATCH_PARENT,
                            ConstraintLayout.LayoutParams.MATCH_PARENT);
                    cardInnerLayout.addView(imageView, imageParams);

                    // Load image with Glide
                    Glide.with(this)
                            .load(thumbnailUrl)
                            .centerCrop()
                            .error(R.drawable.placeholder_image)
                            .into(imageView);

                    // Create and add text view
                    TextView titleView = new TextView(this);
                    titleView.setId(View.generateViewId());
                    titleView.setText(activityTitle);
                    titleView.setTextColor(android.graphics.Color.WHITE);
                    titleView.setShadowLayer(3, 1, 1, android.graphics.Color.BLACK);
                    titleView.setTextSize(16);
                    titleView.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

                    ConstraintLayout.LayoutParams textParams = new ConstraintLayout.LayoutParams(
                            ConstraintLayout.LayoutParams.MATCH_PARENT,
                            ConstraintLayout.LayoutParams.WRAP_CONTENT);
                    cardInnerLayout.addView(titleView, textParams);

                    // Set constraints for the text to be at the bottom of the card
                    ConstraintSet cardConstraintSet = new ConstraintSet();
                    cardConstraintSet.clone(cardInnerLayout);
                    cardConstraintSet.connect(titleView.getId(), ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM, 0);
                    cardConstraintSet.connect(titleView.getId(), ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, 0);
                    cardConstraintSet.connect(titleView.getId(), ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 0);
                    cardConstraintSet.applyTo(cardInnerLayout);

                    activityCard.addView(cardInnerLayout);

                    // Set card size and add to parent
                    ConstraintLayout.LayoutParams cardParams = new ConstraintLayout.LayoutParams(
                            ConstraintLayout.LayoutParams.MATCH_PARENT,
                            cardHeight);
                    cardParams.topMargin = dpToPx(16); // Add spacing between cards
                    clTimelineContainer.addView(activityCard, cardParams);

                    // Set constraints for the card
                    constraintSet.clone(clTimelineContainer);
                    constraintSet.connect(activityCard.getId(), ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, 0);
                    constraintSet.connect(activityCard.getId(), ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 0);
                    constraintSet.connect(activityCard.getId(), ConstraintSet.TOP, lastViewId, ConstraintSet.BOTTOM, dpToPx(8));
                    constraintSet.applyTo(clTimelineContainer);

                    // Make the card clickable to open activity details
                    final String finalActivityId = activityId;
                    activityCard.setOnClickListener(v -> {
                        Intent intent = new Intent(ItineraryPageActivity.this, ActPageActivity.class);
                        intent.putExtra("activity_id", finalActivityId);
                        startActivity(intent);
                    });

                    // Update the last view ID
                    lastViewId = activityCard.getId();
                }
            }

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error displaying timeline", Toast.LENGTH_SHORT).show();
        }
    }

    // Helper method to convert dp to pixels
    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    private CardView createActivityCard(String title, String imageUrl) {
        // Inflate activity card layout
        View cardView = LayoutInflater.from(this).inflate(R.layout.item_timeline_activity, null);

        // Find views in the inflated layout
        CardView card = cardView.findViewById(R.id.cvActivity);
        ImageView imageView = cardView.findViewById(R.id.ivActivityThumbnail);
        TextView titleView = cardView.findViewById(R.id.tvActivityTitle);

        // Set title
        titleView.setText(title);

        // Load image
        Glide.with(this)
                .load(imageUrl)
                .centerCrop()
                .error(R.drawable.placeholder_image)
                .into(imageView);

        // Return the card view
        return card;
    }

//    private void toggleLike() {
//        isLiked = !isLiked;
//        int iconRes = isLiked ? R.drawable.favorite_filled_24px : R.drawable.favorite_24px;
//        btnLike.setImageResource(iconRes);
//
//        // Add animation for like action
//        btnLike.animate()
//                .scaleX(1.2f)
//                .scaleY(1.2f)
//                .setDuration(100)
//                .withEndAction(() -> {
//                    btnLike.animate()
//                            .scaleX(1f)
//                            .scaleY(1f)
//                            .setDuration(100)
//                            .start();
//                })
//                .start();
//    }
    private void toggleLike() {
        isLiked = !isLiked;
        int iconRes = isLiked ? R.drawable.favorite_filled_24px : R.drawable.favorite_24px;
        btnLike.setIconResource(iconRes);  // Use setIconResource instead of setImageResource

        // Add animation for like action
        btnLike.animate()
                .scaleX(1.2f)
                .scaleY(1.2f)
                .setDuration(100)
                .withEndAction(() -> {
                    btnLike.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start();
                })
                .start();
    }


}
