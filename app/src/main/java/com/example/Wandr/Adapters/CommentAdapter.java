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
import com.example.Wandr.Models.Comment;
import com.example.Wandr.R;
import com.example.Wandr.Utils.LanguageUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.ViewHolder> {
    private Context context;
    private List<Comment> comments;
    private LanguageUtils languageUtils;

    public CommentAdapter(Context context, List<Comment> comments) {
        this.context = context;
        this.comments = comments != null ? comments : new ArrayList<>();
        this.languageUtils = new LanguageUtils(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_comment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Comment comment = comments.get(position);
        holder.bind(comment);
    }

    @Override
    public int getItemCount() {
        return comments.size();
    }

    public void addComment(Comment comment) {
        comments.add(0, comment);
        notifyItemInserted(0);
    }

    public void setComments(List<Comment> comments) {
        this.comments = comments != null ? comments : new ArrayList<>();
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private ImageView userAvatar;
        private TextView usernameTextView;
        private TextView commentTimeTextView;
        private TextView commentTextTextView;
        private RatingBar ratingBar;
        private MaterialButton btnTranslate;
        private String originalText;
        private boolean isTranslated = false;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            userAvatar = itemView.findViewById(R.id.userAvatar);
            usernameTextView = itemView.findViewById(R.id.usernameTextView);
            commentTimeTextView = itemView.findViewById(R.id.commentTimeTextView);
            commentTextTextView = itemView.findViewById(R.id.commentTextTextView);
            ratingBar = itemView.findViewById(R.id.commentRatingBar);
            btnTranslate = itemView.findViewById(R.id.btnTranslate);
        }

        public void bind(Comment comment) {
            usernameTextView.setText(comment.getUsername());
            commentTimeTextView.setText(comment.getTimestamp());
            originalText = comment.getText();
            commentTextTextView.setText(originalText);
            
            if (comment.getRating() > 0) {
                ratingBar.setVisibility(View.VISIBLE);
                ratingBar.setRating(comment.getRating());
            } else {
                ratingBar.setVisibility(View.GONE);
            }

            if (comment.getUserAvatarUrl() != null && !comment.getUserAvatarUrl().isEmpty()) {
                Glide.with(context)
                    .load(comment.getUserAvatarUrl())
                    .circleCrop()
                    .placeholder(R.drawable.circle_background)
                    .into(userAvatar);
            } else {
                userAvatar.setImageResource(R.drawable.circle_background);
            }

            // Check if translation is needed
            languageUtils.detectLanguage(originalText)
                .thenAccept(languageCode -> {
                    if (languageCode != null && !languageCode.equals(languageUtils.getDeviceLanguage())) {
                        btnTranslate.setVisibility(View.VISIBLE);
                        btnTranslate.setOnClickListener(v -> {
                            if (!isTranslated) {
                                languageUtils.translateText(originalText, languageCode, languageUtils.getDeviceLanguage())
                                    .thenAccept(translatedText -> {
                                        commentTextTextView.setText(translatedText);
                                        btnTranslate.setText("Show Original");
                                        isTranslated = true;
                                    });
                            } else {
                                commentTextTextView.setText(originalText);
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
}