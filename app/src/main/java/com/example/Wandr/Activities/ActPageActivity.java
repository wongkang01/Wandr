package com.example.Wandr.Activities;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.RatingBar;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.Wandr.API.API;
import com.example.Wandr.Fragments.CommentPageFragment;
import com.example.Wandr.R;
import com.example.Wandr.Utils.Container;
import com.example.Wandr.Utils.SwipeGestureListener;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.button.MaterialButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.json.JSONArray;


public class ActPageActivity extends AppCompatActivity implements SwipeGestureListener.SwipeCallback {
    private static final String TAG = "ActPageActivity";
    private TextView tvActivityTitle;
    private ImageView ivActivity;
    private ImageButton btnBack;
    private MaterialButton btnLikeBottom;
    private MaterialButton btnShareBottom;
    private MaterialButton btnComment;
    private TextView tvDescription;
    private TextView tvLocation;
    private LinearLayout llTagsContainer;
    private MaterialButton tvTagsLabel;
    private View contentContainer;
    private RatingBar ratingBar;
    private RatingBar priceRatingBar;
    private String activityId;
    private String locationLink;
    private boolean isLiked = false;
    private GestureDetector gestureDetector;
    private GestureDetector doubleTapDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_act_page);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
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

        activityId = getIntent().getStringExtra("activity_id");
        if (activityId == null) {
            Toast.makeText(this, "Invalid activity", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();

        CommentPageFragment commentPageFragment = CommentPageFragment.newInstance(activityId);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.commentsContainer, commentPageFragment)
                .commit();

        setupListeners();
        contentContainer.setVisibility(View.GONE);
//        API api = new API();
//        loadActivityData(api, activityId);

        JSONObject localData = loadActivityFromLocalJson(activityId);
        if (localData != null) {
            displayActivityData(localData);
            contentContainer.setVisibility(View.VISIBLE);
        } else {
            Intent error = new Intent(this, ErrorHandlingPage.class);
            error.putExtra("errorMessage", "404");
            startActivity(error);
            finish();
        }

        gestureDetector = new GestureDetector(this, new SwipeGestureListener(this));
        View rootView = findViewById(R.id.clMain);
        rootView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                v.performClick();
            }
            return gestureDetector.onTouchEvent(event);
        });

        doubleTapDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                toggleLike();
                return true;
            }
        });

        ivActivity.setOnTouchListener((v, event) -> {
            doubleTapDetector.onTouchEvent(event);
            return false;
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
        // Intentionally left empty as per design
    }

    @Override
    public void onSwipeRight() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    private void initViews() {
        ivActivity = findViewById(R.id.ivActivity);
        tvActivityTitle = findViewById(R.id.tvActivityTitle);
        tvLocation = findViewById(R.id.tvLocation);
        llTagsContainer = findViewById(R.id.llTagsContainer);
        contentContainer = findViewById(R.id.contentContainer);
        ratingBar = findViewById(R.id.ratingBar);
        priceRatingBar = findViewById(R.id.priceRatingBar);
        tvDescription = findViewById(R.id.tvDescription);
        btnBack = findViewById(R.id.btnBack);
        btnLikeBottom = findViewById(R.id.btnLikeBottom);
        btnShareBottom = findViewById(R.id.btnShareBottom);
        btnComment = findViewById(R.id.btnComment);
        tvTagsLabel = findViewById(R.id.tvTagsLabel);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        View.OnClickListener likeClickListener = v -> toggleLike();
        btnLikeBottom.setOnClickListener(likeClickListener);

        View.OnClickListener shareClickListener = v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Check out this activity!");
            String shareText = String.format("I found this amazing activity on Wandr: %s\n%s",
                    tvLocation.getText(),
                    tvDescription.getText());
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        };

        btnShareBottom.setOnClickListener(shareClickListener);

        tvLocation.setOnClickListener(v -> {
            if (locationLink != null && !locationLink.isEmpty()) {
                try {
                    Intent mapIntent = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(locationLink));
                    startActivity(mapIntent);
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Could not open map link", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnComment.setVisibility(View.GONE);
    }

//    private void loadActivityData(API api, String activityId) {
//        Container<JSONObject> activity = new Container<>();
//        ExecutorService executor = Executors.newSingleThreadExecutor();
//        Handler handler = new Handler(Looper.getMainLooper());
//        try {
//            executor.execute(new Runnable() {
//                @Override
//                public void run() {
//                    api.getActivityById(activity, activityId);
//                    handler.post(new Runnable() {
//                        @Override
//                        public void run() {
//                            if (!activity.isEmpty()) {
//                                displayActivityData(activity.get());
//                                contentContainer.setVisibility(View.VISIBLE);
//                            } else {
//                                Log.e(TAG, "Failed to load JSON data");
//                                Intent i = new Intent(ActPageActivity.this, ErrorHandlingPage.class);
//                                i.putExtra("errorMessage", "404");
//                                startActivity(i);
//                                finish();
//                                Toast.makeText(getBaseContext(), "Error loading content", Toast.LENGTH_SHORT).show();
//                            }
//                        }
//                    });
//                }
//            });
//        } catch (Exception e) {
//            e.printStackTrace();
//            Log.e(TAG, "Error loading activity data: " + e.getMessage());
//            showError("Error loading activity data");
//        } finally {
//            executor.shutdown();
//        }
//    }

    private void loadActivityData(API api, String activityId) {
        Container<JSONObject> activity = new Container<>();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            // First try to get data from API
            try {
                api.getActivityById(activity, activityId);

                handler.post(() -> {
                    if (!activity.isEmpty()) {
                        // API call successful, display the data
                        displayActivityData(activity.get());
                        contentContainer.setVisibility(View.VISIBLE);
                    } else {
                        // API call failed, try loading from local JSON
                        try {
                            JSONObject localData = loadActivityFromLocalJson(activityId);
                            if (localData != null) {
                                displayActivityData(localData);
                                contentContainer.setVisibility(View.VISIBLE);
                            } else {
                                Log.e(TAG, "Failed to load activity data from both API and local JSON");
                                Intent i = new Intent(ActPageActivity.this, ErrorHandlingPage.class);
                                i.putExtra("errorMessage", "404");
                                startActivity(i);
                                finish();
                                Toast.makeText(getBaseContext(), "Error loading content", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            Log.e(TAG, "Error loading from local JSON: " + ex.getMessage());
                            showError("Error loading activity data");
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Log.e(TAG, "Error loading from API: " + e.getMessage());

                // API exception, try fallback to local JSON
                handler.post(() -> {
                    try {
                        JSONObject localData = loadActivityFromLocalJson(activityId);
                        if (localData != null) {
                            displayActivityData(localData);
                            contentContainer.setVisibility(View.VISIBLE);
                        } else {
                            showError("Activity not found");
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        showError("Error loading activity data");
                    }
                });
            }
        });

        executor.shutdown();
    }

    private JSONObject loadActivityFromLocalJson(String targetActivityId) {
        try {
            String jsonData = loadJSONFromAsset("sample_responses/activity_by_id.json");
            if (jsonData != null) {
                JSONObject json = new JSONObject(jsonData);
                JSONArray activities = json.getJSONArray("data");

                for (int i = 0; i < activities.length(); i++) {
                    JSONObject activity = activities.getJSONObject(i);
                    if (targetActivityId.equals(activity.getString("activity_id"))) {
                        return activity;
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    private String loadJSONFromAsset(String filename) {
        String json = null;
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

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        if (message.equals("Activity not found") || message.equals("Error loading activity data")) {
            finish();
        }
    }

    private void displayActivityData(JSONObject activityData) {
        try {
            String title = activityData.getString("title");
            tvActivityTitle.setText(title);

            String location = activityData.getString("location");
            tvLocation.setText(location);
            locationLink = activityData.getString("location_link");

            String description = activityData.getString("description");
            tvDescription.setText(description);

            float rating = (float) activityData.getDouble("rating");
            ratingBar.setRating(rating);
            ratingBar.setProgressTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.PrimaryYellow)));

            double price = activityData.getDouble("price");
            float priceRating = 1.0f;
            if (price > 0 && price <= 30) {
                priceRating = 1.0f;
            } else if (price > 30 && price <= 60) {
                priceRating = 2.0f;
            } else if (price > 60) {
                priceRating = 3.0f;
            }
            priceRatingBar.setRating(priceRating);

            String thumbnail = activityData.getString("thumbnail");
            Glide.with(this)
                    .load(thumbnail)
                    .centerCrop()
                    .error(R.drawable.placeholder_image)
                    .into(ivActivity);

            // Get tags from JSON
            JSONArray tagsArray = activityData.getJSONArray("tags");
            ArrayList<String> tags = new ArrayList<>();
            for (int i = 0; i < tagsArray.length(); i++) {
                tags.add(tagsArray.getString(i));
            }
            displayTags(tags);

            contentContainer.setVisibility(View.VISIBLE);

        } catch (JSONException e) {
            e.printStackTrace();
            Log.e(TAG, "Error parsing activity data: " + e.getMessage());
            showError("Error parsing activity data");
        }
    }

    private void displayTags(ArrayList<String> tags) throws JSONException {
        llTagsContainer.removeAllViews();
        for (int i = 0; i < tags.size(); i++) {
            String tag = tags.get(i);
            MaterialButton button = new MaterialButton(this);
            button.setText(tag);
            button.setClickable(true);
            button.setFocusable(true);
            button.setBackgroundColor(getResources().getColor(R.color.White));
            button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
            button.setTextColor(getResources().getColor(R.color.SecondaryText));

            button.setOnClickListener(v -> {
                if (button.isSelected()) {
                    button.setBackgroundColor(getResources().getColor(R.color.White));
                    button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
                    button.setTextColor(getResources().getColor(R.color.SecondaryText));
                    button.setSelected(false);
                } else {
                    button.setBackgroundColor(getResources().getColor(R.color.SecondaryBlue));
                    button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
                    button.setTextColor(getResources().getColor(R.color.PrimaryBlue));
                    button.setSelected(true);
                }
            });

            llTagsContainer.addView(button);
        }
    }

    private void toggleLike() {
        isLiked = !isLiked;
        int iconRes = isLiked ? R.drawable.favorite_filled_24px : R.drawable.favorite_24px;
        btnLikeBottom.setIconResource(iconRes);

        btnLikeBottom.animate()
                .scaleX(1.2f)
                .scaleY(1.2f)
                .setDuration(100)
                .withEndAction(() -> {
                    btnLikeBottom.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start();
                })
                .start();
    }
}