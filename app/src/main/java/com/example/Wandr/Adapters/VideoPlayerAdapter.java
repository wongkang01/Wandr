package com.example.Wandr.Adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.VideoView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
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

public class VideoPlayerAdapter extends RecyclerView.Adapter<VideoPlayerAdapter.VideoViewHolder> {
    private static final String TAG = "VideoAdapter";
    private Context context;
    private List<VideoItem> videoItems;
    private static final int MAX_LINES_COLLAPSED = 2;
    private OnVideoInteractionListener interactionListener;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final LruCache<String, Bitmap> thumbnailCache;
    private static final int THUMBNAIL_CACHE_SIZE = 10 * 1024 * 1024; // 10MB cache

    public interface OnVideoInteractionListener {
        void onCommentClick(int position);
    }

    public VideoPlayerAdapter(Context context, List<VideoItem> videoItems, OnVideoInteractionListener listener) {
        this.context = context;
        this.videoItems = videoItems;
        this.interactionListener = listener;
        this.thumbnailCache = new LruCache<String, Bitmap>(THUMBNAIL_CACHE_SIZE) {
            @Override
            protected int sizeOf(String key, Bitmap value) {
                return value.getByteCount();
            }
        };
    }

    @Override
    public void onViewRecycled(@NonNull VideoViewHolder holder) {
        super.onViewRecycled(holder);
        holder.releaseVideo();
        holder.releaseThumbnail();
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_video_2, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        VideoItem item = videoItems.get(position);
        Log.d(TAG, "Binding video at position " + position + ": " + item.getVideoUrl());

        // Preload next video
        if (position < videoItems.size() - 1) {
            preloadVideo(position + 1);
        }

        holder.bind(item);
        holder.commentButton.setOnClickListener(v -> {
            if (interactionListener != null) {
                interactionListener.onCommentClick(position);
            }
        });
    }

    private void preloadVideo(int position) {
        if (position >= videoItems.size()) return;

        VideoItem nextItem = videoItems.get(position);
        executorService.execute(() -> {
            try {
                // Preload thumbnail
                Bitmap thumbnail = thumbnailCache.get(nextItem.getThumbnail());
                if (thumbnail == null) {
                    thumbnail = Glide.with(context)
                            .asBitmap()
                            .load(nextItem.getThumbnail())
                            .submit()
                            .get();
                    thumbnailCache.put(nextItem.getThumbnail(), thumbnail);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error preloading video thumbnail", e);
            }
        });
    }

    @Override
    public int getItemCount() {
        return videoItems.size();
    }

    public class VideoViewHolder extends RecyclerView.ViewHolder {
        private VideoView videoView;
        private ImageView userProfileImage;
        private TextView usernameText;
        private TextView descriptionText;
        private MaterialButton expandDescriptionButton;
        private MaterialButton likeButton;
        private MaterialButton commentButton;
        private MaterialButton shareButton;
        private boolean isDescriptionExpanded = false;
        private boolean isVideoPrepared = false;
        private String currentVideoUrl;
        private boolean isPlaying = false;
        private Bitmap currentThumbnail;
        private ExoPlayer exoPlayer;
        private androidx.media3.ui.PlayerView playerView;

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

            shareButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    VideoItem item = videoItems.get(position);
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("text/plain");
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Check out this video on Wandr!");
                    String shareText = String.format("Check out this amazing video by %s on Wandr!\n\n%s\n\nDownload Wandr to watch more amazing travel content!",
                            item.getUsername(),
                            item.getDescription());
                    shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                    context.startActivity(Intent.createChooser(shareIntent, "Share via"));
                }
            });
        }

        public void bind(VideoItem item) {
            setupUserInterface(item);
            loadVideo(item.getVideoUrl());
        }

        private void loadVideo(String videoUrl) {
            if (videoUrl == null || videoUrl.equals(currentVideoUrl)) {
                return;
            }
            releaseVideo();

            // Build ExoPlayer
            exoPlayer = new ExoPlayer.Builder(context).build();
            playerView.setPlayer(exoPlayer);

            // Prepare media item
            MediaItem mediaItem = MediaItem.fromUri(videoUrl);
            exoPlayer.setMediaItem(mediaItem);
            exoPlayer.prepare();
            currentVideoUrl = videoUrl;
            if (isPlaying) {
                exoPlayer.play();
            }
        }

//        private void setupVideoView(VideoViewHolder holder, Uri videoUri) {
//            Log.d(TAG, "Setting up video view with URL: " + videoUri);
//
//            try {
//                holder.videoView.setVideoURI(videoUri);
//                holder.currentVideoUrl = videoUri.toString();
//                holder.isVideoPrepared = false;
//                holder.isPlaying = false;
//
//                // Set video view properties for better performance
//                holder.videoView.setZOrderOnTop(false);
//                holder.videoView.setZOrderMediaOverlay(false);
//
//                holder.videoView.setOnPreparedListener(mp -> {
//                    Log.d(TAG, "Video prepared successfully for URL: " + videoUri);
//                    holder.isVideoPrepared = true;
//                    if (holder.isPlaying) {
//                        Log.d(TAG, "Starting video playback as it was marked as playing");
//                        mp.start();
//                    }
//                });
//
//                holder.videoView.setOnErrorListener((mp, what, extra) -> {
//                    Log.e(TAG, "Video error occurred - URL: " + videoUri);
//                    Log.e(TAG, "Error what: " + what + ", extra: " + extra);
//                    holder.isPlaying = false;
//                    Toast.makeText(context, "Failed to load video", Toast.LENGTH_SHORT).show();
//                    return false;
//                });
//
//                holder.videoView.setOnCompletionListener(mp -> {
//                    Log.d(TAG, "Video completed - URL: " + videoUri);
//                    holder.isPlaying = false;
//                });
//
//                holder.videoView.setOnInfoListener((mp, what, extra) -> {
//                    Log.d(TAG, "Video info - URL: " + videoUri + ", what: " + what + ", extra: " + extra);
//                    return false;
//                });
//            } catch (Exception e) {
//                Log.e(TAG, "Error setting up video view: " + e.getMessage());
//                Toast.makeText(context, "Failed to load video", Toast.LENGTH_SHORT).show();
//            }
//        }

        private void setupUserInterface(VideoItem item) {
            // Load thumbnail from cache or network
            Bitmap thumbnail = thumbnailCache.get(item.getThumbnail());
            if (thumbnail != null) {
                userProfileImage.setImageBitmap(thumbnail);
            } else {
                Glide.with(context)
                        .load(item.getThumbnail())
                        .circleCrop()
                        .error(R.drawable.default_avatar)
                        .into(userProfileImage);
            }

            usernameText.setText(item.getUsername());
            descriptionText.setText(item.getDescription());

            descriptionText.post(() -> {
                if (descriptionText.getLineCount() > MAX_LINES_COLLAPSED) {
                    expandDescriptionButton.setVisibility(View.VISIBLE);
                } else {
                    expandDescriptionButton.setVisibility(View.GONE);
                }
            });

            updateLikeButton(item);
            updateInteractionButtons();
        }

        private void updateInteractionButtons() {
            int whiteColor = context.getResources().getColor(R.color.White);
            commentButton.setIconTint(android.content.res.ColorStateList.valueOf(whiteColor));
            shareButton.setIconTint(android.content.res.ColorStateList.valueOf(whiteColor));
        }

        private void updateLikeButton(VideoItem item) {
            int tintColor = item.isLiked() ?
                    context.getResources().getColor(R.color.White) :
                    context.getResources().getColor(R.color.White);
            likeButton.setIcon(context.getDrawable(
                    item.isLiked() ? R.drawable.favorite_filled_24px : R.drawable.favorite_24px
            ));
            likeButton.setIconTint(android.content.res.ColorStateList.valueOf(tintColor));
        }

        public void releaseVideo() {
            if (exoPlayer != null) {
                exoPlayer.stop();
                exoPlayer.release();
                exoPlayer = null;
                currentVideoUrl = null;
                isPlaying = false;
            }
        }

        public void releaseThumbnail() {
            if (currentThumbnail != null) {
                currentThumbnail.recycle();
                currentThumbnail = null;
            }
        }

        public void pauseVideo() {
            Log.d(TAG, "Pausing video playback");
            isPlaying = false;
            if (videoView != null && videoView.isPlaying()) {
                videoView.pause();
            }
        }

        public void resumeVideo() {
            Log.d(TAG, "Resuming video playback");
            isPlaying = true;
            if (videoView != null && isVideoPrepared) {
                videoView.start();
            }
        }
    }
}
