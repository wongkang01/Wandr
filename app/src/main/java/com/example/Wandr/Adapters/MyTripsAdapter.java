package com.example.Wandr.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.Day;
import com.example.Wandr.Models.ItineraryItem;
import com.example.Wandr.R;

import java.util.List;

public class MyTripsAdapter extends RecyclerView.Adapter<MyTripsAdapter.TripViewHolder> {
    private List<ItineraryItem> trips;
    private OnTripClickListener listener;
    private Context context;

    public interface OnTripClickListener {
        void onTripClick(ItineraryItem trip);
    }

    public MyTripsAdapter(List<ItineraryItem> trips, OnTripClickListener listener, Context context) {
        this.trips = trips;
        this.listener = listener;
        this.context = context;
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_trip, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        ItineraryItem trip = trips.get(position);
        holder.bind(trip);
    }

    @Override
    public int getItemCount() {
        return trips.size();
    }

    class TripViewHolder extends RecyclerView.ViewHolder {
        private ImageView tripImage;
        private TextView tripTitle;
        private TextView tripLocation;
        private TextView tripDuration;

        TripViewHolder(@NonNull View itemView) {
            super(itemView);
            tripImage = itemView.findViewById(R.id.trip_image);
            tripTitle = itemView.findViewById(R.id.trip_title);
            tripLocation = itemView.findViewById(R.id.trip_location);
            tripDuration = itemView.findViewById(R.id.trip_duration);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onTripClick(trips.get(position));
                }
            });
        }

        void bind(ItineraryItem trip) {
            tripTitle.setText(trip.getTitle());
            tripLocation.setText(trip.getLocation());
            tripDuration.setText(String.valueOf(trip.getDuration()));
            
            // Load first activity thumbnail if available
            if (trip.getDays() != null && !trip.getDays().isEmpty()) {
                Day firstDay = trip.getDays().get(0);
                if (firstDay.getActivities() != null && !firstDay.getActivities().isEmpty()) {
                    ActivityItem firstActivity = firstDay.getActivities().get(0);
                    String thumbnailUrl = firstActivity.getThumbnail();
                    if (thumbnailUrl != null && !thumbnailUrl.isEmpty()) {
                        Glide.with(context)
                            .load(thumbnailUrl)
                            .centerCrop()
                            .into(tripImage);
                    }
                }
            }
        }
    }
} 