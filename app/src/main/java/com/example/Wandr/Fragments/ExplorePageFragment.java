package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Adapters.CountrySectionsAdapter;
import com.example.Wandr.Adapters.DestinationsAdapter;
import com.example.Wandr.Models.CountrySection;
import com.example.Wandr.Models.Destination;
import com.example.Wandr.R;

import java.util.ArrayList;
import java.util.List;

public class ExplorePageFragment extends Fragment implements DestinationsAdapter.OnDestinationClickListener {
    private RecyclerView rvCountrySections;
    private CountrySectionsAdapter countrySectionsAdapter;
    private List<CountrySection> countrySections;

    public ExplorePageFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initializeData();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                           Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore_page, container, false);
        
        // Initialize RecyclerView
        rvCountrySections = view.findViewById(R.id.rvCountrySections);
        rvCountrySections.setLayoutManager(new LinearLayoutManager(getContext()));
        
        // Set up adapter
        countrySectionsAdapter = new CountrySectionsAdapter(getContext(), countrySections, this);
        rvCountrySections.setAdapter(countrySectionsAdapter);

        return view;
    }

    private void initializeData() {
        countrySections = new ArrayList<>();

        // Thailand section
        CountrySection thailand = new CountrySection("Thailand");
        thailand.addDestination(new Destination(
            "Suanphung Highland",
            "Beautiful highland area with scenic views",
            4.7,
            3,
            "",
            "Joshua"
        ));
        thailand.addDestination(new Destination(
            "Hin Khao Ngu Park",
            "Natural park with stunning rock formations",
            4.7,
            3,
            "",
            "Joshua"
        ));
        countrySections.add(thailand);

        // Italy section
        CountrySection italy = new CountrySection("Italy");
        italy.addDestination(new Destination(
            "Colosseum",
            "Ancient amphitheater in Rome",
            4.7,
            3,
            "",
            "Joshua"
        ));
        italy.addDestination(new Destination(
            "Savoca Church",
            "Historic church with beautiful architecture",
            4.7,
            3,
            "",
            "Joshua"
        ));
        italy.addDestination(new Destination(
            "Taormina",
            "Scenic coastal town in Sicily",
            4.7,
            3,
            "",
            "Joshua"
        ));
        countrySections.add(italy);

        // Japan section
        CountrySection japan = new CountrySection("Japan");
        japan.addDestination(new Destination(
            "Mount Fuji",
            "Iconic mountain and cultural symbol",
            4.8,
            2,
            "",
            "Joshua"
        ));
        countrySections.add(japan);
    }

    @Override
    public void onDestinationClick(Destination destination) {
        Intent intent = new Intent(getContext(), Destination.class);
        intent.putExtra("destination_name", destination.getName());
        intent.putExtra("destination_description", destination.getDescription());
        intent.putExtra("destination_rating", destination.getRating());
        intent.putExtra("destination_price_level", destination.getPriceLevel());
        intent.putExtra("destination_author", destination.getAuthorName());
        startActivity(intent);
    }
}