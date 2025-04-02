package com.example.Wandr.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Models.Product;
import com.example.Wandr.R;

public class ReviewAdapter extends ListAdapter<Product.Review, ReviewAdapter.ReviewViewHolder> {
    private final Context context;

    public ReviewAdapter(Context context) {
        super(new ReviewDiffCallback());
        this.context = context;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.review_item, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Product.Review review = getItem(position);
        holder.bind(review);
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvUserName;
        private final TextView tvDate;
        private final RatingBar ratingBar;
        private final TextView tvComment;
        private final TextView tvVerifiedPurchase;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvDate = itemView.findViewById(R.id.tvDate);
            ratingBar = itemView.findViewById(R.id.rbRating);
            tvComment = itemView.findViewById(R.id.tvComment);
            tvVerifiedPurchase = itemView.findViewById(R.id.tvVerifiedPurchase);
        }

        public void bind(Product.Review review) {
            tvUserName.setText(review.getUserName());
            tvDate.setText(review.getDate());
            ratingBar.setRating((float) review.getRating());
            tvComment.setText(review.getComment());
            tvVerifiedPurchase.setVisibility(review.isVerifiedPurchase() ? View.VISIBLE : View.GONE);
        }
    }

    private static class ReviewDiffCallback extends DiffUtil.ItemCallback<Product.Review> {
        @Override
        public boolean areItemsTheSame(@NonNull Product.Review oldItem, @NonNull Product.Review newItem) {
            return oldItem.getUserName().equals(newItem.getUserName()) &&
                   oldItem.getDate().equals(newItem.getDate());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Product.Review oldItem, @NonNull Product.Review newItem) {
            return oldItem.getRating() == newItem.getRating() &&
                   oldItem.getComment().equals(newItem.getComment()) &&
                   oldItem.isVerifiedPurchase() == newItem.isVerifiedPurchase();
        }
    }
} 