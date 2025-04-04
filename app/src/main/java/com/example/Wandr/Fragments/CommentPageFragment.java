package com.example.Wandr.Fragments;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Adapters.CommentAdapter;
import com.example.Wandr.Models.Comment;
import com.example.Wandr.R;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class CommentPageFragment extends BottomSheetDialogFragment {
    private RecyclerView commentsRecyclerView;
    private TextInputEditText commentInput;
    private MaterialButton postButton;
    private CommentAdapter commentAdapter;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String videoId; // ID of the video being commented on
    private OnDismissListener onDismissListener;

    public interface OnDismissListener {
        void onDismiss();
    }

    public void setOnDismissListener(OnDismissListener listener) {
        this.onDismissListener = listener;
    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);
        if (onDismissListener != null) {
            onDismissListener.onDismiss();
        }
    }

    public static CommentPageFragment newInstance(String videoId) {
        CommentPageFragment fragment = new CommentPageFragment();
        Bundle args = new Bundle();
        args.putString("video_id", videoId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.AppBottomSheetDialogTheme);
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        if (getArguments() != null) {
            videoId = getArguments().getString("video_id");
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

        // Set up RecyclerView
        commentAdapter = new CommentAdapter(requireContext());
        commentsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        commentsRecyclerView.setAdapter(commentAdapter);
        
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
        if (!commentText.isEmpty()) {
            FirebaseUser currentUser = auth.getCurrentUser();
            if (currentUser != null) {
                String commentId = UUID.randomUUID().toString();
                String timestamp = new SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault())
                    .format(new Date());

                Comment newComment = new Comment(
                    commentId,
                    currentUser.getUid(),
                    currentUser.getDisplayName(),
                    commentText,
                    timestamp,
                    currentUser.getPhotoUrl() != null ? currentUser.getPhotoUrl().toString() : null
                );

                // Add to Firestore
                db.collection("videos")
                    .document(videoId)
                    .collection("comments")
                    .document(commentId)
                    .set(newComment)
                    .addOnSuccessListener(aVoid -> {
                        // Add to RecyclerView
                        commentAdapter.addComment(newComment);
                        commentInput.setText("");
                        commentsRecyclerView.smoothScrollToPosition(0);
                    })
                    .addOnFailureListener(e -> 
                        Toast.makeText(requireContext(), "Failed to post comment", Toast.LENGTH_SHORT).show()
                    );
            }
        }
    }

    private void loadComments() {
        if (videoId != null) {
            Log.d("CommentPageFragment", "Loading comments for video ID: " + videoId);
            db.collection("videos")
                .document(videoId)
                .collection("comments")
                .orderBy("timestamp")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    Log.d("CommentPageFragment", "Successfully loaded " + queryDocumentSnapshots.size() + " comments");
                    for (Comment comment : queryDocumentSnapshots.toObjects(Comment.class)) {
                        commentAdapter.addComment(comment);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("CommentPageFragment", "Failed to load comments: " + e.getMessage());
                    Toast.makeText(requireContext(), "Failed to load comments", Toast.LENGTH_SHORT).show();
                });
        } else {
            Log.e("CommentPageFragment", "videoId is null when trying to load comments");
        }
    }
} 