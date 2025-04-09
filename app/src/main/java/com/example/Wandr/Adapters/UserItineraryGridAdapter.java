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

public class UserItineraryGridAdapter extends RecyclerView.Adapter<UserItineraryGridAdapter.ViewHolder> {
    private final Context context;
    private final List<ItineraryItem> itineraries;
    private final OnItemClickListener onItemClickListener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public UserItineraryGridAdapter(Context context, List<ItineraryItem> itineraries, OnItemClickListener onItemClickListener) {
        this.context = context;
        this.itineraries = itineraries;
        this.onItemClickListener = onItemClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user_itinerary, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ItineraryItem itinerary = itineraries.get(position);
        
        // Load thumbnail image
        Glide.with(context)
                .load(itinerary.getThumbnail())
                .centerCrop()
                .error(R.drawable.placeholder_image)
                .into(holder.ivThumbnail);

        // Set title
        holder.tvTitle.setText(itinerary.getTitle());

        // Set location
        holder.tvLocation.setText(itinerary.getLocation());

        // Set click listener
        holder.itemView.setOnClickListener(v -> onItemClickListener.onItemClick(position));
    }

    @Override
    public int getItemCount() {
        return itineraries.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumbnail;
        TextView tvTitle;
        TextView tvLocation;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvLocation = itemView.findViewById(R.id.tvLocation);
        }
    }
} 