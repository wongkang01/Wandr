package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.VideoView;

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
    private static final int PAGE_SIZE = 5;
    private static final int SWIPE_THRESHOLD = 100;
    private static final int SWIPE_VELOCITY_THRESHOLD = 100;

    private TabLayout tabLayout;
    private MaterialButton searchButton;
    private RecyclerView videoRecyclerView;
    private VideoAdapter videoAdapter;
    private ArrayList<VideoItem> videoItems;
    private GestureDetector gestureDetector;
    private int currentPosition = 0;
    private VideoView currentVideoView;
    private ProgressBar loadingIndicator;
    private boolean isLoading = false;
    private JSONArray allActivities;
    private int currentPage = 0;

    private static class CustomLayoutManager extends LinearLayoutManager {
        private float lastTouchY;
        private RecyclerView recyclerView;

        public CustomLayoutManager(android.content.Context context) {
            super(context);
        }

        @Override
        public void onAttachedToWindow(RecyclerView view) {
            super.onAttachedToWindow(view);
            recyclerView = view;
        }

        @Override
        public boolean canScrollVertically() {
            return true; // Always allow vertical scrolling
        }

        @Override
        public int scrollVerticallyBy(int dy, RecyclerView.Recycler recycler, RecyclerView.State state) {
            int scrolled = super.scrollVerticallyBy(dy, recycler, state);
            
            // Ensure we don't scroll past the first or last item
            int firstVisibleItem = findFirstVisibleItemPosition();
            int lastVisibleItem = findLastVisibleItemPosition();
            
            if (firstVisibleItem == 0) {
                View firstChild = getChildAt(0);
                if (firstChild != null && getDecoratedTop(firstChild) > 0) {
                    offsetChildrenVertical(-getDecoratedTop(firstChild));
                }
            }
            
            if (lastVisibleItem == getItemCount() - 1) {
                View lastChild = getChildAt(getChildCount() - 1);
                if (lastChild != null && getDecoratedBottom(lastChild) < getHeight()) {
                    offsetChildrenVertical(getHeight() - getDecoratedBottom(lastChild));
                }
            }
            
            return scrolled;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView called");
        View view = inflater.inflate(R.layout.fragment_home_page, container, false);
        
        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        }
        
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated called");

        setupSystemUI();
        initializeViews(view);
        setupRecyclerView();
        setupTabLayout();
        setupSearchButton();
        setupGestureDetector();
        loadVideos();
    }

    private void setupSystemUI() {
        if (getActivity() != null && getActivity().getWindow() != null) {
            View decorView = getActivity().getWindow().getDecorView();
            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            decorView.setSystemUiVisibility(flags);
            
            getActivity().getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
            getActivity().getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);
        }
    }

    private void initializeViews(View view) {
        videoRecyclerView = view.findViewById(R.id.video_recycler_view);
        loadingIndicator = view.findViewById(R.id.loading_indicator);
        tabLayout = view.findViewById(R.id.tab_layout);
        searchButton = view.findViewById(R.id.search_button);
        videoItems = new ArrayList<>();
        videoAdapter = new VideoAdapter(requireContext(), videoItems, this::showCommentPage);
    }

    private void setupRecyclerView() {
        CustomLayoutManager layoutManager = new CustomLayoutManager(requireContext());
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        videoRecyclerView.setLayoutManager(layoutManager);
        videoRecyclerView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        videoRecyclerView.setHasFixedSize(true);
        videoRecyclerView.setAdapter(videoAdapter);

        PagerSnapHelper snapHelper = new PagerSnapHelper();
        snapHelper.attachToRecyclerView(videoRecyclerView);

        // Add scroll listener for video playback
        videoRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    View centerView = snapHelper.findSnapView(layoutManager);
                    if (centerView != null) {
                        int position = layoutManager.getPosition(centerView);
                        if (position != currentPosition) {
                            handleVideoTransition(position, centerView);
                        }
                    }
                } else if (newState == RecyclerView.SCROLL_STATE_DRAGGING || 
                          newState == RecyclerView.SCROLL_STATE_SETTLING) {
                    // Pause current video when scrolling starts
                    if (currentVideoView != null) {
                        currentVideoView.pause();
                    }
                }
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (!isLoading && layoutManager != null) {
                    int visibleItemCount = layoutManager.getChildCount();
                    int totalItemCount = layoutManager.getItemCount();
                    int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();
                    
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount - 2) {
                        loadMoreVideos();
                    }
                }
            }
        });
    }

    private void handleVideoTransition(int position, View centerView) {
        if (currentVideoView != null) {
            currentVideoView.pause();
        }
        VideoView videoView = centerView.findViewById(R.id.video_player_view);
        if (videoView != null) {
            currentPosition = position;
            currentVideoView = videoView;
            videoView.setVisibility(View.VISIBLE);
            videoView.start();
        }
    }

    private void setupTabLayout() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                resetAndReload();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                scrollToTop();
            }
        });
    }

    private void setupSearchButton() {
        searchButton.setOnClickListener(v -> 
            Toast.makeText(getContext(), "Search clicked", Toast.LENGTH_SHORT).show());
    }

    private void setupGestureDetector() {
        gestureDetector = new GestureDetector(requireContext(), 
            new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                    float diffX = e2.getX() - e1.getX();
                    float diffY = e2.getY() - e1.getY();
                    
                    if (Math.abs(diffX) > Math.abs(diffY)) {
                        if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                            if (diffX > 0) {
                                onSwipeRight();
                            } else {
                                handleSwipeLeft();
                            }
                            return true;
                        }
                    }
                    return false;
                }
            });

        // Add touch listener to RecyclerView
        videoRecyclerView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN || 
                event.getAction() == MotionEvent.ACTION_MOVE) {
                CustomLayoutManager customLayoutManager = (CustomLayoutManager) videoRecyclerView.getLayoutManager();
                if (customLayoutManager != null) {
                    customLayoutManager.lastTouchY = event.getY();
                }
            }
            // Process gesture detector events
            gestureDetector.onTouchEvent(event);
            return false;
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
            // First scroll to position 0
            videoRecyclerView.scrollToPosition(0);
            
            // Post a delayed action to ensure proper snapping
            videoRecyclerView.post(() -> {
                RecyclerView.LayoutManager layoutManager = videoRecyclerView.getLayoutManager();
                if (layoutManager instanceof LinearLayoutManager) {
                    View firstChild = layoutManager.getChildAt(0);
                    if (firstChild != null) {
                        int decoratedTop = layoutManager.getDecoratedTop(firstChild);
                        int snapDistance = decoratedTop - layoutManager.getPaddingTop();
                        if (snapDistance != 0) {
                            videoRecyclerView.smoothScrollBy(0, snapDistance);
                        }
                    }
                }
                
                // Start playing the first video
                View firstItem = videoRecyclerView.getChildAt(0);
                if (firstItem != null) {
                    VideoView videoView = firstItem.findViewById(R.id.video_player_view);
                    if (videoView != null) {
                        currentPosition = 0;
                        if (currentVideoView != null && currentVideoView != videoView) {
                            currentVideoView.pause();
                        }
                        currentVideoView = videoView;
                        videoView.setVisibility(View.VISIBLE);
                        videoView.start();
                    }
                }
            });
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
            boolean isFollowingTab = tabLayout.getSelectedTabPosition() == 0;
            Log.d(TAG, "Loading page " + page + " for tab: " + (isFollowingTab ? "Following" : "For You"));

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
                
                if (isFollowingTab && rating < 4.0) {
                    Log.d(TAG, "Skipping activity " + activity.getString("title") + " (rating: " + rating + ")");
                    continue;
                }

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
        outState.putInt(KEY_TAB_POSITION, tabLayout.getSelectedTabPosition());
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
            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            decorView.setSystemUiVisibility(flags);

            // Make both status bar and navigation bar transparent
            getActivity().getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
            getActivity().getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);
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
            VideoAdapter.VideoViewHolder currentHolder = (VideoAdapter.VideoViewHolder) 
                videoRecyclerView.findViewHolderForAdapterPosition(position);
            
            if (currentHolder != null) {
                currentHolder.pauseVideo();
            }

            CommentPageFragment commentPageFragment = CommentPageFragment.newInstance(currentVideo.getId());
            commentPageFragment.setOnDismissListener(() -> {
                if (currentHolder != null) {
                    currentHolder.startVideo();
                }
            });
            commentPageFragment.show(getChildFragmentManager(), "CommentBottomSheet");
        }
    }
}