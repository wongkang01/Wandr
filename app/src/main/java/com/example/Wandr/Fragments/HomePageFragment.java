package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.API.API;
import com.example.Wandr.Activities.ActPageActivity;
import com.example.Wandr.Adapters.VideoAdapter;
import com.example.Wandr.Adapters.VideoPlayerAdapter;
import com.example.Wandr.Models.VideoItem;
import com.example.Wandr.R;
import com.example.Wandr.Utils.Container;
import com.google.android.material.tabs.TabLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomePageFragment extends Fragment {
    private static final String TAG = "HomePageFragment";
    private static final String KEY_TAB_POSITION = "tab_position";
    private static final String KEY_CURRENT_POSITION = "current_position";
    private static final int PAGE_SIZE = 5; // Number of videos to load at once
    private static final int PRELOAD_COUNT = 2; // Number of videos to preload

    private TabLayout tabLayout;
    private ImageButton searchButton;
    private RecyclerView videoRecyclerView;
    private VideoAdapter videoAdapter;

    private VideoPlayerAdapter videoPlayerAdapter;
    private ArrayList<VideoItem> videoItems;
    private GestureDetector gestureDetector;
    private int currentPosition = -1;
    private VideoView currentVideoView;
    private ProgressBar loadingIndicator;
    private boolean isLoading = false;
    private JSONArray allActivities;
    private int currentPage = 0;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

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

        // Initialize views
        videoRecyclerView = view.findViewById(R.id.video_recycler_view);
        loadingIndicator = view.findViewById(R.id.loading_indicator);
        searchButton = view.findViewById(R.id.search_button);

        // Set up RecyclerView
        videoItems = new ArrayList<>();
        videoAdapter = new VideoAdapter(requireContext(), videoItems, this::showCommentPage);

        videoPlayerAdapter = new VideoPlayerAdapter(requireContext(), videoItems, this::showCommentPage);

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
        videoRecyclerView.setItemViewCacheSize(PRELOAD_COUNT);
        videoRecyclerView.setDrawingCacheEnabled(true);
        videoRecyclerView.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_HIGH);

        // Set adapter
        videoRecyclerView.setAdapter(videoPlayerAdapter);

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
                            videoPlayerAdapter.changeVideo(position);
//                            if (currentVideoView != null) {
////                                currentVideoView.pause();
//                            }
                            // Start new video
                            PlayerView videoView = centerView.findViewById(R.id.video_player_view);
                            if (videoView != null) {
                                currentPosition = position;
//                                currentVideoView = videoView;
                                videoView.setVisibility(View.VISIBLE);
//                                videoView.start();
                            }
                        }
                    }
                }
            }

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

        // Set up search button
        searchButton.setOnClickListener(v -> {
            // Handle search button click
        });

        // Load initial videos
//        API api = new API();
//        loadVideosAPI(api);
        loadVideos();
        Log.d(TAG, "Loading videos from local JSON file" + videoItems.toString());

//        // Add gesture detection for horizontal swipes
//        gestureDetector = new GestureDetector(requireContext(),
//            new GestureDetector.SimpleOnGestureListener() {
//                private static final int SWIPE_THRESHOLD = 100;
//                private static final int SWIPE_VELOCITY_THRESHOLD = 100;
//
//                @Override
//                public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
//                    float diffX = e2.getX() - e1.getX();
//                    float diffY = e2.getY() - e1.getY();
//
//                    if (Math.abs(diffX) > Math.abs(diffY) &&
//                        Math.abs(diffX) > SWIPE_THRESHOLD &&
//                        Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
//
//                        if (diffX < 0) { // Swipe Left
//                            handleSwipeLeft();
//                            return true;
//                        } else { // Swipe Right
//                            onSwipeRight();
//                            return true;
//                        }
//                    }
//                    return false;
//                }
//        });

        GestureDetector gestureDetector = new GestureDetector(
                requireContext(),
                new GestureDetector.SimpleOnGestureListener() {
                    private static final int SWIPE_THRESHOLD = 100;
                    private static final int SWIPE_VELOCITY_THRESHOLD = 100;

                    @Override
                    public boolean onFling(MotionEvent e1, MotionEvent e2,
                                           float velocityX, float velocityY) {
                        if (e1 == null || e2 == null) return false;

                        float diffX = e2.getX() - e1.getX();
                        float diffY = e2.getY() - e1.getY();

                        // only horizontal swipes
                        if (Math.abs(diffX) > Math.abs(diffY)
                                && Math.abs(diffX) > SWIPE_THRESHOLD
                                && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {

                            if (diffX < 0) {
                                handleSwipeLeft();
                                return true;
                            }
                        }
                        return false;
                    }
                }
        );


        videoRecyclerView.addOnItemTouchListener(new RecyclerView.OnItemTouchListener() {
            @Override
            public boolean onInterceptTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
                // feed *every* event into the detector
                gestureDetector.onTouchEvent(e);
                // but never actually intercept—return false so RV can still scroll
                return false;
            }

            @Override
            public void onTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
                // feed moves/up into the detector too
                gestureDetector.onTouchEvent(e);
            }

            @Override
            public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) { }
        });
    }

    private void loadVideosAPI(API api) {
        if (loadingIndicator != null) {
            loadingIndicator.setVisibility(View.VISIBLE);
        }

        isLoading = true;
        currentPage = 0;
        videoItems.clear();

        try {
            Container<JSONArray> activities = new Container<>();
            executorService.execute(new Runnable() {
                @Override
                public void run() {
                    api.getActivities(activities);
                    mainHandler.post(() -> {
                        if (!activities.isEmpty()) {
                            allActivities = activities.get();
                            Log.d(TAG, "Loading videos from API" + allActivities.length());
                            loadVideoPage(currentPage);
                        } else {
                            Log.e(TAG, "Failed to load JSON data");
                            if (loadingIndicator != null) {
                                loadingIndicator.setVisibility(View.GONE);
                            }
                            isLoading = false;
                            Fragment errorFragment = new ErrorHandlingFragment();
                            getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.frameLayout, errorFragment).commit();

                            Toast.makeText(requireContext(), "Error loading content", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });

//            executorService.execute(() -> {
//                api.getActivities(activities);
//                mainHandler.post(() -> {
//                    if (!activities.isEmpty()) {
//                        allActivities = activities.get();
//                        Log.d(TAG, "Loading videos from API" + allActivities.length());
//                        loadVideoPage(currentPage);
//                    } else {
//                        Log.e(TAG, "Failed to load JSON data");
//                        if (loadingIndicator != null) {
//                            loadingIndicator.setVisibility(View.GONE);
//                        }
//                        isLoading = false;
//                        Fragment errorFragment = new ErrorHandlingFragment();
//                        getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.frameLayout, errorFragment).commit();
//
//                        Toast.makeText(requireContext(), "Error loading content", Toast.LENGTH_SHORT).show();
//                    }
//                });
//            });

//            executorService.shutdown();
        } catch (Exception e) {
            Log.e(TAG, "Error loading data", e);
            if (loadingIndicator != null) {
                loadingIndicator.setVisibility(View.GONE);
            }
            isLoading = false;
            Toast.makeText(requireContext(), "Error loading content", Toast.LENGTH_SHORT).show();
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
            int startIndex = page * PAGE_SIZE;
            int endIndex = Math.min(startIndex + PAGE_SIZE, allActivities.length());

            if (startIndex >= allActivities.length()) {
                isLoading = false;
                return;
            }

            for (int i = startIndex; i < endIndex; i++) {
                JSONObject activity = allActivities.getJSONObject(i);
                JSONObject user = activity.getJSONObject("user");
                String username = user.getString("username");

                JSONArray media = activity.getJSONArray("media");
                String videoUrl = "https://firebasestorage.googleapis.com/v0/b/travmith-309c4.firebasestorage.app/o/Swiss.mp4?alt=media&token=546ac2d7-88ef-436e-9ef8-59394c4c1d96";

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

            if (page == 0 && !videoItems.isEmpty()) {
                videoRecyclerView.post(() -> {
                    videoRecyclerView.scrollToPosition(0);
                    videoRecyclerView.post(() -> {
                        View firstItem = videoRecyclerView.getChildAt(0);
                        if (firstItem != null) {
                            firstItem.requestLayout();
                            PlayerView videoView = firstItem.findViewById(R.id.video_player_view);
                            if (videoView != null) {
                                currentPosition = 0;
//                                currentVideoView = videoView;
                                videoView.setVisibility(View.VISIBLE);
//                                videoView.start();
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
//        tabLayout.selectTab(tabLayout.getTabAt(savedInstanceState.getInt(KEY_TAB_POSITION, 0)));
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
//        API api = new API();
//        loadVideosAPI(api);
        loadVideos();
        if (getActivity() != null && getActivity().getWindow() != null) {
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
        executorService.shutdown();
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