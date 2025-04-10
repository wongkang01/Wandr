package com.example.Wandr.Activities;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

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
import com.example.Wandr.Adapters.CommentAdapter;
import com.example.Wandr.Models.Comment;
import com.example.Wandr.R;
import com.example.Wandr.utils.SwipeGestureListener;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ActPageActivity extends AppCompatActivity implements SwipeGestureListener.SwipeCallback {
    private ImageView ivActivity;
    private ImageView ivUserAvatar;
    private TextView tvLocation;
    private String locationLink;
    private LinearLayout llTagsContainer;
    private ImageView[] stars = new ImageView[5];
    private ImageView[] priceIcons = new ImageView[3];
    private TextView tvDescription;
    private ImageButton btnBack;
    private MaterialButton btnLikeBottom;
    private MaterialButton btnShareBottom;
    private View contentContainer;

    private RecyclerView rvComments;
    private List<Comment> commentList = new ArrayList<>();
    private CommentAdapter commentAdapter;
    private String activityId;

    private boolean isLiked = false;
    private GestureDetector gestureDetector;
    private GestureDetector doubleTapDetector;
    private static final int DOUBLE_TAP_TIMEOUT = 300;
    private long lastTapTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_act_page);

        // Set up window insets for the main container
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.clMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Set up window insets for the AppBarLayout
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.ablHeader), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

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
        setupListeners();
        contentContainer.setVisibility(View.GONE);
        loadActivityData();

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
        ivUserAvatar = findViewById(R.id.ivUserAvatar);
        tvLocation = findViewById(R.id.tvLocation);
        llTagsContainer = findViewById(R.id.llTagsContainer);
        contentContainer = findViewById(R.id.contentContainer);
        
        stars[0] = findViewById(R.id.star_1);
        stars[1] = findViewById(R.id.star_2);
        stars[2] = findViewById(R.id.star_3);
        stars[3] = findViewById(R.id.star_4);
        stars[4] = findViewById(R.id.star_5);

        priceIcons[0] = findViewById(R.id.price_icon_1);
        priceIcons[1] = findViewById(R.id.price_icon_2);
        priceIcons[2] = findViewById(R.id.price_icon_3);

        tvDescription = findViewById(R.id.tvDescription);
        btnBack = findViewById(R.id.btnBack);
        btnLikeBottom = findViewById(R.id.btnLikeBottom);
        btnShareBottom = findViewById(R.id.btnShareBottom);

        rvComments = findViewById(R.id.rvComments);
        rvComments.setLayoutManager(new LinearLayoutManager(this));
        rvComments.setNestedScrollingEnabled(false);
        commentAdapter = new CommentAdapter(this, commentList);
        rvComments.setAdapter(commentAdapter);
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
    }

    private void loadActivityData() {
        try {
            JSONObject activityData = loadActivityFromJson();
            if (activityData != null) {
                displayActivityData(activityData);
                contentContainer.setVisibility(View.VISIBLE);
            } else {
                showError("Activity not found");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error loading activity data");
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
            setTitle(title);

            String location = activityData.getString("location");
            tvLocation.setText(location);
            locationLink = activityData.getString("location_link");

            String description = activityData.getString("description");
            tvDescription.setText(description);

            float rating = (float) activityData.getDouble("rating");
            displayRating(rating);

            double price = activityData.getDouble("price");
            displayPrice(price);

            String thumbnail = activityData.getString("thumbnail");
            Glide.with(this)
                .load(thumbnail)
                .centerCrop()
                .error(R.drawable.placeholder_image)
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        Toast.makeText(ActPageActivity.this, "Could not load image", Toast.LENGTH_SHORT).show();
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        return false;
                    }
                })
                .into(ivActivity);

            JSONObject user = activityData.getJSONObject("user");
            String username = user.getString("username");
            String userAvatar = user.optString("avatar", "");
            if (!userAvatar.isEmpty()) {
                Glide.with(this)
                    .load(userAvatar)
                    .circleCrop()
                    .error(R.drawable.person_48px)
                    .into(ivUserAvatar);
            } else {
                ivUserAvatar.setImageResource(R.drawable.person_48px);
            }
            setCircularBackground(ivUserAvatar);

            JSONArray tags = activityData.getJSONArray("tags");
            displayTags(tags);

            if (activityData.has("comments")) {
                JSONArray commentsArray = activityData.getJSONArray("comments");
                displayComments(commentsArray);
            }

            contentContainer.setVisibility(View.VISIBLE);

        } catch (JSONException e) {
            e.printStackTrace();
            showError("Error parsing activity data");
        }
    }

    private void displayRating(float rating) {
        for (int i = 0; i < 5; i++) {
            if (rating >= i + 1) {
                stars[i].setImageResource(R.drawable.star_filled_24px);
            } else if (rating > i && rating < i + 1) {
                stars[i].setImageResource(R.drawable.star_half_24px);
            } else {
                stars[i].setImageResource(R.drawable.star_24px);
            }
        }
    }

    private void displayPrice(double price) {
        int activeColor = ContextCompat.getColor(this, R.color.PrimaryGreen);
        int inactiveColor = ContextCompat.getColor(this, R.color.PrimaryText);

        // Default all to inactive
        for (ImageView icon : priceIcons) {
            icon.setColorFilter(inactiveColor);
        }

        // Activate based on price
        if (price > 0) {
            priceIcons[0].setColorFilter(activeColor);
        }
        if (price > 20) {
            priceIcons[1].setColorFilter(activeColor);
        }
        if (price > 60) {
            priceIcons[2].setColorFilter(activeColor);
        }
    }

    private void displayTags(JSONArray tags) throws JSONException {
        llTagsContainer.removeAllViews();
        for (int i = 0; i < tags.length(); i++) {
            String tag = tags.getString(i);
            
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

    private void displayComments(JSONArray commentsArray) throws JSONException {
        commentList.clear();
        for (int i = 0; i < commentsArray.length(); i++) {
            JSONObject commentObj = commentsArray.getJSONObject(i);
            JSONObject userObj = commentObj.getJSONObject("user");
            
            String commentId = commentObj.optString("comment_id", UUID.randomUUID().toString());
            String userId = userObj.optString("user_id", "");
            String username = userObj.getString("username");
            String commentText = commentObj.getString("comment");
            String timestamp = commentObj.optString("timestamp", "Just now");
            String userAvatarUrl = userObj.optString("avatar", "");

            Comment comment = new Comment(
                commentId,
                userId,
                username,
                commentText,
                timestamp,
                userAvatarUrl
            );
            commentList.add(comment);
        }
        commentAdapter.notifyDataSetChanged();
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