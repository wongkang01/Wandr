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

public class UserPostsViewerActivity extends AppCompatActivity implements UserPostsAdapter.OnBookmarkClickListener {
    private static final String TAG = "UserPostsViewerActivity";
    private RecyclerView postsRecyclerView;
    private UserPostsAdapter postsAdapter;
    private List<ActivityItem> userPosts;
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

        // Set title to just "Posts"
        usernameTextView.setText("Posts");

        // Initialize empty list and adapter
        userPosts = new ArrayList<>();
        postsAdapter = new UserPostsAdapter(this, userPosts, this);
        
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

        // Load user posts
        loadUserPosts(initialPosition);
    }

    private void loadUserPosts(int initialPosition) {
        try {
            Log.d(TAG, "Starting to load user posts");
            String json = loadJSONFromAsset("sample_responses/activities.json");
            if (json == null) {
                Log.e(TAG, "Failed to load JSON file");
                return;
            }
            Log.d(TAG, "Successfully loaded JSON file");

            JSONObject jsonObject = new JSONObject(json);
            JSONArray activitiesArray = jsonObject.getJSONArray("data");
            Log.d(TAG, "Found " + activitiesArray.length() + " total activities in JSON");

            List<ActivityItem> loadedPosts = new ArrayList<>();
            for (int i = 0; i < activitiesArray.length(); i++) {
                JSONObject activityObj = activitiesArray.getJSONObject(i);
                JSONObject userObj = activityObj.getJSONObject("user");
                String userUuid = userObj.getString("uuid");
                String username = userObj.getString("username");
                
                // Only add activities that belong to the current user
                if (userUuid.equals(userId)) {
                    Log.d(TAG, "Found matching activity: " + activityObj.getString("title"));
                    // Parse tags array into List<String>
                    List<String> tags = new ArrayList<>();
                    JSONArray tagsArray = activityObj.getJSONArray("tags");
                    for (int j = 0; j < tagsArray.length(); j++) {
                        tags.add(tagsArray.getString(j));
                    }
                    
                    ActivityItem activity = new ActivityItem(
                        activityObj.getString("activity_id"),
                        activityObj.getString("title"),
                        activityObj.getString("description"),
                        activityObj.getDouble("rating"),
                        activityObj.getDouble("price"),
                        username,
                        activityObj.getString("thumbnail"),
                        activityObj.getString("location"),
                        "10:00 AM", // Default time for now
                        tags
                    );
                    
                    // Set likes count from JSON
                    activity.setLikes(activityObj.optInt("likes", 0));
                    
                    // Set comments from JSON
                    List<Comment> comments = new ArrayList<>();
                    JSONArray commentsArray = activityObj.optJSONArray("comments");
                    if (commentsArray != null) {
                        for (int j = 0; j < commentsArray.length(); j++) {
                            JSONObject commentObj = commentsArray.getJSONObject(j);
                            JSONObject commentUser = commentObj.getJSONObject("user");
                            Comment comment = new Comment(
                                UUID.randomUUID().toString(),
                                commentUser.getString("uuid"),
                                commentUser.getString("username"),
                                commentObj.getString("text"),
                                String.valueOf(System.currentTimeMillis()),
                                null
                            );
                            comments.add(comment);
                        }
                    }
                    activity.setComments(comments);
                    
                    loadedPosts.add(activity);
                    Log.d(TAG, "Added activity: " + activity.getTitle());
                }
            }

            Log.d(TAG, "Loaded " + loadedPosts.size() + " posts for user " + userId);
            
            // Update the adapter with the loaded posts
            if (loadedPosts.isEmpty()) {
                Log.w(TAG, "No posts found for user " + userId);
            } else {
                postsAdapter.updatePosts(loadedPosts);
                Log.d(TAG, "Adapter updated with " + loadedPosts.size() + " posts");
                
                // Scroll to the initial position after a short delay to ensure the layout is ready
                postsRecyclerView.post(() -> {
                    if (initialPosition < loadedPosts.size()) {
                        LinearLayoutManager layoutManager = (LinearLayoutManager) postsRecyclerView.getLayoutManager();
                        if (layoutManager != null) {
                            layoutManager.scrollToPositionWithOffset(initialPosition, 0);
                            Log.d(TAG, "Scrolled to initial position: " + initialPosition);
                        }
                    }
                });
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading posts: " + e.getMessage(), e);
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
        // TODO: Implement bookmark functionality
        // This is where you would save/remove the post from the user's bookmarks
        if (isBookmarked) {
            // Add to saved posts
            // TODO: Save to backend/database
        } else {
            // Remove from saved posts
            // TODO: Remove from backend/database
        }
    }
} 