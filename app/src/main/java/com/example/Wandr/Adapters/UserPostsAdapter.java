package com.example.Wandr.Adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.example.Wandr.Models.ActivityItem;
import com.example.Wandr.Models.Comment;
import com.example.Wandr.R;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.flexbox.FlexboxLayout;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.button.MaterialButton;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.json.JSONArray;
import org.json.JSONObject;

public class UserPostsAdapter extends RecyclerView.Adapter<UserPostsAdapter.PostViewHolder> {
    private Context context;
    private List<ActivityItem> posts;
    private boolean[] likedStates;
    private boolean[] bookmarkedStates;
    private OnBookmarkClickListener bookmarkClickListener;

    public interface OnBookmarkClickListener {
        void onBookmarkClick(ActivityItem post, boolean isBookmarked);
    }

    public UserPostsAdapter(Context context, List<ActivityItem> posts, OnBookmarkClickListener listener) {
        this.context = context;
        this.posts = posts != null ? posts : new ArrayList<>();
        this.likedStates = new boolean[this.posts.size()];
        this.bookmarkedStates = new boolean[this.posts.size()];
        this.bookmarkClickListener = listener;
    }

    public void updatePosts(List<ActivityItem> newPosts) {
        this.posts = newPosts != null ? newPosts : new ArrayList<>();
        this.likedStates = new boolean[this.posts.size()];
        this.bookmarkedStates = new boolean[this.posts.size()];
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user_post, parent, false);
        return new PostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        if (position < 0 || position >= posts.size()) {
            return;
        }

        ActivityItem post = posts.get(position);

        // Load post image
        String thumbnailUrl = post.getThumbnail();
        Log.d("UserPostsAdapter", "Loading thumbnail for position " + position + ": " + thumbnailUrl);
        
        Glide.with(context)
                .load(thumbnailUrl)
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.placeholder_image)
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        Log.e("UserPostsAdapter", "Failed to load image: " + thumbnailUrl + ", error: " + (e != null ? e.getMessage() : "unknown"));
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        Log.d("UserPostsAdapter", "Successfully loaded image: " + thumbnailUrl);
                        return false;
                    }
                })
                .into(holder.postImage);

        // Set username and location
        holder.username.setText(post.getOwner().getUsername());
        // Location is now handled by the bottom sheet when the button is clicked

        // Set activity title
        holder.activityTitle.setText(post.getTitle());

        // Set post description
        holder.postDescription.setText(post.getDescription());

        // Set like and comment counts
        holder.likeCount.setText(String.valueOf(post.getLikes())); // Show actual like count
        holder.commentCount.setText(String.valueOf(post.getComments().size())); // Show actual comment count

        // Set like button state
        holder.likeButton.setImageResource(
                likedStates[position] ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline
        );

        // Set bookmark button state
        holder.bookmarkButton.setImageResource(
                bookmarkedStates[position] ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_outline
        );

        // Set up click listeners
        holder.likeButton.setOnClickListener(v -> {
            likedStates[position] = !likedStates[position];
            holder.likeButton.setImageResource(
                    likedStates[position] ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline
            );
            // Update like count
            int currentLikes = post.getLikes();
            post.setLikes(likedStates[position] ? currentLikes + 1 : currentLikes - 1);
            holder.likeCount.setText(String.valueOf(post.getLikes()));
        });

        holder.commentButton.setOnClickListener(v -> showCommentsBottomSheet(post));

        holder.bookmarkButton.setOnClickListener(v -> {
            bookmarkedStates[position] = !bookmarkedStates[position];
            holder.bookmarkButton.setImageResource(
                    bookmarkedStates[position] ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_outline
            );
            if (bookmarkClickListener != null) {
                bookmarkClickListener.onBookmarkClick(post, bookmarkedStates[position]);
            }
        });

        holder.shareButton.setOnClickListener(v -> {
            // TODO: Implement share functionality
        });

        holder.locationButton.setOnClickListener(v -> showLocationBottomSheet(post));

        // Clear existing tags
        holder.tagsContainer.removeAllViews();

        // Add tags
        for (String tag : post.getTags()) {
            TextView tagView = new TextView(context);
            tagView.setText(tag);
            tagView.setBackgroundResource(R.drawable.tag_background);
            tagView.setPadding(12, 6, 12, 6);
            tagView.setTextSize(12);
            tagView.setTextColor(context.getResources().getColor(android.R.color.darker_gray));
            tagView.setLayoutParams(new FlexboxLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            // Add margin between tags
            FlexboxLayout.LayoutParams params = (FlexboxLayout.LayoutParams) tagView.getLayoutParams();
            params.setMargins(0, 0, 8, 8);
            tagView.setLayoutParams(params);
            holder.tagsContainer.addView(tagView);
        }
    }

    @Override
    public int getItemCount() {
        return posts.size();
    }

    static class PostViewHolder extends RecyclerView.ViewHolder {
        ImageView postImage;
        ImageView userAvatar;
        TextView username;
        ImageButton locationButton;
        TextView postDescription;
        ImageButton likeButton;
        TextView likeCount;
        ImageButton commentButton;
        TextView commentCount;
        ImageButton bookmarkButton;
        ImageButton shareButton;
        FlexboxLayout tagsContainer;
        TextView activityTitle;

        PostViewHolder(@NonNull View itemView) {
            super(itemView);
            postImage = itemView.findViewById(R.id.postImage);
            userAvatar = itemView.findViewById(R.id.userAvatar);
            username = itemView.findViewById(R.id.username);
            locationButton = itemView.findViewById(R.id.locationButton);
            postDescription = itemView.findViewById(R.id.postDescription);
            likeButton = itemView.findViewById(R.id.likeButton);
            likeCount = itemView.findViewById(R.id.likeCount);
            commentButton = itemView.findViewById(R.id.commentButton);
            commentCount = itemView.findViewById(R.id.commentCount);
            bookmarkButton = itemView.findViewById(R.id.bookmarkButton);
            shareButton = itemView.findViewById(R.id.shareButton);
            tagsContainer = itemView.findViewById(R.id.tagsContainer);
            activityTitle = itemView.findViewById(R.id.activityTitle);
        }
    }

    private void showCommentsBottomSheet(ActivityItem post) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(context);
        View bottomSheetView = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_comments, null);
        bottomSheetDialog.setContentView(bottomSheetView);

        // Initialize views
        RecyclerView commentsRecyclerView = bottomSheetView.findViewById(R.id.commentsRecyclerView);
        EditText commentInput = bottomSheetView.findViewById(R.id.commentInput);
        MaterialButton postButton = bottomSheetView.findViewById(R.id.postButton);
        MaterialButton closeButton = bottomSheetView.findViewById(R.id.closeButton);

        // Set up comments RecyclerView
        commentsRecyclerView.setLayoutManager(new LinearLayoutManager(context));
        CommentAdapter commentAdapter = new CommentAdapter(context, post.getComments());
        commentsRecyclerView.setAdapter(commentAdapter);

        // Set up post button click listener
        postButton.setOnClickListener(v -> {
            String commentText = commentInput.getText().toString().trim();
            if (!commentText.isEmpty()) {
                // Create new comment
                Comment newComment = new Comment(
                    UUID.randomUUID().toString(),
                    "johndoe", // Using hardcoded user for now
                    "johndoe", // Using hardcoded username for now
                    commentText,
                    String.valueOf(System.currentTimeMillis()),
                    null
                );

                // Add comment to adapter
                commentAdapter.addComment(newComment);
                commentInput.setText("");

                // Update the post's comment count
                post.getComments().add(newComment);
                notifyDataSetChanged();
            }
        });

        // Set up close button click listener
        closeButton.setOnClickListener(v -> bottomSheetDialog.dismiss());

        bottomSheetDialog.show();
    }

    private void loadComments(Context context, String postId, CommentAdapter adapter) {
        try {
            // Read the activities.json file
            String jsonString = loadJSONFromAsset(context, "sample_responses/activities.json");
            JSONArray activitiesArray = new JSONArray(jsonString);

            // Find the activity with matching ID
            for (int i = 0; i < activitiesArray.length(); i++) {
                JSONObject activity = activitiesArray.getJSONObject(i);
                if (activity.getString("id").equals(postId)) {
                    JSONArray commentsArray = activity.getJSONArray("comments");
                    List<Comment> comments = new ArrayList<>();

                    // Parse comments
                    for (int j = 0; j < commentsArray.length(); j++) {
                        JSONObject commentObj = commentsArray.getJSONObject(j);
                        JSONObject userObj = commentObj.getJSONObject("user");
                        
                        Comment comment = new Comment(
                            UUID.randomUUID().toString(),
                            userObj.getString("uuid"),
                            userObj.getString("username"),
                            commentObj.getString("text"),
                            String.valueOf(System.currentTimeMillis()),
                            null
                        );
                        comments.add(comment);
                    }

                    // Update adapter with comments
                    adapter.setComments(comments);
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String loadJSONFromAsset(Context context, String fileName) {
        String json = null;
        try {
            InputStream is = context.getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
        return json;
    }

    private void showLocationBottomSheet(ActivityItem post) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(context);
        View bottomSheetView = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_location, null);
        bottomSheetDialog.setContentView(bottomSheetView);

        // Initialize views
        TextView locationTitle = bottomSheetView.findViewById(R.id.locationTitle);
        TextView locationDetails = bottomSheetView.findViewById(R.id.locationDetails);
        ImageView mapSnapshot = bottomSheetView.findViewById(R.id.mapSnapshot);
        MaterialButton openInMapsButton = bottomSheetView.findViewById(R.id.openInMapsButton);

        // Set location details
        locationTitle.setText(post.getTitle());
        locationDetails.setText(post.getLocation());

        // TODO: Load map snapshot using Google Maps Static API
        // For now, using a placeholder
        Glide.with(context)
                .load(post.getThumbnail())
                .placeholder(R.drawable.placeholder_image)
                .into(mapSnapshot);

        // Set up open in maps button
        openInMapsButton.setOnClickListener(v -> {
            // TODO: Open location in Google Maps
            String location = post.getLocation();
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(location));
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            if (mapIntent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(mapIntent);
            } else {
                Toast.makeText(context, "Google Maps is not installed", Toast.LENGTH_SHORT).show();
            }
        });

        bottomSheetDialog.show();
    }
} 