package com.example.Wandr.Activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.Wandr.Adapters.ProfileTabAdapter;
import com.example.Wandr.R;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class UserActivity extends AppCompatActivity {
    private static final String TAG = "UserActivity";
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private TextView tvProfileUsername;
    private TextView tvActivitiesCount;
    private TextView tvFollowersCount;
    private TextView tvFollowingCount;
    private TextView tvLikesCount;
    private TextView tvBio;
    private ImageButton btnBack;
    private MaterialButton btnFollow;
    private MaterialButton btnShare;
    private String userId;
    private boolean isFollowing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        // Get user ID from intent
        userId = getIntent().getStringExtra("user_id");
        if (userId == null) {
            Toast.makeText(this, "Error: User ID not provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        initViews();
        
        // Set up ViewPager and TabLayout
        setupViewPager();
        
        // Set up click listeners
        setupClickListeners();
        
        // Load user data
        loadUserData();
    }
    
    private void initViews() {
        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);
        tvProfileUsername = findViewById(R.id.tvProfileUsername);
        tvActivitiesCount = findViewById(R.id.tvActivitiesCount);
        tvFollowersCount = findViewById(R.id.tvFollowersCount);
        tvFollowingCount = findViewById(R.id.tvFollowingCount);
        tvLikesCount = findViewById(R.id.tvLikesCount);
        tvBio = findViewById(R.id.tvBio);
        btnBack = findViewById(R.id.btnBack);
        btnFollow = findViewById(R.id.btnFollow);
        btnShare = findViewById(R.id.btnShare);
    }
    
    private void setupViewPager() {
        ProfileTabAdapter adapter = new ProfileTabAdapter(this, false); // false indicates not to include My Trips and Saved tabs
        viewPager.setAdapter(adapter);
        
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText(R.string.activities);
                            break;
                        case 1:
                            tab.setText(R.string.itineraries);
                            break;
                        case 2:
                            tab.setText(R.string.my_trips);
                            break;
                        case 3:
                            tab.setText(R.string.saved);
                            break;
                    }
                }).attach();
    }
    
    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());
        
        btnFollow.setOnClickListener(v -> toggleFollow());
        
        btnShare.setOnClickListener(v -> {
            String username = tvProfileUsername.getText().toString();
            String shareText = String.format("Check out %s on Wandr!\n", username);
            
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Share Profile");
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });
    }
    
    private void toggleFollow() {
        isFollowing = !isFollowing;
        updateFollowButton();
        
        // Update followers count
        int currentFollowers = Integer.parseInt(tvFollowersCount.getText().toString());
        tvFollowersCount.setText(String.valueOf(isFollowing ? currentFollowers + 1 : currentFollowers - 1));
        
        // Show feedback to user
        Toast.makeText(this, 
            isFollowing ? "Following user" : "Unfollowed user", 
            Toast.LENGTH_SHORT).show();
    }

    private void updateFollowButton() {
        if (isFollowing) {
            btnFollow.setText("Following");
            btnFollow.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.light_purple)));
        } else {
            btnFollow.setText("Follow");
            btnFollow.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.PrimaryPurple)));
        }
    }
    
    private void loadUserData() {
        try {
            String jsonString = loadJSONFromAsset("sample_responses/user_by_id.json");
            if (jsonString == null) {
                Log.e(TAG, "Failed to load user data");
                Toast.makeText(this, "Failed to load user data", Toast.LENGTH_SHORT).show();
                return;
            }

            JSONObject rootObject = new JSONObject(jsonString);
            JSONArray dataArray = rootObject.getJSONArray("data");
            
            // Find the user with matching ID
            JSONObject userObject = null;
            for (int i = 0; i < dataArray.length(); i++) {
                JSONObject obj = dataArray.getJSONObject(i);
                if (userId.equals(obj.getString("uuid"))) {
                    userObject = obj;
                    break;
                }
            }
            
            if (userObject == null) {
                Log.e(TAG, "User not found with ID: " + userId);
                Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            
            // Set user name and bio
            tvProfileUsername.setText("@" + userObject.getString("name"));
            tvBio.setText(userObject.getString("bio"));
            
            // Set stats
            JSONObject stats = userObject.getJSONObject("stats");
            tvActivitiesCount.setText(String.valueOf(stats.getInt("post")));
            tvFollowersCount.setText(String.valueOf(stats.getInt("followers")));
            tvFollowingCount.setText(String.valueOf(stats.getInt("following")));
            
            // Calculate total likes from activities
            int totalLikes = 0;
            JSONArray activities = userObject.getJSONArray("activities");
            for (int i = 0; i < activities.length(); i++) {
                JSONObject activity = activities.getJSONObject(i);
                if (activity.has("likes")) {
                    totalLikes += activity.getInt("likes");
                }
            }
            tvLikesCount.setText(String.valueOf(totalLikes));
            
        } catch (Exception e) {
            Log.e(TAG, "Error loading user data", e);
            Toast.makeText(this, "Error loading user data", Toast.LENGTH_SHORT).show();
            finish();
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
        } catch (IOException ex) {
            Log.e(TAG, "Error loading JSON from assets", ex);
            return null;
        }
        return json;
    }
} 