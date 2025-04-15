package com.example.Wandr.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;


import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Wandr.Models.ItemInterface;
import com.example.Wandr.R;
import com.example.Wandr.Models.ItineraryItem;

import java.util.List;

public class HorizontalItemAdapter<T extends ItemInterface> extends RecyclerView.Adapter<HorizontalItemAdapter<T>.ViewHolder> {
    private Context context;
    private List<T> items;
    private OnItemClickListener<T> listener;
    private boolean useMatchParentWidth = false;

    public interface OnItemClickListener<T> {
        void onItemClick(T item);
    }

    public HorizontalItemAdapter(Context context, List<T> items, OnItemClickListener<T> listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    public void setUseMatchParentWidth(boolean useMatchParentWidth) {
        this.useMatchParentWidth = useMatchParentWidth;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.base_card_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        T item = items.get(position);
        holder.bind(item);
        
        // Update card width based on layout type
        ViewGroup.LayoutParams params = holder.itemView.getLayoutParams();
        params.width = useMatchParentWidth ? ViewGroup.LayoutParams.MATCH_PARENT : 
            context.getResources().getDimensionPixelSize(R.dimen.card_width);
        holder.itemView.setLayoutParams(params);
    }

    @Override
    public void onViewRecycled(@NonNull ViewHolder holder) {
        super.onViewRecycled(holder);
        // Clear the image when view is recycled
        Glide.with(context).clear(holder.ivDestination);
    }

    @Override
    public int getItemViewType(int position) {
        return position; // This helps with view recycling
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public void updateItems(List<T> newItems) {
        if (newItems != null) {
            this.items = newItems;
            notifyDataSetChanged();
        }
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvDescription;
        RatingBar ratingBar;
        TextView tvRating;
        TextView tvPrice;
        TextView tvAuthor;
        ImageView ivDestination;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            ratingBar = itemView.findViewById(R.id.ratingBar);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            ivDestination = itemView.findViewById(R.id.ivDestination);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onItemClick(items.get(position));
                }
            });
        }

        void bind(T item) {
            if (item != null) {
                tvTitle.setText(item.getTitle());
                tvDescription.setText(item.getDescription());
                ratingBar.setRating((float) item.getRating());
                tvRating.setText(String.format("%.1f", item.getRating()));

                // Check item type to display appropriate price format
                if (item instanceof ItineraryItem) {
                    // Display price range for itinerary items
                    ItineraryItem itineraryItem = (ItineraryItem) item;
                    tvPrice.setText(itineraryItem.getPriceRange());
                } else {
                    // Display numeric price for activity items
                    tvPrice.setText(String.format("$%.2f", item.getPrice()));
                }

                tvAuthor.setText(item.getOwner().getUsername());

                // Load image using Glide with optimizations
                Glide.with(context)
                        .load(item.getThumbnail())
                        .placeholder(R.drawable.placeholder_image)
                        .error(R.drawable.error_image)
                        .centerCrop()
                        .thumbnail(0.1f)
                        .into(ivDestination);
            }
        }
    }
}