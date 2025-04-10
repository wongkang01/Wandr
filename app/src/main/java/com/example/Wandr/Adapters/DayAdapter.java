package com.example.Wandr.Adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Activities.AddActivitiesActivity;
import com.example.Wandr.Activities.PlanTripActivity;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.Day;
import com.example.Wandr.R;

import java.util.List;

public class DayAdapter extends RecyclerView.Adapter<DayAdapter.DayViewHolder> {
    private List<Day> days;

    public DayAdapter(List<Day> days) {
        this.days = days;
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_day, parent, false);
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
        private TextView tvDayNumber;
        private RecyclerView rvActivities;
        private ImageButton btnAddActivity;
        private ActivitiesAdapter activitiesAdapter;

        public DayViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayNumber = itemView.findViewById(R.id.tvDayNumber);
            rvActivities = itemView.findViewById(R.id.rvActivities);
            btnAddActivity = itemView.findViewById(R.id.btnAddActivity);

            // Setup RecyclerView for activities
            activitiesAdapter = new ActivitiesAdapter(null, false);
            rvActivities.setLayoutManager(new LinearLayoutManager(itemView.getContext()));
            rvActivities.setAdapter(activitiesAdapter);

            // Setup add activity button click
            btnAddActivity.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    Intent intent = new Intent(itemView.getContext(), AddActivitiesActivity.class);
                    intent.putExtra("day_number", position + 1); // Day numbers start from 1
                    ((android.app.Activity) itemView.getContext()).startActivityForResult(intent, PlanTripActivity.REQUEST_CODE_ADD_ACTIVITY);
                }
            });
        }

        public void bind(Day day) {
            tvDayNumber.setText(String.format("Day %d", day.getDayNumber()));
            activitiesAdapter.updateActivities(day.getActivities());
        }
    }

    public void updateDays(List<Day> newDays) {
        this.days = newDays;
        notifyDataSetChanged();
    }
} 