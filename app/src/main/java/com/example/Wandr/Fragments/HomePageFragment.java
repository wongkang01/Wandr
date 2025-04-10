package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Activities.ActPageActivity;
import com.example.Wandr.Adapters.VideoAdapter;
import com.example.Wandr.Models.VideoItem;
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class HomePageFragment extends Fragment {
    private static final String TAG = "HomePageFragment";
    private static final String KEY_TAB_POSITION = "tab_position";
    private static final String KEY_CURRENT_POSITION = "current_position";
    private static final int PAGE_SIZE = 5; // Number of videos to load at once

    private TabLayout tabLayout;
    private ImageButton searchButton;
    private RecyclerView videoRecyclerView;
    private VideoAdapter videoAdapter;
    private ArrayList<VideoItem> videoItems;
    private GestureDetector gestureDetector;
    private int currentPosition = -1;
    private VideoView currentVideoView;
    private ProgressBar loadingIndicator;
    private boolean isLoading = false;
    private JSONArray allActivities;
    private int currentPage = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView called");
        EdgeToEdge.enable(getActivity());
        View view = inflater.inflate(R.layout.fragment_home_page, container, false);
        
        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        }
        
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        EdgeToEdge.enable(getActivity());
        Log.d(TAG, "onViewCreated called");

//        // Set up system bars
//        if (getActivity() != null && getActivity().getWindow() != null) {
//            View decorView = getActivity().getWindow().getDecorView();
//            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
//                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
//                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
//                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
//                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
//            decorView.setSystemUiVisibility(flags);
//            getActivity().getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
//        }

        // Initialize views
        videoRecyclerView = view.findViewById(R.id.video_recycler_view);
        loadingIndicator = view.findViewById(R.id.loading_indicator);
//        tabLayout = view.findViewById(R.id.tab_layout);
        searchButton = view.findViewById(R.id.search_button);

        // Set up RecyclerView
        videoItems = new ArrayList<>();
        videoAdapter = new VideoAdapter(requireContext(), videoItems, this::showCommentPage);

        // Use ViewPager2-like behavior for RecyclerView with custom layout manager
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext()) {
            @Override
            public boolean canScrollVertically() {
                return true;
            }

            @Override
            public int scrollVerticallyBy(int dy, RecyclerView.Recycler recycler, RecyclerView.State state) {
                int firstVisibleItem = findFirstCompletelyVisibleItemPosition();
                
                // If at first item and trying to scroll/drag up (dy < 0), prevent movement
                if (firstVisibleItem == 0 && dy < 0) {
                    return 0;
                }
                
                return super.scrollVerticallyBy(dy, recycler, state);
            }
        };
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        videoRecyclerView.setLayoutManager(layoutManager);

        // Disable overscroll effect
        videoRecyclerView.setOverScrollMode(View.OVER_SCROLL_NEVER);

        // Set up PagerSnapHelper for snapping
        PagerSnapHelper snapHelper = new PagerSnapHelper();
        snapHelper.attachToRecyclerView(videoRecyclerView);

        // Set fixed size for better performance
        videoRecyclerView.setHasFixedSize(true);
        
        // Set adapter
        videoRecyclerView.setAdapter(videoAdapter);

        // Ensure RecyclerView is visible
        videoRecyclerView.setVisibility(View.VISIBLE);

        // Handle scroll state changes for video playback
        videoRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    View centerView = snapHelper.findSnapView(layoutManager);
                    if (centerView != null) {
                        int position = layoutManager.getPosition(centerView);
                        if (position != currentPosition) {
                            // Stop previous video
                            if (currentVideoView != null) {
                                currentVideoView.pause();
                            }
                            // Start new video
                            VideoView videoView = centerView.findViewById(R.id.video_player_view);
                            if (videoView != null) {
                                currentPosition = position;
                                currentVideoView = videoView;
                                videoView.setVisibility(View.VISIBLE);
                                videoView.start();
                            }
                        }
                    }
                }
            }
        });

//        // Set up tab selection listener
//        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
//            @Override
//            public void onTabSelected(TabLayout.Tab tab) {
//                resetAndReload();
//            }
//
//            @Override
//            public void onTabUnselected(TabLayout.Tab tab) {}
//
//            @Override
//            public void onTabReselected(TabLayout.Tab tab) {
//                scrollToTop();
//            }
//        });

        // Set up search button
        searchButton.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Search clicked", Toast.LENGTH_SHORT).show();
        });

        // Load initial videos
        loadVideos();

        // Add gesture detection for horizontal swipes
        gestureDetector = new GestureDetector(requireContext(), 
            new GestureDetector.SimpleOnGestureListener() {
                private static final int SWIPE_THRESHOLD = 100;
                private static final int SWIPE_VELOCITY_THRESHOLD = 100;

                @Override
                public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                    float diffX = e2.getX() - e1.getX();
                    float diffY = e2.getY() - e1.getY();

                    if (Math.abs(diffX) > Math.abs(diffY) && 
                        Math.abs(diffX) > SWIPE_THRESHOLD && 
                        Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                        
                        if (diffX < 0) { // Swipe Left
                            handleSwipeLeft();
                            return true;
                        } else { // Swipe Right
                            onSwipeRight();
                            return true;
                        }
                    }
                    return false;
                }
        });

        // Attach the gesture detector to the VideoView
        videoRecyclerView.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            return false; // Allow other touch events to be processed
        });

        // Add scroll listener for pagination
        videoRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager != null) {
                    int visibleItemCount = layoutManager.getChildCount();
                    int totalItemCount = layoutManager.getItemCount();
                    int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();
                    
                    // Load more videos when user is near the end of the list
                    if (!isLoading && (visibleItemCount + firstVisibleItemPosition) >= totalItemCount - 2) {
                        loadMoreVideos();
                    }
                }
            }
        });
    }

    private void resetAndReload() {
        currentPage = 0;
        videoItems.clear();
        videoAdapter.notifyDataSetChanged();
        loadVideos();
    }

    private void scrollToTop() {
        if (videoRecyclerView != null && !videoItems.isEmpty()) {
            videoRecyclerView.smoothScrollToPosition(0);
        }
    }

    private void loadVideos() {
        if (loadingIndicator != null) {
            loadingIndicator.setVisibility(View.VISIBLE);
        }
        
        isLoading = true;
        currentPage = 0;
        videoItems.clear();
        
        try {
            // Load JSON data first
            String jsonData = loadJSONFromAsset("sample_responses/activities.json");
            if (jsonData != null) {
                JSONObject json = new JSONObject(jsonData);
                allActivities = json.getJSONArray("data");
                
                // Load first page only after JSON is loaded
                loadVideoPage(currentPage);
            } else {
                Log.e(TAG, "Failed to load JSON data");
                if (loadingIndicator != null) {
                    loadingIndicator.setVisibility(View.GONE);
                }
                isLoading = false;
                Toast.makeText(requireContext(), "Error loading content", Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing JSON data", e);
            e.printStackTrace();
            if (loadingIndicator != null) {
                loadingIndicator.setVisibility(View.GONE);
            }
            isLoading = false;
            Toast.makeText(requireContext(), "Error loading content", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadMoreVideos() {
        if (isLoading || allActivities == null) {
            return;
        }
        
        currentPage++;
        loadVideoPage(currentPage);
    }

    private void loadVideoPage(int page) {
        if (allActivities == null) {
            Log.e(TAG, "Activities data is not loaded");
            if (loadingIndicator != null) {
                loadingIndicator.setVisibility(View.GONE);
            }
            isLoading = false;
            return;
        }

        try {
//            boolean isFollowingTab = tabLayout.getSelectedTabPosition() == 0;
//            Log.d(TAG, "Loading page " + page + " for tab: " + (isFollowingTab ? "Following" : "For You"));

            int startIndex = page * PAGE_SIZE;
            int endIndex = Math.min(startIndex + PAGE_SIZE, allActivities.length());

            // If we've reached the end of the list, don't load more
            if (startIndex >= allActivities.length()) {
                isLoading = false;
                return;
            }

            for (int i = startIndex; i < endIndex; i++) {
                JSONObject activity = allActivities.getJSONObject(i);
                double rating = activity.getDouble("rating");
                
//                if (isFollowingTab && rating < 4.0) {
//                    Log.d(TAG, "Skipping activity " + activity.getString("title") + " (rating: " + rating + ")");
//                    continue;
//                }

                JSONObject user = activity.getJSONObject("user");
                String username = user.getString("username");
                
                JSONArray media = activity.getJSONArray("media");
                String videoUrl = null;
                
                for (int j = 0; j < media.length(); j++) {
                    JSONObject mediaItem = media.getJSONObject(j);
                    if (mediaItem.getString("type").equals("video")) {
                        videoUrl = mediaItem.getString("url");
                        break;
                    }
                }
                
                if (videoUrl != null) {
                    VideoItem videoItem = new VideoItem(
                        activity.getString("activity_id"),
                        activity.getString("title"),
                        activity.getString("description"),
                        videoUrl,
                        username,
                        activity.getString("thumbnail")
                    );
                    videoItems.add(videoItem);
                    Log.d(TAG, "Added video: " + videoItem.getTitle());
                }
            }
            
            videoAdapter.notifyDataSetChanged();
            
            // Start playing first video if this is the first page
            if (page == 0 && !videoItems.isEmpty()) {
                videoRecyclerView.post(() -> {
                    // Force layout and scroll to first item
                    videoRecyclerView.scrollToPosition(0);
                    videoRecyclerView.post(() -> {
                        View firstItem = videoRecyclerView.getChildAt(0);
                        if (firstItem != null) {
                            // Ensure the item is properly laid out
                            firstItem.requestLayout();
                            VideoView videoView = firstItem.findViewById(R.id.video_player_view);
                            if (videoView != null) {
                                currentPosition = 0;
                                currentVideoView = videoView;
                                // Make sure the video is visible
                                videoView.setVisibility(View.VISIBLE);
                                videoView.start();
                            }
                        }
                    });
                });
            }

        } catch (JSONException e) {
            Log.e(TAG, "Error loading video page", e);
            e.printStackTrace();
        } finally {
            isLoading = false;
            if (loadingIndicator != null) {
                loadingIndicator.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
//        outState.putInt(KEY_TAB_POSITION, tabLayout.getSelectedTabPosition());
        outState.putInt(KEY_CURRENT_POSITION, currentPosition);
    }

    private void restoreState(Bundle savedInstanceState) {
        int savedTabPosition = savedInstanceState.getInt(KEY_TAB_POSITION, 0);
        tabLayout.selectTab(tabLayout.getTabAt(savedInstanceState.getInt(KEY_TAB_POSITION, 0)));
        currentPosition = savedInstanceState.getInt(KEY_CURRENT_POSITION, -1);
    }

    @Override
    public void onPause() {
        super.onPause();
        if (currentVideoView != null) {
            currentVideoView.pause();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Re-apply system bar settings when fragment resumes
        if (getActivity() != null && getActivity().getWindow() != null) {
            View decorView = getActivity().getWindow().getDecorView();
            // Show status bar but hide navigation bar
//            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
//                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
//                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
//                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
//                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
//            decorView.setSystemUiVisibility(flags);

            // Make status bar transparent with dark icons
            getActivity().getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
        }
        if (currentVideoView != null && currentPosition != -1) {
            currentVideoView.start();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (currentVideoView != null) {
            currentVideoView.stopPlayback();
            currentVideoView = null;
        }
    }

    private void handleSwipeLeft() {
        if (currentPosition != -1 && currentPosition < videoItems.size()) {
            VideoItem currentVideo = videoItems.get(currentPosition);
            Intent intent = new Intent(getActivity(), ActPageActivity.class);
            intent.putExtra("activity_id", currentVideo.getId());
            startActivity(intent);
            if (getActivity() != null) {
                getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        }
    }

    private String loadJSONFromAsset(String fileName) {
        String json = null;
        try {
            Log.d(TAG, "Loading JSON from: " + fileName);
            InputStream is = getContext().getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
            Log.d(TAG, "JSON loaded successfully");
        } catch (IOException ex) {
            Log.e(TAG, "Error loading JSON file", ex);
            ex.printStackTrace();
        }
        return json;
    }

    public void onSwipeRight() {
        // Handle swipe right gesture
        if (tabLayout.getSelectedTabPosition() == 1) {
            tabLayout.selectTab(tabLayout.getTabAt(0));
        }
    }

    private void showCommentPage(int position) {
        if (position != RecyclerView.NO_POSITION && position < videoItems.size()) {
            VideoItem currentVideo = videoItems.get(position);
            RecyclerView.ViewHolder holder = videoRecyclerView.findViewHolderForAdapterPosition(position);
            VideoAdapter.VideoViewHolder currentHolder = null;
            
            if (holder instanceof VideoAdapter.VideoViewHolder) {
                currentHolder = (VideoAdapter.VideoViewHolder) holder;
                currentHolder.pauseVideo();
            }

            final VideoAdapter.VideoViewHolder finalHolder = currentHolder;
            
            CommentPageFragment commentPageFragment = CommentPageFragment.newInstance(currentVideo.getId());
            commentPageFragment.setOnDismissListener(() -> {
                if (finalHolder != null) {
                    finalHolder.resumeVideo();
                }
            });
            commentPageFragment.setOnCommentAddedListener(comment -> {
                // Update the comments in the current video item
                if (currentVideo != null) {
                    currentVideo.addComment(comment);
                    // Notify adapter of the change to refresh the view
                    videoAdapter.notifyItemChanged(position);
                }
            });
            commentPageFragment.show(getChildFragmentManager(), "CommentBottomSheet");
        }
    }
}