package com.example.Wandr.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Activities.PlanTripActivity;
import com.example.Wandr.Models.ItineraryItem;
import com.example.Wandr.R;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

public class ItineraryAdapter extends RecyclerView.Adapter<ItineraryAdapter.ItineraryViewHolder> {
    private final Context context;
    private final List<ItineraryItem> itineraries;

    public ItineraryAdapter(Context context, List<ItineraryItem> itineraries) {
        this.context = context;
        this.itineraries = itineraries;
    }

    @NonNull
    @Override
    public ItineraryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_itinerary, parent, false);
        return new ItineraryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItineraryViewHolder holder, int position) {
        ItineraryItem itinerary = itineraries.get(position);
        holder.bind(itinerary);
    }

    @Override
    public int getItemCount() {
        return itineraries.size();
    }

    class ItineraryViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTitle;
        private final TextView tvLocation;
        private final TextView tvDuration;
        private final TextView tvTotalCost;
        private final ChipGroup cgTags;

        public ItineraryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvTotalCost = itemView.findViewById(R.id.tvTotalCost);
            cgTags = itemView.findViewById(R.id.cgTags);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    ItineraryItem itinerary = itineraries.get(position);
                    Intent intent = new Intent(context, PlanTripActivity.class);
                    intent.putExtra("itinerary_id", itinerary.getId());
                    context.startActivity(intent);
                }
            });
        }

        public void bind(ItineraryItem itinerary) {
            tvTitle.setText(itinerary.getTitle());
            tvLocation.setText(itinerary.getLocation());
            tvDuration.setText(itinerary.getDuration());
            tvTotalCost.setText(itinerary.getPriceRange());

            // Clear existing tags
            cgTags.removeAllViews();

            // Add new tags
            for (String tag : itinerary.getTags()) {
                Chip chip = new Chip(context);
                chip.setText(tag);
                chip.setClickable(false);
                chip.setCheckable(false);
                cgTags.addView(chip);
            }
        }
    }
} 