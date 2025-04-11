package com.example.Wandr.Fragments;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Adapters.CommentAdapter;
import com.example.Wandr.Models.Comment;
import com.example.Wandr.R;
import com.example.Wandr.Utils.JsonUtils;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.ArrayList;

public class CommentPageFragment extends BottomSheetDialogFragment {
    private static final String TAG = "CommentPageFragment";
    private RecyclerView commentsRecyclerView;
    private TextInputEditText commentInput;
    private MaterialButton postButton;
    private RatingBar ratingBar;
    private CommentAdapter commentAdapter;
    private String activityId; // ID of the activity being commented on
    private OnDismissListener onDismissListener;
    private OnCommentAddedListener onCommentAddedListener;
    private float currentRating = 0f;

    public interface OnDismissListener {
        void onDismiss();
    }

    public interface OnCommentAddedListener {
        void onCommentAdded(Comment comment);
    }

    public void setOnDismissListener(OnDismissListener listener) {
        this.onDismissListener = listener;
    }

    public void setOnCommentAddedListener(OnCommentAddedListener listener) {
        this.onCommentAddedListener = listener;
    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);
        if (onDismissListener != null) {
            onDismissListener.onDismiss();
        }
    }

    public static CommentPageFragment newInstance(String activityId) {
        CommentPageFragment fragment = new CommentPageFragment();
        Bundle args = new Bundle();
        args.putString("activity_id", activityId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.AppBottomSheetDialogTheme);
        if (getArguments() != null) {
            activityId = getArguments().getString("activity_id");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_comment_page, container, false);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog bottomSheetDialog = (BottomSheetDialog) dialogInterface;
            setupFullHeight(bottomSheetDialog);
        });
        return dialog;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        commentsRecyclerView = view.findViewById(R.id.commentsRecyclerView);
        commentInput = view.findViewById(R.id.commentInput);
        postButton = view.findViewById(R.id.postButton);
        ratingBar = view.findViewById(R.id.ratingBar);

        // Set up RecyclerView
        commentAdapter = new CommentAdapter(requireContext(), new ArrayList<>());
        commentsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        commentsRecyclerView.setAdapter(commentAdapter);
        
        // Set up rating bar listener
        ratingBar.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
            currentRating = rating;
        });

        // Set up click listeners
        postButton.setOnClickListener(v -> handlePostComment());

        // Load existing comments
        loadComments();
    }

    private void setupFullHeight(BottomSheetDialog bottomSheetDialog) {
        View bottomSheet = bottomSheetDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            behavior.setSkipCollapsed(true);
        }
    }

    private void handlePostComment() {
        String commentText = commentInput.getText().toString().trim();
        
        // Check if comment is provided
        if (commentText.isEmpty()) {
            Toast.makeText(requireContext(), "Please add a comment", Toast.LENGTH_SHORT).show();
            return;
        }

        String commentId = UUID.randomUUID().toString();
        String timestamp = new SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault())
            .format(new Date());

        // For demo purposes, using a mock user
        String mockUserId = UUID.randomUUID().toString();
        String mockUsername = "user_" + mockUserId.substring(0, 4);

        Comment newComment = new Comment(
            commentId,
            mockUserId,
            mockUsername,
            commentText,
            timestamp,
            null, // No photo URL for now
            currentRating // Include the rating if provided
        );

        // Add to JSON file
        boolean success = JsonUtils.addCommentToActivity(requireContext(), activityId, newComment);
        if (success) {
            // Add to RecyclerView
            commentAdapter.addComment(newComment);
            
            // Clear inputs
            commentInput.setText("");
            ratingBar.setRating(0f);
            currentRating = 0f;
            
            commentsRecyclerView.smoothScrollToPosition(0);
            Toast.makeText(requireContext(), "Comment posted successfully", Toast.LENGTH_SHORT).show();
            
            // Notify the activity that a comment was added
            if (onCommentAddedListener != null) {
                onCommentAddedListener.onCommentAdded(newComment);
            }
        } else {
            Toast.makeText(requireContext(), "Failed to post comment", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadComments() {
        if (activityId != null) {
            Log.d(TAG, "Loading comments for activity ID: " + activityId);
            List<Comment> comments = JsonUtils.getCommentsForActivity(requireContext(), activityId);
            for (Comment comment : comments) {
                commentAdapter.addComment(comment);
            }
        } else {
            Log.e(TAG, "activityId is null when trying to load comments");
        }
    }
} 