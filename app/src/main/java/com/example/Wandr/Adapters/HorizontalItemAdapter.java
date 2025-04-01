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
import com.example.Wandr.R;

import java.util.List;

public class HorizontalItemAdapter extends RecyclerView.Adapter<HorizontalItemAdapter.DestinationViewHolder> {

    private Context context;
    private List<ActivityItem> items;
    private OnItemClickListener itemClickListener;

    public HorizontalItemAdapter(Context context, List<ActivityItem> items, OnItemClickListener itemClickListener) {
        this.context = context;
        this.items = items;
        this.itemClickListener = itemClickListener;
    }

    @NonNull
    @Override
    public DestinationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.explore_rv_item, parent, false);
        return new DestinationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DestinationViewHolder holder, int position) {
        ActivityItem item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class DestinationViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvDescription;
        TextView tvRating;
        TextView tvPrice;
        TextView tvAuthor;
        ImageView ivDestination;

        public DestinationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            ivDestination = itemView.findViewById(R.id.ivDestination);
        }

        void bind(ActivityItem item) {
            tvTitle.setText(item.getTitle());
            tvDescription.setText(item.getDescription());
            tvRating.setText(String.format("%.1f", item.getRating()));
            tvPrice.setText(String.format("$%.2f", item.getPrice()));
            tvAuthor.setText(item.getUsername());

            // Load image using Glide
            Glide.with(context)
                    .load(item.getThumbnail())
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.error_image)
                    .centerCrop()
                    .into(ivDestination);
        }
    }

    public interface OnItemClickListener {
        void onItemClick(ActivityItem item);
    }
}