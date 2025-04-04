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

public class ExploreSectionAdapter extends RecyclerView.Adapter<ExploreSectionAdapter.SectionViewHolder> {
    private Context context;
    private List<ExploreSection> sections;

    public ExploreSectionAdapter(Context context, List<ExploreSection> sections) {
        this.context = context;
        this.sections = sections;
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
        
        // Set up the horizontal RecyclerView for activities
        holder.activitiesRecyclerView.setLayoutManager(
            new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        );
        holder.activitiesRecyclerView.setAdapter(
            new ActivityAdapter(context, section.getActivities())
        );
    }

    @Override
    public int getItemCount() {
        return sections.size();
    }

    static class SectionViewHolder extends RecyclerView.ViewHolder {
        TextView sectionTitle;
        RecyclerView activitiesRecyclerView;

        SectionViewHolder(@NonNull View itemView) {
            super(itemView);
            sectionTitle = itemView.findViewById(R.id.section_title);
            activitiesRecyclerView = itemView.findViewById(R.id.activities_recycler_view);
        }
    }
} 