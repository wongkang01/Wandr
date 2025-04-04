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
import com.example.Wandr.Models.ItemInterface;
import com.example.Wandr.R;

import java.util.List;

public class ExploreSectionsAdapter<T extends ItemInterface> extends RecyclerView.Adapter<ExploreSectionsAdapter<T>.SectionViewHolder> {
    private Context context;
    private List<ExploreSection<T>> sections;
    private HorizontalItemAdapter.OnItemClickListener<T> itemClickListener;

    public ExploreSectionsAdapter(Context context, List<ExploreSection<T>> sections,
                               HorizontalItemAdapter.OnItemClickListener<T> itemClickListener) {
        this.context = context;
        this.sections = sections;
        this.itemClickListener = itemClickListener;
    }

    @NonNull
    @Override
    public SectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_explore_section, parent, false);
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

    class SectionViewHolder extends RecyclerView.ViewHolder {
        TextView tvSectionTitle;
        RecyclerView rvHorizontalItems;

        SectionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSectionTitle = itemView.findViewById(R.id.tvSectionTitle);
            rvHorizontalItems = itemView.findViewById(R.id.rvHorizontalItems);
        }

        void bind(ExploreSection<T> section) {
            tvSectionTitle.setText(section.getTitle());

            // Set up horizontal RecyclerView
            rvHorizontalItems.setLayoutManager(
                new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            );

            HorizontalItemAdapter<T> adapter = new HorizontalItemAdapter<>(
                context, section.getItems(), itemClickListener
            );

            rvHorizontalItems.setAdapter(adapter);
        }
    }
}