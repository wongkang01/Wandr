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
import com.example.Wandr.Models.ItineraryItem;
import com.example.Wandr.R;

import java.util.List;

public class UserItineraryGridAdapter extends RecyclerView.Adapter<UserItineraryGridAdapter.ItineraryViewHolder> {
    private final Context context;
    private final List<ItineraryItem> itineraries;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public UserItineraryGridAdapter(Context context, List<ItineraryItem> itineraries, OnItemClickListener listener) {
        this.context = context;
        this.itineraries = itineraries;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ItineraryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_itinerary_grid, parent, false);
        return new ItineraryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItineraryViewHolder holder, int position) {
        ItineraryItem item = itineraries.get(position);
        
        holder.titleTextView.setText(item.getTitle());
        holder.locationTextView.setText(item.getLocation());
        holder.durationTextView.setText(String.valueOf(item.getDuration()));
        
        // Load thumbnail using Glide
        Glide.with(context)
            .load(item.getThumbnail())
            .placeholder(R.drawable.placeholder_image)
            .error(R.drawable.error_image)
            .centerCrop()
            .into(holder.thumbnailImageView);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return itineraries.size();
    }

    static class ItineraryViewHolder extends RecyclerView.ViewHolder {
        ImageView thumbnailImageView;
        TextView titleTextView;
        TextView locationTextView;
        TextView durationTextView;

        ItineraryViewHolder(@NonNull View itemView) {
            super(itemView);
            thumbnailImageView = itemView.findViewById(R.id.thumbnailImageView);
            titleTextView = itemView.findViewById(R.id.titleTextView);
            locationTextView = itemView.findViewById(R.id.locationTextView);
            durationTextView = itemView.findViewById(R.id.durationTextView);
        }
    }
} 