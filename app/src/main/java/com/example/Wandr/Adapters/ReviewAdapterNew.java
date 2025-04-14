package com.example.Wandr.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Models.Product;
import com.example.Wandr.R;
import com.example.Wandr.Utils.LanguageUtils;
import com.google.android.material.button.MaterialButton;

import java.util.concurrent.CompletableFuture;

public class ReviewAdapterNew extends ListAdapter<Product.Review, ReviewAdapterNew.ReviewViewHolder> {
    private final Context context;
    private final LanguageUtils languageUtils;

    public ReviewAdapterNew(Context context) {
        super(new ReviewDiffCallback());
        this.context = context;
        this.languageUtils = new LanguageUtils(context);
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_review, parent, false);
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
        private final RatingBar rbRating;
        private final TextView tvComment;
        private final TextView tvVerifiedPurchase;
        private final MaterialButton btnTranslate;
        private String originalText;
        private boolean isTranslated = false;
        private final LanguageUtils languageUtils;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.reviewerName);
            tvDate = itemView.findViewById(R.id.reviewDate);
            rbRating = itemView.findViewById(R.id.reviewRating);
            tvComment = itemView.findViewById(R.id.reviewText);
            tvVerifiedPurchase = itemView.findViewById(R.id.tvVerifiedPurchase);
            btnTranslate = itemView.findViewById(R.id.btnTranslate);
            languageUtils = new LanguageUtils(itemView.getContext());
        }

        public void bind(Product.Review review) {
            tvUserName.setText(review.getUserName());
            tvDate.setText(review.getDate());
            rbRating.setRating((float) review.getRating());
            originalText = review.getComment();
            tvComment.setText(originalText);
            tvVerifiedPurchase.setVisibility(review.isVerifiedPurchase() ? View.VISIBLE : View.GONE);

            // Check if translation is needed
            languageUtils.detectLanguage(originalText)
                .thenAccept(languageCode -> {
                    if (languageCode != null && !languageCode.equals(languageUtils.getDeviceLanguage())) {
                        btnTranslate.setVisibility(View.VISIBLE);
                        btnTranslate.setOnClickListener(v -> {
                            if (!isTranslated) {
                                languageUtils.translateText(originalText, languageCode, languageUtils.getDeviceLanguage())
                                    .thenAccept(translatedText -> {
                                        tvComment.setText(translatedText);
                                        btnTranslate.setText("Show Original");
                                        isTranslated = true;
                                    });
                            } else {
                                tvComment.setText(originalText);
                                btnTranslate.setText("Translate");
                                isTranslated = false;
                            }
                        });
                    } else {
                        btnTranslate.setVisibility(View.GONE);
                    }
                });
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