package com.example.Wandr.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Models.ExploreSection;
import com.example.Wandr.R;

import java.util.List;

public class ExploreSectionsAdapter extends RecyclerView.Adapter<ExploreSectionsAdapter.SectionViewHolder> {

    private Context context;
    private List<ExploreSection> sections;
    private HorizontalItemAdapter.OnItemClickListener itemClickListener;

    public ExploreSectionsAdapter(Context context, List<ExploreSection> sections, 
                                HorizontalItemAdapter.OnItemClickListener itemClickListener) {
        this.context = context;
        this.sections = sections;
        this.itemClickListener = itemClickListener;
    }

    @NonNull
    @Override
    public SectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.section_layout, parent, false);
        return new SectionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SectionViewHolder holder, int position) {
        ExploreSection section = sections.get(position);
        holder.sectionTitle.setText(section.getTitle());

        // Setup the horizontal RecyclerView
        LinearLayoutManager layoutManager = new LinearLayoutManager(
                context, LinearLayoutManager.HORIZONTAL, false);
        holder.itemsRecyclerView.setLayoutManager(layoutManager);
        holder.itemsRecyclerView.setHasFixedSize(true);

        // Remove any existing item decorations
        while (holder.itemsRecyclerView.getItemDecorationCount() > 0) {
            holder.itemsRecyclerView.removeItemDecorationAt(0);
        }

        // Add minimal spacing between items
        holder.itemsRecyclerView.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(android.graphics.Rect outRect, android.view.View view,
                                     RecyclerView parent, RecyclerView.State state) {
                outRect.right = 1; // Minimal spacing between items
            }
        });

        // Set adapter
        HorizontalItemAdapter adapter = new HorizontalItemAdapter(
                context, section.getActivities(), itemClickListener);
        holder.itemsRecyclerView.setAdapter(adapter);
    }

    @Override
    public int getItemCount() {
        return sections.size();
    }

    static class SectionViewHolder extends RecyclerView.ViewHolder {
        TextView sectionTitle;
        RecyclerView itemsRecyclerView;

        public SectionViewHolder(@NonNull View itemView) {
            super(itemView);
            sectionTitle = itemView.findViewById(R.id.sectionTitle);
            itemsRecyclerView = itemView.findViewById(R.id.itemsRecyclerView);
        }
    }
}