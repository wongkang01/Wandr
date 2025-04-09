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

import java.util.ArrayList;
import java.util.List;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.ViewHolder> {
    private Context context;
    private List<Comment> comments;

    public CommentAdapter(Context context, List<Comment> comments) {
        this.context = context;
        this.comments = comments != null ? comments : new ArrayList<>();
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
        comments.add(0, comment); // Add to beginning of list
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

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            userAvatar = itemView.findViewById(R.id.userAvatar);
            usernameTextView = itemView.findViewById(R.id.usernameTextView);
            commentTimeTextView = itemView.findViewById(R.id.commentTimeTextView);
            commentTextTextView = itemView.findViewById(R.id.commentTextTextView);
            ratingBar = itemView.findViewById(R.id.commentRatingBar);
        }

        public void bind(Comment comment) {
            usernameTextView.setText(comment.getUsername());
            commentTimeTextView.setText(comment.getTimestamp());
            commentTextTextView.setText(comment.getText());
            
            // Show rating bar only if rating is greater than 0
            if (comment.getRating() > 0) {
                ratingBar.setVisibility(View.VISIBLE);
                ratingBar.setRating(comment.getRating());
            } else {
                ratingBar.setVisibility(View.GONE);
            }

            // Load user avatar if available
            if (comment.getUserAvatarUrl() != null && !comment.getUserAvatarUrl().isEmpty()) {
                Glide.with(context)
                    .load(comment.getUserAvatarUrl())
                    .circleCrop()
                    .placeholder(R.drawable.circle_background)
                    .into(userAvatar);
            } else {
                userAvatar.setImageResource(R.drawable.circle_background);
            }
        }
    }
}