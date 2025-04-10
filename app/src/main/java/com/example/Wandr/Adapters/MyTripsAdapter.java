package com.example.Wandr.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Models.ItineraryItem;
import com.example.Wandr.R;

import java.util.List;

public class MyTripsAdapter extends RecyclerView.Adapter<MyTripsAdapter.TripViewHolder> {
    private List<ItineraryItem> trips;
    private OnTripClickListener listener;

    public interface OnTripClickListener {
        void onTripClick(ItineraryItem trip);
    }

    public MyTripsAdapter(List<ItineraryItem> trips, OnTripClickListener listener) {
        this.trips = trips;
        this.listener = listener;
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
            tripDuration.setText(trip.getDuration());
            
            // Set default image for now
            tripImage.setImageResource(R.drawable.ic_trip_placeholder);
        }
    }
} 