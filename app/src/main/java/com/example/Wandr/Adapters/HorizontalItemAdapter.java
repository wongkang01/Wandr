package com.example.Wandr.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.R;

import java.util.List;

public class HorizontalItemAdapter extends RecyclerView.Adapter<HorizontalItemAdapter.ItemViewHolder> {

    private List<ActivityItem> items;
    private Context context;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(ActivityItem item);
    }

    public HorizontalItemAdapter(Context context, List<ActivityItem> items, OnItemClickListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.explore_rv_item, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        ActivityItem item = items.get(position);
        
        // Set title
        holder.tvTitle.setText(item.getTitle());
        
        // Set description
        holder.tvDescription.setText(item.getDescription());
        
        // Set rating
        holder.tvRating.setText(String.format("%.1f", item.getRating()));
        
        // Set price
        String priceText = getPriceString(item.getPrice());
        holder.tvPrice.setText(priceText);
        
        // Set author
        holder.tvAuthor.setText("By " + item.getUsername());
        
        // Set image placeholder
        // In a real app, use an image loading library like Glide or Picasso:
        // Glide.with(context).load(item.getThumbnail()).placeholder(R.drawable.placeholder).into(holder.ivDestination);
        holder.ivDestination.setImageResource(R.drawable.ic_launcher_background); // Use placeholder
        
        // Set click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    private String getPriceString(double price) {
        if (price < 20) {
            return "$";
        } else if (price < 50) {
            return "$$";
        } else {
            return "$$$";
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvDescription;
        TextView tvRating;
        TextView tvPrice;
        TextView tvAuthor;
        ImageView ivDestination;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            ivDestination = itemView.findViewById(R.id.ivDestination);
        }
    }
}