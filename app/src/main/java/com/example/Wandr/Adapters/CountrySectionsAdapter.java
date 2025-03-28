package com.example.Wandr.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Models.CountrySection;
import com.example.Wandr.Models.Destination;
import com.example.Wandr.R;

import java.util.List;

public class CountrySectionsAdapter extends RecyclerView.Adapter<CountrySectionsAdapter.CountrySectionViewHolder> {
    private Context context;
    private List<CountrySection> sections;
    private DestinationsAdapter.OnDestinationClickListener destinationClickListener;

    public CountrySectionsAdapter(Context context, List<CountrySection> sections, 
                                DestinationsAdapter.OnDestinationClickListener listener) {
        this.context = context;
        this.sections = sections;
        this.destinationClickListener = listener;
    }

    @NonNull
    @Override
    public CountrySectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.country_section_item, parent, false);
        return new CountrySectionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CountrySectionViewHolder holder, int position) {
        CountrySection section = sections.get(position);
        holder.bind(section);
    }

    @Override
    public int getItemCount() {
        return sections.size();
    }

    class CountrySectionViewHolder extends RecyclerView.ViewHolder {
        TextView tvCountryName;
        RecyclerView rvDestinations;

        public CountrySectionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCountryName = itemView.findViewById(R.id.tvCountryName);
            rvDestinations = itemView.findViewById(R.id.rvDestinations);
            
            // Set up horizontal layout for destinations
            rvDestinations.setLayoutManager(
                new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            );
        }

        void bind(CountrySection section) {
            tvCountryName.setText(section.getCountryName());
            
            // Set up destinations adapter
            DestinationsAdapter destinationsAdapter = new DestinationsAdapter(
                context, 
                section.getDestinations(),
                destinationClickListener
            );
            rvDestinations.setAdapter(destinationsAdapter);
        }
    }
} 