package com.example.Wandr.Adapters;

import android.content.Context;
import android.net.Uri;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Wandr.R;

import java.util.ArrayList;
import java.util.List;

public class MediaPagerAdapter extends RecyclerView.Adapter<MediaPagerAdapter.MediaViewHolder> {
    private final Context context;
    private final List<Uri> mediaItems;
    private static final String IMAGE_TYPE = "image";
    private static final String VIDEO_TYPE = "video";

    public MediaPagerAdapter(Context context) {
        this.context = context;
        this.mediaItems = new ArrayList<>();
    }

    public void setMediaItems(List<Uri> items) {
        mediaItems.clear();
        mediaItems.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_media_preview, parent, false);
        return new MediaViewHolder(view);
    }
    // Update the MediaPagerAdapter's createVideoView method
    private VideoView createVideoView(Context context, Uri videoUri) {
        VideoView videoView = new VideoView(context);

        // Set layout parameters to match parent with center alignment
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT);
        params.gravity = Gravity.CENTER;
        videoView.setLayoutParams(params);

        // Set video to fit CENTER_CROP style
        videoView.setOnPreparedListener(mp -> {
            // Calculate the scaling needed for the video to fill the container
            int videoWidth = mp.getVideoWidth();
            int videoHeight = mp.getVideoHeight();
            float videoProportion = (float) videoWidth / (float) videoHeight;

            int viewWidth = videoView.getWidth();
            int viewHeight = videoView.getHeight();
            float viewProportion = (float) viewWidth / (float) viewHeight;

            // Set the scale type based on orientation
            if (videoProportion > viewProportion) {
                // Landscape video or wider than the view
                ViewGroup.LayoutParams layoutParams = videoView.getLayoutParams();
                layoutParams.height = viewHeight;
                layoutParams.width = (int) (viewHeight * videoProportion);
                videoView.setLayoutParams(layoutParams);
            } else {
                // Portrait video or taller than the view
                ViewGroup.LayoutParams layoutParams = videoView.getLayoutParams();
                layoutParams.width = viewWidth;
                layoutParams.height = (int) (viewWidth / videoProportion);
                videoView.setLayoutParams(layoutParams);
            }

            // Start playing when ready
            mp.setLooping(true);
            mp.start();
        });

        videoView.setVideoURI(videoUri);

        return videoView;
    }
    @Override
    public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
        Uri mediaUri = mediaItems.get(position);
        String mimeType = context.getContentResolver().getType(mediaUri);
        
        if (mimeType != null) {
            if (mimeType.startsWith(IMAGE_TYPE)) {
                holder.setupImage(mediaUri);
            } else if (mimeType.startsWith(VIDEO_TYPE)) {
                holder.setupVideo(mediaUri);
            }
        }
    }

    @Override
    public int getItemCount() {
        return mediaItems.size();
    }

    static class MediaViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageView;
        private final VideoView videoView;

        MediaViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            videoView = itemView.findViewById(R.id.videoView);
        }

        void setupImage(Uri uri) {
            imageView.setVisibility(View.VISIBLE);
            videoView.setVisibility(View.GONE);
            
            Glide.with(itemView.getContext())
                .load(uri)
                .centerCrop()
                .into(imageView);
        }

        void setupVideo(Uri uri) {
            imageView.setVisibility(View.GONE);
            videoView.setVisibility(View.VISIBLE);
            
            videoView.setVideoURI(uri);
            videoView.setOnPreparedListener(mp -> {
                mp.setLooping(true);
                videoView.start();
            });
        }
    }
} 