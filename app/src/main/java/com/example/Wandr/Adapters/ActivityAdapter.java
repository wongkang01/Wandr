package com.example.Wandr.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.Wandr.Activities.ActPageActivity;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.R;
import java.util.List;

public class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ActivityViewHolder> {
    private Context context;
    private List<ActivityItem> activities;

    public ActivityAdapter(Context context, List<ActivityItem> activities) {
        this.context = context;
        this.activities = activities;
    }

    @NonNull
    @Override
    public ActivityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_activity, parent, false);
        return new ActivityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ActivityViewHolder holder, int position) {
        ActivityItem activity = activities.get(position);
        
        // Load image using Glide
        Glide.with(context)
            .load(activity.getThumbnail())
            .into(holder.activityImage);
        
        holder.activityTitle.setText(activity.getTitle());
        holder.activityLocation.setText(activity.getLocation());
        
        // Set click listener to navigate to activity details
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ActPageActivity.class);
            intent.putExtra("activity_id", activity.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return activities.size();
    }

    static class ActivityViewHolder extends RecyclerView.ViewHolder {
        ImageView activityImage;
        TextView activityTitle;
        TextView activityLocation;

        ActivityViewHolder(@NonNull View itemView) {
            super(itemView);
            activityImage = itemView.findViewById(R.id.activity_image);
            activityTitle = itemView.findViewById(R.id.activity_title);
            activityLocation = itemView.findViewById(R.id.activity_location);
        }
    }
} 