package com.example.Wandr.Fragments;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
<<<<<<< Updated upstream
<<<<<<< Updated upstream
import android.widget.TextView;
=======
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.R;

import java.util.ArrayList;

public class ExplorePageRV {
    RecyclerView rv;
    ArrayList<String> dataSource;
    LinearLayoutManager linearLayoutManager;
    MyRvAdapter myRvAdapter;

    class MyRvAdapter extends RecyclerView.Adapter<MyRvAdapter.MyHolder> {
        ArrayList<String> data;

        public MyRvAdapter(ArrayList<String> data) {
            this.data = data;
        }

        @NonNull
        @Override
        public MyHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
<<<<<<< Updated upstream
<<<<<<< Updated upstream
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.explore_rv_item, parent, false);
=======
            View view = LayoutInflater.from(ActivityHorizontalRV.this).inflate(R.layout.explore_rv_item, parent, false);
>>>>>>> Stashed changes
=======
            View view = LayoutInflater.from(ActivityHorizontalRV.this).inflate(R.layout.explore_rv_item, parent, false);
>>>>>>> Stashed changes
            return new MyHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MyHolder holder, int position) {
            holder.tvTitle.setText(data.get(position));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        class MyHolder extends RecyclerView.ViewHolder {
            TextView tvTitle;

            public MyHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvTitle);
            }
        }

    }
}
