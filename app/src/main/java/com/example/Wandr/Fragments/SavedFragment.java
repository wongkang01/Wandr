package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Activities.SavedActivitiesViewerActivity;
import com.example.Wandr.Adapters.UserMediaGridAdapter;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SavedFragment extends Fragment {
    private static final String TAG = "SavedFragment";
    private RecyclerView recyclerView;
    private TextView emptyStateText;
    private List<ActivityItem> savedActivities = new ArrayList<>();
    private UserMediaGridAdapter savedActivitiesAdapter;
    private String userId = "550e8400-e29b-41d4-a716-446655440000"; // Default user ID
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private boolean isLoading = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRetainInstance(true); // Retain the fragment instance across configuration changes
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile_tab, container, false);
        
        recyclerView = view.findViewById(R.id.recyclerView);
        emptyStateText = view.findViewById(R.id.emptyStateText);
        
        if (recyclerView == null || emptyStateText == null) {
            Log.e(TAG, "Failed to initialize views");
            return view;
        }

        setupSavedActivitiesGrid();
        
        if (savedActivities.isEmpty() && !isLoading) {
            loadSavedActivities();
        }
        
        return view;
    }

    private void setupSavedActivitiesGrid() {
        Log.d(TAG, "Setting up saved activities grid");
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 3);
        recyclerView.setLayoutManager(layoutManager);
        
        // Enable view recycling
        recyclerView.setRecycledViewPool(new RecyclerView.RecycledViewPool());
        recyclerView.setItemViewCacheSize(20);
        recyclerView.setDrawingCacheEnabled(true);
        recyclerView.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_HIGH);
        
        savedActivitiesAdapter = new UserMediaGridAdapter(getContext(), savedActivities, position -> {
            Intent intent = new Intent(getContext(), SavedActivitiesViewerActivity.class);
            intent.putExtra("user_id", userId);
            intent.putExtra("initial_position", position);
            startActivity(intent);
        });
        recyclerView.setAdapter(savedActivitiesAdapter);
        
        updateEmptyState(savedActivities.isEmpty());
    }

    private void loadSavedActivities() {
        if (isLoading) return;
        isLoading = true;
        updateEmptyState(true);

        executor.execute(() -> {
            try {
                String jsonData = loadJSONFromAsset("sample_responses/activity_by_id.json");
                if (jsonData == null) {
                    updateUIOnMainThread(null, new IOException("Failed to load JSON data"));
                    return;
                }
                
                JSONObject jsonObject = new JSONObject(jsonData);
                JSONArray activities = jsonObject.getJSONArray("data");
                List<ActivityItem> loadedActivities = new ArrayList<>();
                
                for (int i = 0; i < activities.length(); i++) {
                    JSONObject activity = activities.getJSONObject(i);
                    
                    // Check if this activity is saved by the current user
                    JSONArray savedByArray = activity.optJSONArray("saved_by");
                    boolean isSavedByUser = false;
                    if (savedByArray != null) {
                        for (int j = 0; j < savedByArray.length(); j++) {
                            if (savedByArray.getString(j).equals(userId)) {
                                isSavedByUser = true;
                                break;
                            }
                        }
                    }
                    
                    // Only add the activity if it's saved by the current user
                    if (isSavedByUser) {
                        List<String> tags = new ArrayList<>();
                        JSONArray tagsArray = activity.getJSONArray("tags");
                        for (int j = 0; j < tagsArray.length(); j++) {
                            tags.add(tagsArray.getString(j));
                        }

                        ActivityItem activityItem = new ActivityItem(
                            activity.getString("activity_id"),
                            activity.getString("title"),
                            activity.getString("description"),
                            activity.getDouble("rating"),
                            activity.getDouble("price"),
                            activity.getJSONObject("user").getString("username"),
                            activity.getString("thumbnail"),
                            activity.getString("location"),
                            "10:00 AM",
                            tags
                        );
                        loadedActivities.add(activityItem);
                        Log.d(TAG, "Added saved activity: " + activityItem.getTitle());
                    }
                }

                updateUIOnMainThread(loadedActivities, null);

            } catch (Exception e) {
                Log.e(TAG, "Error loading saved activities", e);
                updateUIOnMainThread(null, e);
            }
        });
    }

    private void updateUIOnMainThread(final List<ActivityItem> loadedActivities, final Exception error) {
        mainHandler.post(() -> {
            isLoading = false;
            
            if (error != null) {
                updateEmptyState(true);
                return;
            }

            if (loadedActivities != null) {
                savedActivities.clear();
                savedActivities.addAll(loadedActivities);
                savedActivitiesAdapter.notifyDataSetChanged();
                updateEmptyState(savedActivities.isEmpty());
            }
        });
    }

    private void updateEmptyState(boolean showEmpty) {
        if (!isAdded() || emptyStateText == null || recyclerView == null) return;
        
        if (showEmpty) {
            recyclerView.setVisibility(View.GONE);
            emptyStateText.setVisibility(View.VISIBLE);
            emptyStateText.setText(isLoading ? "Loading..." : "No saved activities");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyStateText.setVisibility(View.GONE);
        }
    }

    private String loadJSONFromAsset(String filename) {
        if (getContext() == null) return null;
        
        try {
            InputStream is = getContext().getAssets().open(filename);
            byte[] buffer = new byte[is.available()];
            is.read(buffer);
            is.close();
            return new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            Log.e(TAG, "Error reading JSON file: " + filename, ex);
            return null;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
} 