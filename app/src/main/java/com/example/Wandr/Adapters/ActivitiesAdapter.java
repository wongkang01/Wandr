package com.example.Wandr.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.R;

import java.util.List;
import java.util.Locale;

public class ActivitiesAdapter extends RecyclerView.Adapter<ActivitiesAdapter.ActivityViewHolder> {
    private List<ActivityItem> activities;
    private boolean isSelectionMode;
    private OnActivitySelectedListener onActivitySelectedListener;

    public interface OnActivitySelectedListener {
        void onActivitySelected(ActivityItem activity);
    }

    public ActivitiesAdapter(List<ActivityItem> activities, boolean isSelectionMode) {
        this.activities = activities;
        this.isSelectionMode = isSelectionMode;
    }

    public void setOnActivitySelectedListener(OnActivitySelectedListener listener) {
        this.onActivitySelectedListener = listener;
    }

    public void updateActivities(List<ActivityItem> newActivities) {
        this.activities = newActivities;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ActivityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_activity, parent, false);
        return new ActivityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ActivityViewHolder holder, int position) {
        ActivityItem activity = activities.get(position);
        holder.bind(activity);
    }

    @Override
    public int getItemCount() {
        return activities != null ? activities.size() : 0;
    }

    class ActivityViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivActivityImage;
        private TextView tvActivityName;
        private TextView tvActivityLocation;
        private TextView tvActivityPrice;

        public ActivityViewHolder(@NonNull View itemView) {
            super(itemView);
            ivActivityImage = itemView.findViewById(R.id.ivActivityImage);
            tvActivityName = itemView.findViewById(R.id.tvActivityName);
            tvActivityLocation = itemView.findViewById(R.id.tvActivityLocation);
            tvActivityPrice = itemView.findViewById(R.id.tvActivityPrice);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && onActivitySelectedListener != null) {
                    onActivitySelectedListener.onActivitySelected(activities.get(position));
                }
            });
        }

        public void bind(ActivityItem activity) {
            if (activity.getThumbnail() != null && !activity.getThumbnail().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(activity.getThumbnail())
                        .into(ivActivityImage);
            }

            tvActivityName.setText(activity.getTitle());
            tvActivityLocation.setText(activity.getLocation());
            tvActivityPrice.setText(String.format(Locale.getDefault(), "$%.2f", activity.getPrice()));
        }
    }
} 