//package com.example.Wandr.adapter;
//
//import android.view.View;
//import android.widget.ImageView;
//import android.widget.ProgressBar;
//import android.widget.TextView;
//import android.widget.VideoView;
//
//import androidx.annotation.NonNull;
//
//import com.example.Wandr.R;
//import com.example.Wandr.model.VideoModel;
//import com.firebase.ui.database.FirebaseRecyclerAdapter;
//
//public class VideoAdapter extends FirebaseRecyclerAdapter<VideoModel> {
//    VideoView videoView;
//    TextView title, desc;
//    ProgressBar pbar;
//    ImageView fav;
//    boolean isFav = false;
//
//    public void MyViewHolder(@NonNull View itemView) {
//        super(itemView);
//        videoView = itemView.findViewById(R.id.singleVideoView);
//        title = itemView.findViewById(R.id.textVideoTitle);
//        desc = itemView.findViewById(R.id.textVideoDescription);
//        pbar = itemView.findViewById(R.id.singleVideoProgressBar);
//        fav = itemView.findViewById(R.id.bookmarkButton);
//    }
//}
