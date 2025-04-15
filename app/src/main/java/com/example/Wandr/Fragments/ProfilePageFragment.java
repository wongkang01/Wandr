package com.example.Wandr.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.Wandr.R;
import com.example.Wandr.Adapters.ProfileTabAdapter;
import com.example.Wandr.Activities.SettingsActivity;
import com.example.Wandr.Activities.PlanTripActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.bumptech.glide.Glide;
import de.hdodenhof.circleimageview.CircleImageView;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ProfilePageFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ProfilePageFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private TextView tvProfileUsername;
    private TextView tvActivitiesCount;
    private TextView tvFollowersCount;
    private TextView tvFollowingCount;
    private TextView tvLikesCount;
    private TextView tvBio;
    private ImageButton btnSettings;
    private FloatingActionButton fabPlanTrip;

    public ProfilePageFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment AccountPageFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static ProfilePageFragment newInstance(String param1, String param2) {
        ProfilePageFragment fragment = new ProfilePageFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_profile_page, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize views
        initViews(view);
        
        // Set up ViewPager and TabLayout
        setupViewPager();
        
        // Set up click listeners
        setupClickListeners();
        
        // Load user data (this would be replaced with actual data loading)
        loadUserData();
    }
    
    private void initViews(View view) {
        viewPager = view.findViewById(R.id.viewPager);
        tabLayout = view.findViewById(R.id.tabLayout);
        tvProfileUsername = view.findViewById(R.id.tvProfileUsername);
        tvActivitiesCount = view.findViewById(R.id.tvActivitiesCount);
        tvFollowersCount = view.findViewById(R.id.tvFollowersCount);
        tvFollowingCount = view.findViewById(R.id.tvFollowingCount);
        tvLikesCount = view.findViewById(R.id.tvLikesCount);
        tvBio = view.findViewById(R.id.tvBio);
        btnSettings = view.findViewById(R.id.btnSettings);
        fabPlanTrip = view.findViewById(R.id.fabPlanTrip);
    }
    
    private void setupViewPager() {
        // Initialize adapter with showAllTabs = true since this is the user's own profile
        ProfileTabAdapter tabAdapter = new ProfileTabAdapter(requireActivity(), true);
        viewPager.setAdapter(tabAdapter);
        
        // Connect TabLayout with ViewPager2
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("Activities");
                    break;
                case 1:
                    tab.setText("Itineraries");
                    break;
                case 2:
                    tab.setText("My Trips");
                    break;
                case 3:
                    tab.setText("Saved");
                    break;
            }
        }).attach();

        // Add page change listener to handle FAB visibility
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                // Show FAB only in the "My Trips" tab (position 2)
                fabPlanTrip.setVisibility(position == 2 ? View.VISIBLE : View.GONE);
            }
        });
    }
    
    private void setupClickListeners() {
        // Settings button click listener
        btnSettings.setOnClickListener(v -> {
            // Launch settings activity
            Intent settingsIntent = new Intent(getActivity(), SettingsActivity.class);
            startActivity(settingsIntent);
        });

        fabPlanTrip.setOnClickListener(v -> {
            Intent planTripIntent = new Intent(getActivity(), PlanTripActivity.class);
            startActivity(planTripIntent);
        });
    }
    
    private void loadUserData() {
        // This method would load actual user data from a database or API
        // For now, we'll just set some placeholder data
        
        tvProfileUsername.setText("@johndoe");
        tvBio.setText("Travel enthusiast and adventure seeker. Love exploring new places and meeting new people.");
        tvActivitiesCount.setText("42");
        tvFollowersCount.setText("1.2K");
        tvFollowingCount.setText("348");
        tvLikesCount.setText("5.7K");

        // Load profile picture from assets
        CircleImageView ivProfilePicture = requireView().findViewById(R.id.ivProfilePicture);
        Glide.with(this)
            .load("file:///android_asset/photo_2025-04-16_01-05-33.jpg")
            .placeholder(R.drawable.ic_profile_placeholder)
            .error(R.drawable.ic_profile_placeholder)
            .into(ivProfilePicture);
    }
}