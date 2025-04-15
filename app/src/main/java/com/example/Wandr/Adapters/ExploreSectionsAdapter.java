package com.example.Wandr.Adapters;

import android.content.Context;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Models.ExploreSection;
import com.example.Wandr.Models.ItemInterface;
import com.example.Wandr.R;

import java.util.ArrayList;
import java.util.List;

public class ExploreSectionsAdapter<T extends ItemInterface> extends RecyclerView.Adapter<ExploreSectionsAdapter<T>.SectionViewHolder> {
    private Context context;
    private List<ExploreSection<T>> sections;
    private HorizontalItemAdapter.OnItemClickListener<T> itemClickListener;
    private boolean isFilterSelected = false;

    public ExploreSectionsAdapter(Context context, List<ExploreSection<T>> sections,
                                  HorizontalItemAdapter.OnItemClickListener<T> itemClickListener) {
        this.context = context;
        this.sections = sections;
        this.itemClickListener = itemClickListener;
    }

    public void setFilterSelected(boolean isSelected) {
        this.isFilterSelected = isSelected;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_explore_section, parent, false);
        return new SectionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SectionViewHolder holder, int position) {
        ExploreSection<T> section = sections.get(position);
        holder.bind(section);
    }

    @Override
    public void onViewRecycled(@NonNull SectionViewHolder holder) {
        super.onViewRecycled(holder);
        // Clear any pending operations or animations
        holder.rvItems.clearOnScrollListeners();
    }

    @Override
    public int getItemViewType(int position) {
        return position; // This helps with view recycling
    }

    @Override
    public int getItemCount() {
        return sections != null ? sections.size() : 0;
    }

    public void updateSections(List<ExploreSection<T>> newSections) {
        // Use DiffUtil for more efficient updates
        this.sections = newSections;
        notifyDataSetChanged();
    }

    class SectionViewHolder extends RecyclerView.ViewHolder {
        TextView tvSectionTitle;
        RecyclerView rvItems;
        HorizontalItemAdapter<T> adapter;

        SectionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSectionTitle = itemView.findViewById(R.id.tvSectionTitle);
            rvItems = itemView.findViewById(R.id.rvHorizontalItems);
            
            // Initialize adapter once
            adapter = new HorizontalItemAdapter<>(context, new ArrayList<>(), itemClickListener);
            rvItems.setAdapter(adapter);
        }

        void bind(ExploreSection<T> section) {
            tvSectionTitle.setText(section.getTitle());

            // Set up layout manager based on filter selection
            if (isFilterSelected) {
                // Use grid layout when filter is selected
                GridLayoutManager layoutManager = new GridLayoutManager(context, 2);
                layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
                    @Override
                    public int getSpanSize(int position) {
                        return 1;
                    }
                });
                rvItems.setLayoutManager(layoutManager);
                
                // Set width to match_parent for grid layout
                ViewGroup.LayoutParams params = rvItems.getLayoutParams();
                params.width = ViewGroup.LayoutParams.MATCH_PARENT;
                rvItems.setLayoutParams(params);
                
                // Update adapter to use match_parent width
                adapter.setUseMatchParentWidth(true);
            } else {
                // Use horizontal layout when no filter is selected
                LinearLayoutManager layoutManager = new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false);
                rvItems.setLayoutManager(layoutManager);
                
                // Set fixed width for horizontal layout
                ViewGroup.LayoutParams params = rvItems.getLayoutParams();
                params.width = ViewGroup.LayoutParams.WRAP_CONTENT;
                rvItems.setLayoutParams(params);
                
                // Update adapter to use fixed width
                adapter.setUseMatchParentWidth(false);
            }

            // Update adapter data instead of creating new adapter
            adapter.updateItems(section.getItems());
        }
    }

    private static class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {
        private int spanCount;
        private int spacing;
        private boolean includeEdge;

        public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
            this.spanCount = spanCount;
            this.spacing = spacing;
            this.includeEdge = includeEdge;
        }

        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
            int position = parent.getChildAdapterPosition(view);
            int column = position % spanCount;

            if (includeEdge) {
                outRect.left = spacing - column * spacing / spanCount;
                outRect.right = (column + 1) * spacing / spanCount;
                if (position < spanCount) {
                    outRect.top = spacing;
                }
                outRect.bottom = spacing;
            } else {
                outRect.left = column * spacing / spanCount;
                outRect.right = spacing - (column + 1) * spacing / spanCount;
                if (position >= spanCount) {
                    outRect.top = spacing;
                }
            }
        }
    }
}