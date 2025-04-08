package com.example.Wandr.Adapters;

import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.VideoView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Wandr.Models.VideoItem;
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {
    private static final String TAG = "VideoAdapter";
    private Context context;
    private List<VideoItem> videoItems;
    private static final int MAX_LINES_COLLAPSED = 2;
    private OnVideoInteractionListener interactionListener;
    private final ExecutorService executorService = Executors.newFixedThreadPool(2);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface OnVideoInteractionListener {
        void onCommentClick(int position);
    }

    public VideoAdapter(Context context, List<VideoItem> videoItems, OnVideoInteractionListener listener) {
        this.context = context;
        this.videoItems = videoItems;
        this.interactionListener = listener;
    }

    @Override
    public void onViewRecycled(@NonNull VideoViewHolder holder) {
        super.onViewRecycled(holder);
        holder.releaseVideo();
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        VideoItem item = videoItems.get(position);
        Log.d(TAG, "Binding video at position " + position + ": " + item.getVideoUrl());
        holder.bind(item);

        holder.commentButton.setOnClickListener(v -> {
            if (interactionListener != null) {
                interactionListener.onCommentClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return videoItems.size();
    }

    public class VideoViewHolder extends RecyclerView.ViewHolder {
        VideoView videoView;
        ImageView userProfileImage;
        TextView usernameText;
        TextView descriptionText;
        MaterialButton expandDescriptionButton;
        MaterialButton likeButton;
        MaterialButton commentButton;
        MaterialButton shareButton;
        boolean isDescriptionExpanded = false;
        private boolean isVideoPrepared = false;
        private String currentVideoUrl;
        private boolean isPlaying = false;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            initializeViews(itemView);
            setupClickListeners();
        }

        private void initializeViews(View itemView) {
            videoView = itemView.findViewById(R.id.video_player_view);
            userProfileImage = itemView.findViewById(R.id.user_profile_image);
            usernameText = itemView.findViewById(R.id.username_text);
            descriptionText = itemView.findViewById(R.id.description_text);
            expandDescriptionButton = itemView.findViewById(R.id.expand_description_button);
            likeButton = itemView.findViewById(R.id.like_button);
            commentButton = itemView.findViewById(R.id.comment_button);
            shareButton = itemView.findViewById(R.id.share_button);
        }

        private void setupClickListeners() {
            expandDescriptionButton.setOnClickListener(v -> {
                isDescriptionExpanded = !isDescriptionExpanded;
                descriptionText.setMaxLines(isDescriptionExpanded ? Integer.MAX_VALUE : MAX_LINES_COLLAPSED);
                expandDescriptionButton.setText(isDescriptionExpanded ? "less" : "more");
            });

            likeButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    VideoItem item = videoItems.get(position);
                    item.setLiked(!item.isLiked());
                    updateLikeButton(item);
                }
            });
        }

        void bind(VideoItem item) {
            if (item == null) {
                Log.e(TAG, "Attempted to bind null VideoItem");
                return;
            }

            // Release previous video if it's different
            if (currentVideoUrl != null && !currentVideoUrl.equals(item.getVideoUrl())) {
                releaseVideo();
            }
            currentVideoUrl = item.getVideoUrl();

            setupUserInterface(item);
            loadVideoAsync(item);
        }

        private void loadVideoAsync(VideoItem item) {
            String videoUrl = item.getVideoUrl();
            if (videoUrl == null || videoUrl.isEmpty()) {
                Log.e(TAG, "Invalid video URL");
                return;
            }

            executorService.execute(() -> {
                setupVideoView(this, videoUrl);
            });
        }

        private void setupVideoView(VideoViewHolder holder, String videoUrl) {
            Log.d(TAG, "Setting up video view with URL: " + videoUrl);
            
            try {
                Uri videoUri = Uri.parse(videoUrl);
                mainHandler.post(() -> {
                    holder.videoView.setVideoURI(videoUri);
                    holder.currentVideoUrl = videoUrl;
                    holder.isVideoPrepared = false;

                    holder.videoView.setOnPreparedListener(mp -> {
                        Log.d(TAG, "Video prepared successfully for URL: " + videoUrl);
                        holder.isVideoPrepared = true;
                        mp.setLooping(true);
                        // Start playing automatically once prepared
                        holder.startVideo();
                    });

                    holder.videoView.setOnErrorListener((mp, what, extra) -> {
                        Log.e(TAG, "Video error occurred - URL: " + videoUrl);
                        Log.e(TAG, "Error what: " + what + ", extra: " + extra);
                        holder.isVideoPrepared = false;
                        holder.isPlaying = false;
                        Toast.makeText(context, "Failed to load video", Toast.LENGTH_SHORT).show();
                        return false;
                    });

                    holder.videoView.setOnCompletionListener(mp -> {
                        Log.d(TAG, "Video completed - URL: " + videoUrl);
                        // Restart the video when it completes
                        if (holder.isPlaying) {
                            holder.startVideo();
                        }
                    });
                });
            } catch (Exception e) {
                Log.e(TAG, "Error setting up video view: " + e.getMessage());
                mainHandler.post(() -> {
                    Toast.makeText(context, "Failed to load video", Toast.LENGTH_SHORT).show();
                });
            }
        }

        public void startVideo() {
            if (!isPlaying) {
                isPlaying = true;
                if (isVideoPrepared) {
                    videoView.start();
                }
            }
        }

        public void pauseVideo() {
            if (isPlaying) {
                isPlaying = false;
                if (videoView != null) {
                    videoView.pause();
                }
            }
        }

        public void releaseVideo() {
            isPlaying = false;
            isVideoPrepared = false;
            if (videoView != null) {
                videoView.stopPlayback();
            }
            currentVideoUrl = null;
        }

        private void setupUserInterface(VideoItem item) {
            // Set username
            usernameText.setText(item.getUsername());

            // Set description
            descriptionText.setText(item.getDescription());
            descriptionText.setMaxLines(MAX_LINES_COLLAPSED);
            expandDescriptionButton.setText("more");
            isDescriptionExpanded = false;

            // Load user profile image
            Glide.with(context)
                .load(item.getThumbnail())
                .circleCrop()
                .into(userProfileImage);

            // Update like button state
            updateLikeButton(item);
        }

        private void updateLikeButton(VideoItem item) {
            likeButton.setIconTint(android.content.res.ColorStateList.valueOf(
                item.isLiked() ? context.getColor(R.color.PrimaryRed) : context.getColor(R.color.White)
            ));
        }
    }
}
