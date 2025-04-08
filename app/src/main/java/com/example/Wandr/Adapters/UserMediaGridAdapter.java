package com.example.Wandr.Adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.R;

import java.util.List;

public class UserMediaGridAdapter extends RecyclerView.Adapter<UserMediaGridAdapter.MediaViewHolder> {
    private static final String TAG = "UserMediaGridAdapter";
    private Context context;
    private List<ActivityItem> activities;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public UserMediaGridAdapter(Context context, List<ActivityItem> activities, OnItemClickListener listener) {
        this.context = context;
        this.activities = activities;
        this.listener = listener;
        Log.d(TAG, "Adapter created with " + activities.size() + " activities");
    }

    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_media_grid, parent, false);
        return new MediaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
        ActivityItem activity = activities.get(position);
        Log.d(TAG, "Binding activity at position " + position + ": " + activity.getTitle());
        
        // Load activity image
        String thumbnailUrl = activity.getThumbnail();
        Log.d(TAG, "Loading thumbnail: " + thumbnailUrl);
        
        Glide.with(context)
            .load(thumbnailUrl)
            .centerCrop()
            .into(holder.ivMedia);

        // Set click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return activities.size();
    }

    static class MediaViewHolder extends RecyclerView.ViewHolder {
        ImageView ivMedia;

        MediaViewHolder(@NonNull View itemView) {
            super(itemView);
            ivMedia = itemView.findViewById(R.id.ivMedia);
        }
    }
} 