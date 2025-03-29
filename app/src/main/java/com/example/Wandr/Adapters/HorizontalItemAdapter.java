package com.example.Wandr.Adapters;

import android.content.Context;
import android.os.AsyncTask;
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

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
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

            // Check if the URL is valid and points to an image
            new CheckImageUrlTask(ivDestination).execute(item.getThumbnail());
        }
    }

    private static class CheckImageUrlTask extends AsyncTask<String, Void, Boolean> {
        private ImageView imageView;
        private String imageUrl;

        public CheckImageUrlTask(ImageView imageView) {
            this.imageView = imageView;
        }

        @Override
        protected Boolean doInBackground(String... urls) {
            imageUrl = urls[0];
            try {
                HttpURLConnection connection = (HttpURLConnection) new URL(imageUrl).openConnection();
                connection.setRequestMethod("HEAD");
                connection.connect();
                String contentType = connection.getContentType();
                return contentType.startsWith("image/");
            } catch (IOException e) {
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean isValidImage) {
            if (isValidImage) {
                // Load image using Glide
                Glide.with(imageView.getContext())
                        .load(imageUrl)
                        .into(imageView);
            } else {
                // Handle the case where the URL is not a valid image
                imageView.setImageDrawable(null); // or any default image
            }
        }
    }

    public interface OnItemClickListener {
        void onItemClick(ActivityItem item);
    }
}