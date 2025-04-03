package com.example.Wandr.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.R;

public class ProfileTabFragment extends Fragment {

    private static final String ARG_TAB_POSITION = "tab_position";
    private int tabPosition;
    private RecyclerView recyclerView;

    public ProfileTabFragment() {
        // Required empty public constructor
    }

    public static ProfileTabFragment newInstance(int tabPosition) {
        ProfileTabFragment fragment = new ProfileTabFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_TAB_POSITION, tabPosition);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            tabPosition = getArguments().getInt(ARG_TAB_POSITION);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_profile_tab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize RecyclerView
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        // Set up the appropriate adapter based on the tab position
        setupRecyclerView();
    }
    
    private void setupRecyclerView() {
        // This would be replaced with actual data loading and adapter setup
        // For now, we'll just show a placeholder message
        
        TextView emptyView = new TextView(requireContext());
        emptyView.setText(getTabTitle() + " content will appear here");
        emptyView.setTextSize(16);
        emptyView.setPadding(32, 32, 32, 32);
        
        // Add the empty view to the parent of the RecyclerView
        ViewGroup parent = (ViewGroup) recyclerView.getParent();
        parent.addView(emptyView);
        
        // Hide the RecyclerView for now
        recyclerView.setVisibility(View.GONE);
    }
    
    private String getTabTitle() {
        switch (tabPosition) {
            case 0:
                return "Activities";
            case 1:
                return "Itineraries";
            case 2:
                return "My Trips";
            case 3:
                return "Saved";
            default:
                return "Unknown";
        }
    }
} 