package com.example.Wandr.Activities;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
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

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.example.Wandr.API.API;
import com.example.Wandr.Adapters.CommentAdapter;
import com.example.Wandr.Fragments.CommentPageFragment;
import com.example.Wandr.Models.Comment;
import com.example.Wandr.R;
import com.example.Wandr.Utils.Container;
import com.example.Wandr.config.AppConfig;
import com.example.Wandr.Utils.SwipeGestureListener;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ActPageActivity extends AppCompatActivity implements SwipeGestureListener.SwipeCallback {
    private static final String TAG = "ActPageActivity";
    private TextView tvActivityTitle;

    private ImageView ivActivity;
    private ImageButton btnBack;
    private MaterialButton btnLikeBottom;
    private MaterialButton btnShareBottom;
    private MaterialButton btnComment;
    private ImageView ivUserAvatar;
    private TextView tvDescription;
    private TextView tvLocation;
    private LinearLayout llTagsContainer;
    private MaterialButton tvTagsLabel;
    private View contentContainer;
    private RatingBar ratingBar;
    private RatingBar priceRatingBar;


    //    private ImageView[] stars = new ImageView[5];
    private ImageView[] priceIcons = new ImageView[3];
    private String activityId;
    private String locationLink;
    private boolean isLiked = false;
    private static final int DOUBLE_TAP_TIMEOUT = 300;
    private long lastTapTime = 0;

    private GestureDetector gestureDetector;
    private GestureDetector doubleTapDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_act_page);

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            // Set up window insets for the main container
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
            int appBarColor = ContextCompat.getColor(this, R.color.White); // Replace with your AppBarLayout color
            getWindow().setStatusBarColor(appBarColor);
            // Set up window insets for the main container
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.clMain), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
                return insets;
            });
        }


        // Set up window insets for the AppBarLayout
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.ablHeader), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(0, systemBars.top, 0, 0);
//            return insets;
//        });

        // Set up window insets for the toolbar's content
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

        // Load comments fragment
        if (savedInstanceState == null) {
            CommentPageFragment commentPageFragment = CommentPageFragment.newInstance(activityId);
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.commentsContainer, commentPageFragment)
                    .commit();
        }

        setupListeners();
        contentContainer.setVisibility(View.GONE);
        API api = new API();
        loadActivityData(api, activityId);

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
        // Not needed for this implementation
    }

    @Override
    public void onSwipeRight() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    private void initViews() {
        ivActivity = findViewById(R.id.ivActivity);
//        ivUserAvatar = findViewById(R.id.ivUserAvatar);
        tvActivityTitle = findViewById(R.id.tvActivityTitle);
        tvLocation = findViewById(R.id.tvLocation);
        llTagsContainer = findViewById(R.id.llTagsContainer);
        contentContainer = findViewById(R.id.contentContainer);
        ratingBar = findViewById(R.id.ratingBar);
        priceRatingBar = findViewById(R.id.priceRatingBar);



//        stars[0] = findViewById(R.id.star_1);
//        stars[1] = findViewById(R.id.star_2);
//        stars[2] = findViewById(R.id.star_3);
//        stars[3] = findViewById(R.id.star_4);
//        stars[4] = findViewById(R.id.star_5);

//        priceIcons[0] = findViewById(R.id.price_icon_1);
//        priceIcons[1] = findViewById(R.id.price_icon_2);
//        priceIcons[2] = findViewById(R.id.price_icon_3);

        tvDescription = findViewById(R.id.tvDescription);
        btnBack = findViewById(R.id.btnBack);
        btnLikeBottom = findViewById(R.id.btnLikeBottom);
        btnShareBottom = findViewById(R.id.btnShareBottom);
        btnComment = findViewById(R.id.btnComment);
        tvTagsLabel = findViewById(R.id.tvTagsLabel);

        setupListeners();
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

        // Add comment button click listener
        btnComment.setVisibility(View.GONE); // Hide comment button since comments are shown directly
    }

    private void loadActivityData(API api, String activityId) {
        Container<JSONObject> activity = new Container<>();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        try {
            executor.execute(new Runnable() {
                @Override
                public void run() {
                    api.getActivityById(activity, activityId);
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (!activity.isEmpty()) {
                                displayActivityData(activity.get());
                                contentContainer.setVisibility(View.VISIBLE);
                            } else {
                                Log.e(TAG, "Failed to load JSON data");
                                Toast.makeText(getBaseContext(), "Error loading content", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG, "Error loading activity data: " + e.getMessage());
            showError("Error loading activity data");
        } finally {
            executor.shutdown();
        }
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        if (message.equals("Activity not found") || message.equals("Error loading activity data")) {
            finish();
        }
    }

    private JSONObject loadActivityFromJson() {
        try {
            String jsonData = loadJSONFromAsset("sample_responses/activity_by_id.json");
            if (jsonData != null) {
                JSONObject json = new JSONObject(jsonData);
                JSONArray activities = json.getJSONArray("data");

                for (int i = 0; i < activities.length(); i++) {
                    JSONObject activity = activities.getJSONObject(i);
                    if (activityId.equals(activity.getString("activity_id"))) {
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

    private void displayActivityData(JSONObject activityData) {
        try {
            String title = activityData.getString("title");
            tvActivityTitle.setText(title);

            String location = activityData.getString("location");
            tvLocation.setText(location);
            locationLink = activityData.getString("locationLink");

            String description = activityData.getString("description");
            tvDescription.setText(description);

            float rating = (float) 4.9;
            displayRating(rating);

            double price = activityData.getDouble("price");
            displayPrice(price);

            String thumbnail = activityData.getString("thumbnail");
            Glide.with(this)
                    .load(thumbnail)
                    .centerCrop()
                    .error(R.drawable.placeholder_image)
                    .into(ivActivity);

            JSONObject user = activityData.getJSONObject("createdBy");
            String username = user.getString("userName");
//            String userAvatar = user.optString("avatar", "");
//            if (!userAvatar.isEmpty()) {
//                Glide.with(this)
//                        .load(userAvatar)
//                        .circleCrop()
//                        .error(R.drawable.person_48px)
//                        .into(ivUserAvatar);
//            } else {
//                ivUserAvatar.setImageResource(R.drawable.person_48px);
//            }
//            setCircularBackground(ivUserAvatar);

//            JSONArray tags = activityData.getJSONArray("tags");
            ArrayList<String> tags = new ArrayList<>(List.of("Adventure", "Nature", "Culture"));

            displayTags(tags);

            contentContainer.setVisibility(View.VISIBLE);

        } catch (JSONException e) {
            e.printStackTrace();
            Log.e(TAG, "Error parsing activity data: " + e.getMessage());
            showError("Error parsing activity data");
        }
    }

    private void displayRating(float rating) {
        ratingBar.setRating(rating);
//        for (int i = 0; i < 5; i++) {
//            if (rating >= i + 1) {
//                stars[i].setImageResource(R.drawable.star_filled_24px);
//            } else if (rating > i && rating < i + 1) {
//                stars[i].setImageResource(R.drawable.star_half_24px);
//            } else {
//                stars[i].setImageResource(R.drawable.star_24px);
//            }
//        }
    }

    private void displayPrice(double price) {
        // Convert price to rating (1-3)
        float priceRating = 1.0f; // Default to 1

        if (price > 0 && price <= 30) {
            priceRating = 1.0f;
        } else if (price > 30 && price <= 60) {
            priceRating = 2.0f;
        } else if (price > 60) {
            priceRating = 3.0f;
        }

        priceRatingBar.setRating(priceRating);
    }

    private void displayTags(ArrayList<String> tags) throws JSONException {
        llTagsContainer.removeAllViews();
        for (int i = 0; i < tags.size(); i++) {
            String tag = tags.get(i);

            // Create a MaterialButton instead of a Chip
            MaterialButton button = new MaterialButton(this);
            button.setText(tag);
            button.setClickable(true);
            button.setFocusable(true);

            // Set initial appearance
            button.setBackgroundColor(getResources().getColor(R.color.White));
            button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
            button.setTextColor(getResources().getColor(R.color.SecondaryText));

            // Add click listener
            button.setOnClickListener(v -> {
                if (button.isSelected()) {
                    // Deselect the button
                    button.setBackgroundColor(getResources().getColor(R.color.White));
                    button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
                    button.setTextColor(getResources().getColor(R.color.SecondaryText));
                    button.setSelected(false);
                } else {
                    // Select the button
                    button.setBackgroundColor(getResources().getColor(R.color.SecondaryBlue));
                    button.setStrokeColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
                    button.setTextColor(getResources().getColor(R.color.PrimaryBlue));
                    button.setSelected(true);
                }
            });

            llTagsContainer.addView(button);
        }
    }

    private void setCircularBackground(ImageView imageView) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(ContextCompat.getColor(this, R.color.White));
        imageView.setBackground(shape);
        imageView.setClipToOutline(true);
    }

    private void toggleLike() {
        isLiked = !isLiked;
        int iconRes = isLiked ? R.drawable.favorite_filled_24px : R.drawable.favorite_24px;
        btnLikeBottom.setIconResource(iconRes);

        // Add animation for like action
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