package com.example.Wandr.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Wandr.Models.Day;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.R;
import com.example.Wandr.Activities.ActPageActivity;
import com.example.Wandr.Activities.AddActivitiesActivity;
import com.example.Wandr.Activities.PlanTripActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class TimelineAdapter extends RecyclerView.Adapter<TimelineAdapter.DayViewHolder> {
    private final Context context;
    private final List<Day> days;

    public TimelineAdapter(Context context, List<Day> days) {
        this.context = context;
        this.days = days;
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_day, parent, false);
        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        Day day = days.get(position);
        holder.bind(day);
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    class DayViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvDayNumber;
        private final RecyclerView rvActivities;
        private final ImageButton btnAddActivity;
        private final ActivityAdapter activityAdapter;

        public DayViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayNumber = itemView.findViewById(R.id.tvDayNumber);
            rvActivities = itemView.findViewById(R.id.rvActivities);
            btnAddActivity = itemView.findViewById(R.id.btnAddActivity);

            // Setup RecyclerView for activities
            rvActivities.setLayoutManager(new LinearLayoutManager(context));
            activityAdapter = new ActivityAdapter(context, new ArrayList<>());
            rvActivities.setAdapter(activityAdapter);

            // Setup add activity button
            btnAddActivity.setOnClickListener(v -> {
                int dayNumber = getAdapterPosition() + 1;
                Intent intent = new Intent(context, AddActivitiesActivity.class);
                intent.putExtra("day_number", dayNumber);
                ((PlanTripActivity) context).startActivityForResult(intent, PlanTripActivity.REQUEST_CODE_ADD_ACTIVITY);
            });
        }

        public void bind(Day day) {
            tvDayNumber.setText(String.format("Day %d", day.getDayNumber()));
            activityAdapter.updateActivities(day.getActivities());
        }
    }

    class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ActivityViewHolder> {
        private final Context context;
        private List<ActivityItem> activities;

        public ActivityAdapter(Context context, List<ActivityItem> activities) {
            this.context = context;
            this.activities = activities;
        }

        public void updateActivities(List<ActivityItem> newActivities) {
            this.activities = newActivities;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ActivityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_timeline_activity, parent, false);
            return new ActivityViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ActivityViewHolder holder, int position) {
            ActivityItem activity = activities.get(position);
            holder.bind(activity);
        }

        @Override
        public int getItemCount() {
            return activities.size();
        }

        class ActivityViewHolder extends RecyclerView.ViewHolder {
            private final ImageView ivActivityThumbnail;
            private final TextView tvActivityTitle;
            private final ImageButton btnDeleteActivity;
            private final CardView cvActivity;

            public ActivityViewHolder(@NonNull View itemView) {
                super(itemView);
                ivActivityThumbnail = itemView.findViewById(R.id.ivActivityThumbnail);
                tvActivityTitle = itemView.findViewById(R.id.tvActivityTitle);
                btnDeleteActivity = itemView.findViewById(R.id.btnDeleteActivity);
                cvActivity = itemView.findViewById(R.id.cvActivity);

                // Setup delete button click listener
                btnDeleteActivity.setOnClickListener(v -> {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        new MaterialAlertDialogBuilder(context)
                            .setTitle("Delete Activity")
                            .setMessage("Are you sure you want to delete this activity?")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                // Get the day position from the parent adapter
                                int dayPosition = getBindingAdapterPosition();
                                if (dayPosition != RecyclerView.NO_POSITION) {
                                    // Remove the activity from the day
                                    Day day = days.get(dayPosition);
                                    day.getActivities().remove(position);
                                    notifyItemRemoved(position);
                                    
                                    // Update total cost in PlanTripActivity
                                    if (context instanceof PlanTripActivity) {
                                        ((PlanTripActivity) context).updateTotalCost();
                                    }
                                }
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                    }
                });
            }

            public void bind(ActivityItem activity) {
                tvActivityTitle.setText(activity.getTitle());
                // Load thumbnail image using Glide
                if (activity.getThumbnail() != null && !activity.getThumbnail().isEmpty()) {
                    Glide.with(context)
                        .load(activity.getThumbnail())
                        .placeholder(R.drawable.placeholder_image)
                        .error(R.drawable.placeholder_image)
                        .centerCrop()
                        .into(ivActivityThumbnail);
                } else {
                    ivActivityThumbnail.setImageResource(R.drawable.placeholder_image);
                }

                // Set click listener for the entire card
                cvActivity.setOnClickListener(v -> {
                    Intent intent = new Intent(context, ActPageActivity.class);
                    intent.putExtra("activity_id", activity.getId());
                    intent.putExtra("activity_title", activity.getTitle());
                    intent.putExtra("activity_description", activity.getDescription());
                    intent.putExtra("activity_location", activity.getLocation());
                    intent.putExtra("activity_price", activity.getPrice());
                    intent.putExtra("activity_time", activity.getTime());
                    intent.putExtra("activity_thumbnail", activity.getThumbnail());
                    context.startActivity(intent);
                });
            }
        }
    }
} 