package com.example.Wandr.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Models.ExploreSection;
import com.example.Wandr.Models.ItemInterface;
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;

import java.util.Arrays;
import java.util.List;

public class ExploreSectionsAdapter<T extends ItemInterface> extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    public interface TagFilterListener {
        void filterSections(String query);
        void filterSectionsByTag(String tag);
    }

    private static final int VIEW_TYPE_TAGS = 0;
    private static final int VIEW_TYPE_SECTION = 1;
    
    private final Context context;
    private final TagFilterListener filterListener;
    private final List<ExploreSection<T>> sections;
    private final HorizontalItemAdapter.OnItemClickListener<T> itemClickListener;
    private MaterialButton selectedButton;
    private boolean isFilterSelected = false;

    public ExploreSectionsAdapter(Context context, TagFilterListener filterListener, List<ExploreSection<T>> sections,
                                HorizontalItemAdapter.OnItemClickListener<T> itemClickListener) {
        this.context = context;
        this.filterListener = filterListener;
        this.sections = sections;
        this.itemClickListener = itemClickListener;
    }

    public void setFilterSelected(boolean selected) {
        this.isFilterSelected = selected;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_TAGS) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_tags_section, parent, false);
            return new TagsViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_explore_section, parent, false);
            return new SectionViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder.getClass() == TagsViewHolder.class) {
            setupTagButtons(((TagsViewHolder) holder).tagsContainer);
        } else if (holder.getClass() == SectionViewHolder.class) {
            ExploreSection<T> section = sections.get(position - 1); // Adjust for tags section
            SectionViewHolder sectionHolder = (SectionViewHolder) holder;
            sectionHolder.bind(section);
        }
    }

    @Override
    public int getItemCount() {
        return sections.size() + 1; // Add 1 for tags section
    }

    @Override
    public int getItemViewType(int position) {
        return position == 0 ? VIEW_TYPE_TAGS : VIEW_TYPE_SECTION;
    }

    private void setupTagButtons(LinearLayout container) {
        container.removeAllViews();

        List<String> predefinedTags = Arrays.asList(
            "Popular", "Food & Drinks", "Attractions", "Museums", "Shopping",
            "Groceries", "Hotels", "Green", "America", "Asia", "Australia",
            "Europe", "Antarctica", "Africa"
        );

        for (String tag : predefinedTags) {
            View buttonView = LayoutInflater.from(context).inflate(R.layout.item_tag_button, container, false);
            MaterialButton button = buttonView.findViewById(R.id.tagButton);
            button.setText(tag);

            button.setOnClickListener(v -> {
                if (selectedButton != null && selectedButton != button) {
                    resetButtonStyle(selectedButton);
                }

                if (selectedButton == button) {
                    resetButtonStyle(button);
                    selectedButton = null;
                    filterListener.filterSections("");
                } else {
                    setSelectedButtonStyle(button);
                    selectedButton = button;
                    filterListener.filterSectionsByTag(tag);
                }
            });

            container.addView(buttonView);
        }
    }

    private void resetButtonStyle(MaterialButton button) {
        if (button != null) {
            button.setBackgroundColor(context.getResources().getColor(R.color.White));
            button.setStrokeColor(android.content.res.ColorStateList.valueOf(context.getResources().getColor(R.color.textbox_color)));
            button.setTextColor(context.getResources().getColor(R.color.SecondaryText));
        }
    }

    private void setSelectedButtonStyle(MaterialButton button) {
        if (button != null) {
            button.setBackgroundColor(context.getResources().getColor(R.color.SecondaryBlue));
            button.setStrokeColor(android.content.res.ColorStateList.valueOf(context.getResources().getColor(R.color.PrimaryBlue)));
            button.setTextColor(context.getResources().getColor(R.color.PrimaryBlue));
        }
    }

    private static class TagsViewHolder extends RecyclerView.ViewHolder {
        LinearLayout tagsContainer;

        TagsViewHolder(@NonNull View itemView) {
            super(itemView);
            tagsContainer = itemView.findViewById(R.id.tagsLinearLayout);
        }
    }

    private class SectionViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;
        RecyclerView itemsRecyclerView;

        SectionViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.sectionTitle);
            itemsRecyclerView = itemView.findViewById(R.id.itemsRecyclerView);
            
            // Set up horizontal RecyclerView
            itemsRecyclerView.setLayoutManager(
                isFilterSelected ? 
                new GridLayoutManager(context, 2) :
                new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            );
        }

        void bind(ExploreSection<T> section) {
            titleTextView.setText(section.getTitle());
            HorizontalItemAdapter<T> adapter = new HorizontalItemAdapter<>(context, section.getItems(), itemClickListener);
            itemsRecyclerView.setAdapter(adapter);
        }
    }
}