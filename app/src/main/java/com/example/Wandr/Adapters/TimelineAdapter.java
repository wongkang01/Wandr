package com.example.Wandr.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Models.Day;
import com.example.Wandr.R;
import com.example.Wandr.Activities.AddActivitiesActivity;
import com.example.Wandr.Activities.PlanTripActivity;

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
        holder.tvDayNumber.setText(String.format("Day %d", day.getDayNumber()));

        // Setup activities adapter
        ActivitiesAdapter activitiesAdapter = new ActivitiesAdapter(day.getActivities(), false);
        holder.rvActivities.setLayoutManager(new LinearLayoutManager(context));
        holder.rvActivities.setAdapter(activitiesAdapter);

        holder.btnAddActivity.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddActivitiesActivity.class);
            intent.putExtra("day_number", day.getDayNumber());
            ((PlanTripActivity) context).startActivityForResult(intent, PlanTripActivity.REQUEST_CODE_ADD_ACTIVITY);
        });
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        TextView tvDayNumber;
        RecyclerView rvActivities;
        ImageButton btnAddActivity;

        DayViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayNumber = itemView.findViewById(R.id.tvDayNumber);
            rvActivities = itemView.findViewById(R.id.rvActivities);
            btnAddActivity = itemView.findViewById(R.id.btnAddActivity);
        }
    }
} 