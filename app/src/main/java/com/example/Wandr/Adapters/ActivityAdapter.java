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
import java.util.Locale;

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
        holder.tvActivityName.setText(activity.getTitle());
        holder.tvActivityLocation.setText(activity.getLocation());
        holder.tvActivityPrice.setText(String.format(Locale.getDefault(), "$%.2f", activity.getPrice()));

        if (activity.getThumbnail() != null && !activity.getThumbnail().isEmpty()) {
            Glide.with(context)
                .load(activity.getThumbnail())
                .into(holder.ivActivityImage);
        }
        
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
        ImageView ivActivityImage;
        TextView tvActivityName;
        TextView tvActivityLocation;
        TextView tvActivityPrice;

        ActivityViewHolder(@NonNull View itemView) {
            super(itemView);
            ivActivityImage = itemView.findViewById(R.id.ivActivityImage);
            tvActivityName = itemView.findViewById(R.id.tvActivityName);
            tvActivityLocation = itemView.findViewById(R.id.tvActivityLocation);
            tvActivityPrice = itemView.findViewById(R.id.tvActivityPrice);
        }
    }
} 