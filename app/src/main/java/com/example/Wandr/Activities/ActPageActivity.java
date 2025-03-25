package com.example.Wandr.Activities;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.Wandr.Adapters.CommentAdapter;
import com.example.Wandr.Models.Comment;
import java.util.ArrayList;
import java.util.List;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.Wandr.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class ActPageActivity extends AppCompatActivity {

    private ImageView activityImage;
    private ImageView userAvatar;
    private TextView tvLocation;
    private String locationLink;
    private LinearLayout tagsContainer;
    private RatingBar ratingBar;
    private ImageView[] stars = new ImageView[5];

    private ImageView priceIcon1;
    private ImageView priceIcon2;
    private ImageView priceIcon3;
    private TextView tvDescription;
    private ImageButton btnLike;
    private ImageButton btnShare;
    private ImageButton btnBack;

    private RecyclerView commentsRecyclerView;
    private List<Comment> commentList = new ArrayList<>();
    private CommentAdapter commentAdapter;
    private String activityId;

    private boolean isLiked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_act_page);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Get activity ID from intent
        activityId = getIntent().getStringExtra("activity_id");
        if (activityId == null) {
            // Fallback to activity_1 for testing
            activityId = "activity_1";
        }

        // Initialize views
        initViews();

        // Set up click listeners
        setupListeners();

        // Load activity data
        loadActivityData();
    }

    private void initViews() {
        activityImage = findViewById(R.id.activity_image);
        userAvatar = findViewById(R.id.user_avatar);
        userAvatar.setImageResource(R.drawable.person_48px);
        tvLocation = findViewById(R.id.tv_location);
        tagsContainer = findViewById(R.id.tags_container);
        //for ratings bar
        stars[0] = findViewById(R.id.star_1);
        stars[1] = findViewById(R.id.star_2);
        stars[2] = findViewById(R.id.star_3);
        stars[3] = findViewById(R.id.star_4);
        stars[4] = findViewById(R.id.star_5);
        // for price bar
        priceIcon1 = findViewById(R.id.price_icon_1);
        priceIcon2 = findViewById(R.id.price_icon_2);
        priceIcon3 = findViewById(R.id.price_icon_3);

        tvDescription = findViewById(R.id.tv_description);
        btnLike = findViewById(R.id.btn_like);
        btnShare = findViewById(R.id.btn_share);
        btnBack = findViewById(R.id.btn_back);
        tvLocation = findViewById(R.id.tv_location);

        commentsRecyclerView = findViewById(R.id.comments_recycler_view);
        commentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        commentsRecyclerView.setNestedScrollingEnabled(false);
        commentAdapter = new CommentAdapter(commentList);
        commentsRecyclerView.setAdapter(commentAdapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnLike.setOnClickListener(v -> {
            isLiked = !isLiked;
            btnLike.setImageResource(isLiked ?
                    R.drawable.favorite_filled_24px : R.drawable.favoritel_24px);
            // TODO: Send like status to server
        });

        btnShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Check out this activity!");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "I found this amazing activity on Wandr: " +
                    tvLocation.getText());
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });

        btnBack.setOnClickListener(v -> finish());

        // Add location click listener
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
            // Load JSON data from assets (in a real app, this would come from an API)
            JSONObject activityData = loadActivityFromJson();

            if (activityData != null) {
                displayActivityData(activityData);
            } else {
                Toast.makeText(this, "Activity not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading activity data", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private JSONObject loadActivityFromJson() {
        try {
            // In a real app, this would be an API call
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
            // Set title
            String title = activityData.getString("title");
            setTitle(title);

            // Set location
            String location = activityData.getString("location");
            tvLocation.setText(location);

            // Store location link for click handler
            locationLink = activityData.getString("location_link");

            // Make location text look clickable
            tvLocation.setTextColor(ContextCompat.getColor(this, R.color.PrimaryText));
//            tvLocation.setPaintFlags(tvLocation.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);


            // Set description
            String description = activityData.getString("description");
            tvDescription.setText(description);

            // Set rating
            float rating = (float) activityData.getDouble("rating");
            displayRating(rating);

            // Set price
            double price = activityData.getDouble("price");
            displayPrice(price);

            // Load image from URL
            String thumbnail = activityData.getString("thumbnail");
            loadImage(thumbnail, activityImage);

//            activityImage.setImageResource(R.drawable.eiffel_tower); for testing


            // Load user avatar
            JSONObject user = activityData.getJSONObject("user");
            String username = user.getString("username");
            // Set avatar - in a real app, you'd load from URL
            // For now just set a placeholder
            setCircularBackground(userAvatar);

            // Set tags
            JSONArray tags = activityData.getJSONArray("tags");
            displayTags(tags);

            // Load comments
            if (activityData.has("comments")) {
                JSONArray commentsArray = activityData.getJSONArray("comments");
                displayComments(commentsArray);
            }

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error parsing activity data", Toast.LENGTH_SHORT).show();
        }

    }

    private void displayRating(float rating) {
        for (int i = 0; i < 5; i++) {
            if (rating >= i + 1) {
                // Full star
                stars[i].setImageResource(R.drawable.star_filled_24px);
            } else if (rating > i && rating < i + 1) {
                // Half star
                stars[i].setImageResource(R.drawable.star_half_24px);
            } else {
                // Empty star
                stars[i].setImageResource(R.drawable.star_24px);
            }
        }
    }

    private void displayPrice(double price) {
        // Set color based on price range
        int activeColor = ContextCompat.getColor(this, R.color.PrimaryGreen);
        int inactiveColor = ContextCompat.getColor(this, R.color.PrimaryText);

        // Default all to inactive
        priceIcon1.setColorFilter(inactiveColor);
        priceIcon2.setColorFilter(inactiveColor);
        priceIcon3.setColorFilter(inactiveColor);

        // Activate based on price
        if (price > 0) {
            priceIcon1.setColorFilter(activeColor);
        }

        if (price > 20) {
            priceIcon2.setColorFilter(activeColor);
        }

        if (price > 60) {
            priceIcon3.setColorFilter(activeColor);
        }
    }

    private void displayTags(JSONArray tags) throws JSONException {
        tagsContainer.removeAllViews();

        for (int i = 0; i < tags.length(); i++) {
            String tag = tags.getString(i);
            TextView tagView = new TextView(this);

            // Set tag styling
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 16, 0);
            tagView.setLayoutParams(params);

            tagView.setText(tag.substring(0, 1).toUpperCase() + tag.substring(1));
            tagView.setTextColor(ContextCompat.getColor(this, R.color.PrimaryText));
            tagView.setPadding(24, 8, 24, 8);

//            // Create a background shape for the tag
//            GradientDrawable shape = new GradientDrawable();
//            shape.setCornerRadius(20);
//            shape.setColor(ContextCompat.getColor(this, R.color.PrimaryPurple));
//            tagView.setBackground(shape);
            tagView.setBackground(ContextCompat.getDrawable(this, R.drawable.tag_background));


            tagsContainer.addView(tagView);
        }
    }

    private void displayComments(JSONArray commentsArray) throws JSONException {
        commentList.clear();

        for (int i = 0; i < commentsArray.length(); i++) {
            JSONObject commentObj = commentsArray.getJSONObject(i);
            JSONObject userObj = commentObj.getJSONObject("user");

            String username = userObj.getString("username");
            String commentText = commentObj.getString("comment");

            Comment comment = new Comment(username, commentText);
            commentList.add(comment);
        }

        commentAdapter.notifyDataSetChanged();
    }

    private void loadImage(String imageUrl, ImageView imageView) {
        Glide.with(this)
                .load(imageUrl)
                .centerCrop()
                .into(imageView);
    }

    private void setCircularBackground(ImageView imageView) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(ContextCompat.getColor(this, R.color.White));
        imageView.setBackground(shape);
        imageView.setClipToOutline(true);
    }
}