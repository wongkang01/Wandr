package com.example.Wandr.Activities;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;

import com.example.Wandr.Adapters.UserPostsAdapter;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.Comment;
import com.example.Wandr.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import androidx.constraintlayout.widget.ConstraintLayout;

public class SavedActivitiesViewerActivity extends AppCompatActivity implements UserPostsAdapter.OnBookmarkClickListener {
    private static final String TAG = "SavedActivitiesViewerActivity";
    private RecyclerView postsRecyclerView;
    private UserPostsAdapter postsAdapter;
    private List<ActivityItem> savedActivities;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_posts_viewer);
        Log.d(TAG, "onCreate: Activity started");

        // Set up window insets
        View headerLayout = findViewById(R.id.headerLayout);
        ViewCompat.setOnApplyWindowInsetsListener(headerLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                v.getPaddingLeft(),
                systemBars.top + v.getPaddingTop(),
                v.getPaddingRight(),
                v.getPaddingBottom()
            );
            return insets;
        });

        // Get user ID and initial position from intent
        userId = getIntent().getStringExtra("user_id");
        int initialPosition = getIntent().getIntExtra("initial_position", 0);
        if (userId == null) {
            userId = "johndoe"; // Default username for testing
        }
        Log.d(TAG, "Using user ID: " + userId + ", initial position: " + initialPosition);

        // Initialize views
        postsRecyclerView = findViewById(R.id.postsRecyclerView);
        ImageView backButton = findViewById(R.id.backButton);
        TextView usernameTextView = findViewById(R.id.usernameTextView);

        // Set up back button
        backButton.setOnClickListener(v -> finish());

        // Set title to just "Saved Activities"
        usernameTextView.setText("Saved Activities");

        // Initialize empty list and adapter
        savedActivities = new ArrayList<>();
        postsAdapter = new UserPostsAdapter(this, savedActivities, this);
        
        // Set up RecyclerView with LinearLayoutManager
        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        postsRecyclerView.setLayoutManager(layoutManager);
        postsRecyclerView.setAdapter(postsAdapter);
        
        // Add snapping behavior
        SnapHelper snapHelper = new LinearSnapHelper();
        snapHelper.attachToRecyclerView(postsRecyclerView);
        
        // Add smooth scrolling behavior
        postsRecyclerView.setNestedScrollingEnabled(true);
        postsRecyclerView.setHasFixedSize(true);
        postsRecyclerView.setItemAnimator(null); // Disable animations for smoother scrolling
        
        // Add padding to account for system bars
        ViewCompat.setOnApplyWindowInsetsListener(postsRecyclerView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });
        
        Log.d(TAG, "Adapter initialized with empty list");

        // Load saved activities
        loadSavedActivities(initialPosition);
    }

    private void loadSavedActivities(int initialPosition) {
        try {
            Log.d(TAG, "Starting to load saved activities");
            String json = loadJSONFromAsset("sample_responses/activity_by_id.json");
            if (json == null) {
                Log.e(TAG, "Failed to load JSON file");
                return;
            }

            JSONObject jsonObject = new JSONObject(json);
            JSONArray activitiesArray = jsonObject.getJSONArray("data");
            Log.d(TAG, "Found " + activitiesArray.length() + " total activities in JSON");

            List<ActivityItem> loadedActivities = new ArrayList<>();

            for (int i = 0; i < activitiesArray.length(); i++) {
                JSONObject activityObj = activitiesArray.getJSONObject(i);
                JSONArray savedByArray = activityObj.optJSONArray("saved_by");
                JSONObject userObj = activityObj.getJSONObject("user");
                String userUuid = userObj.getString("uuid");
                String username = userObj.getString("username");
                
                if (savedByArray != null) {
                    for (int j = 0; j < savedByArray.length(); j++) {
                        if (savedByArray.getString(j).equals(userId)) {
                            List<String> tags = new ArrayList<>();
                            JSONArray tagsArray = activityObj.getJSONArray("tags");
                            for (int k = 0; k < tagsArray.length(); k++) {
                                tags.add(tagsArray.getString(k));
                            }

                            String thumbnailUrl = activityObj.getString("thumbnail");
                            Log.d(TAG, "Creating activity with thumbnail URL: " + thumbnailUrl);
                            
                            ActivityItem activity = new ActivityItem(
                                activityObj.getString("activity_id"),
                                activityObj.getString("title"),
                                activityObj.getString("description"),
                                activityObj.getDouble("rating"),
                                activityObj.getDouble("price"),
                                username,
                                thumbnailUrl,  // Using the extracted thumbnail URL
                                activityObj.getString("location"),
                                "10:00 AM", // Default time for now
                                tags
                            );
                            
                            // Set likes count
                            activity.setLikes(activityObj.optInt("likes", 0));
                            
                            List<Comment> comments = new ArrayList<>();
                            JSONArray commentsArray = activityObj.optJSONArray("comments");
                            if (commentsArray != null) {
                                for (int k = 0; k < commentsArray.length(); k++) {
                                    JSONObject commentObj = commentsArray.getJSONObject(k);
                                    JSONObject commentUser = commentObj.getJSONObject("user");
                                    Comment comment = new Comment(
                                        UUID.randomUUID().toString(),
                                        commentUser.getString("uuid"),
                                        commentUser.getString("username"),
                                        commentObj.getString("comment"),
                                        String.valueOf(System.currentTimeMillis()),
                                        null
                                    );
                                    comments.add(comment);
                                }
                            }
                            activity.setComments(comments);
                            
                            loadedActivities.add(activity);
                            Log.d(TAG, "Added saved activity: " + activity.getTitle());
                        }
                    }
                }
            }

            Log.d(TAG, "Loaded " + loadedActivities.size() + " saved activities for user " + userId);
            
            // Update the adapter with the loaded activities
            if (loadedActivities.isEmpty()) {
                Log.w(TAG, "No saved activities found for user " + userId);
            } else {
                for (ActivityItem activity : loadedActivities) {
                    Log.d(TAG, String.format("Activity: title=%s, thumbnail=%s", 
                        activity.getTitle(), activity.getThumbnail()));
                }
                postsAdapter.updatePosts(loadedActivities);
                Log.d(TAG, "Adapter updated with " + loadedActivities.size() + " activities");
                
                // Scroll to the initial position after a short delay to ensure the layout is ready
                postsRecyclerView.post(() -> {
                    if (initialPosition < loadedActivities.size()) {
                        LinearLayoutManager layoutManager = (LinearLayoutManager) postsRecyclerView.getLayoutManager();
                        if (layoutManager != null) {
                            layoutManager.scrollToPositionWithOffset(initialPosition, 0);
                            Log.d(TAG, "Scrolled to initial position: " + initialPosition);
                        }
                    }
                });
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading saved activities: " + e.getMessage(), e);
        }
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
            Log.d(TAG, "Successfully loaded JSON file: " + filename);
        } catch (IOException ex) {
            Log.e(TAG, "Error reading JSON file: " + ex.getMessage(), ex);
            return null;
        }
        return json;
    }

    @Override
    public void onBookmarkClick(ActivityItem post, boolean isBookmarked) {
        // Handle bookmark click if needed
    }
} 