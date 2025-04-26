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
import android.widget.ImageButton;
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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VideoPlayerAdapter extends RecyclerView.Adapter<VideoPlayerAdapter.VideoViewHolder> {
    private static final String TAG = "VideoPlayerAdapter";
    private Context context;
    private List<VideoItem> videoItems;
    private final List<ExoPlayer> players = new ArrayList<>();
    private static final int MAX_LINES_COLLAPSED = 2;
    private OnVideoInteractionListener interactionListener;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final LruCache<String, Bitmap> thumbnailCache;
    private static final int THUMBNAIL_CACHE_SIZE = 10 * 1024 * 1024; // 10MB cache
    private ExoPlayer currentPlayingPlayer;
    private int currentPlayingPosition = -1;

    public interface OnVideoInteractionListener {
        void onCommentClick(int position);
    }

    public void changeVideo(int position) {
        if (currentPlayingPosition != position) {
            if (currentPlayingPlayer != null) {
                currentPlayingPlayer.seekTo(0);
                currentPlayingPlayer.pause();
            }
            currentPlayingPosition = position;
            ExoPlayer player = players.get(position);
            player.setPlayWhenReady(true);
            currentPlayingPlayer = player;
        }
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

//    @Override
//    public void onViewRecycled(@NonNull VideoViewHolder holder) {
//        super.onViewRecycled(holder);
//        Log.d(TAG, "onViewRecycled: Releasing player for position");
//        holder.releaseVideo();
//    }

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
        private ImageView userProfileImage;
        private TextView usernameText;
        private TextView descriptionText;
        private MaterialButton expandDescriptionButton;
        private MaterialButton likeButton;
        private MaterialButton commentButton;
        private MaterialButton shareButton;
        private boolean isDescriptionExpanded = false;
        private ExoPlayer exoPlayer;
        private ImageButton playButton;
        private androidx.media3.ui.PlayerView playerView;



        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            initializeViews(itemView);
            setupClickListeners();
        }

        private void initializeViews(View itemView) {
            playerView = itemView.findViewById(R.id.video_player_view);
//            videoView = itemView.findViewById(R.id.video_player_view);
            userProfileImage = itemView.findViewById(R.id.user_profile_image);
            usernameText = itemView.findViewById(R.id.username_text);
            descriptionText = itemView.findViewById(R.id.description_text);
            expandDescriptionButton = itemView.findViewById(R.id.expand_description_button);
            likeButton = itemView.findViewById(R.id.like_button);
            commentButton = itemView.findViewById(R.id.comment_button);
            shareButton = itemView.findViewById(R.id.share_button);
            playButton = itemView.findViewById(R.id.exo_play);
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

            playButton.setOnClickListener(v -> {
                if (exoPlayer.isPlaying()) {
                    exoPlayer.pause();
                    currentPlayingPlayer = null;
                } else {
                    exoPlayer.play();
                    currentPlayingPlayer = exoPlayer;
                }
            });
        }

        public void bind(VideoItem item) {
            setupUserInterface(item);
            loadVideo(item.getVideoUrl());
        }

        private void loadVideo(String videoUrl) {
            Log.d(TAG, "Loading video from URL: " + videoUrl);

            // Build ExoPlayer
            exoPlayer = new ExoPlayer.Builder(playerView.getContext()).build();

            playerView.setPlayer(exoPlayer);

            // Prepare media item
            MediaItem mediaItem = MediaItem.fromUri(videoUrl);
            exoPlayer.setMediaItem(mediaItem);
            players.add(exoPlayer);
            exoPlayer.prepare();
//            if (isPlaying) {
//                exoPlayer.play();
//            }
        }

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



        public void releasePlayers() {
            for (ExoPlayer player : players) {
                if (player != null) {
                    player.release();
                }
            }
            players.clear();
            currentPlayingPlayer = null;
        }
    }
}
