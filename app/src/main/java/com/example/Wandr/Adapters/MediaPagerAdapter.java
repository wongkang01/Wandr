package com.example.Wandr.Adapters;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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