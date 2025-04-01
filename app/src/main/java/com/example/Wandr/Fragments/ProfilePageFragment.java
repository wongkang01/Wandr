package com.example.Wandr.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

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

    private View view;
    private ShapeableImageView profilePicture;
    private TextView usernameText;
    private TextView followersCount;
    private TextView followingCount;
    private TextView postsCount;
    private TextView likesCount;
    private TextView bioText;
    private MaterialButton editProfileButton;
    private TabLayout profileTabs;
    private ViewPager2 profileViewPager;

    // Sample user data (replace with actual user data from your backend)
    private String username = "@kantosaurus";
    private String bio = "Travel enthusiast | Photography lover | Adventure seeker";
    private int followers = 1234;
    private int following = 567;
    private int posts = 42;
    private int likes = 12345;
    private int profilePictureResource = R.drawable.user_profile_photo;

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
        view = inflater.inflate(R.layout.fragment_profile_page, container, false);
        initializeViews(view);
        setupProfileData();
        setupTabLayout();
        return view;
    }

    private void initializeViews(View view) {
        profilePicture = view.findViewById(R.id.profilePicture);
        usernameText = view.findViewById(R.id.usernameText);
        followersCount = view.findViewById(R.id.followersCount);
        followingCount = view.findViewById(R.id.followingCount);
        postsCount = view.findViewById(R.id.postsCount);
        likesCount = view.findViewById(R.id.likesCount);
        bioText = view.findViewById(R.id.bioText);
        editProfileButton = view.findViewById(R.id.editProfileButton);
        profileTabs = view.findViewById(R.id.profileTabs);
        profileViewPager = view.findViewById(R.id.profileViewPager);
    }

    private void setupProfileData() {
        // Set username
        usernameText.setText(username);

        // Set followers and following counts
        followersCount.setText(String.valueOf(followers));
        followingCount.setText(String.valueOf(following));
        postsCount.setText(String.valueOf(posts));
        likesCount.setText(String.valueOf(likes));

        // Set bio
        bioText.setText(bio);

        // Load profile picture using Glide
        Glide.with(this)
                .load(profilePictureResource)
                .placeholder(R.drawable.person_48px)
                .error(R.drawable.person_48px)
                .circleCrop()
                .into(profilePicture);

        // Set up edit profile button click listener
        editProfileButton.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.frameLayout, new AccountSettingsFragment())
                        .addToBackStack(null)
                        .commit();
            }
        });
    }

    private void setupTabLayout() {
        // Set up tab icons
        profileTabs.getTabAt(0).setIcon(R.drawable.activity_48px);
        profileTabs.getTabAt(1).setIcon(R.drawable.calendar_48px);
        profileTabs.getTabAt(2).setIcon(R.drawable.travel_48px);
        profileTabs.getTabAt(3).setIcon(R.drawable.ic_bookmark);

        // Set up tab selection listener
        profileTabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                String tabName = tab.getText().toString();
                switch (tabName) {
                    case "Activities":
                        // TODO: Load user's activities
                        Toast.makeText(getContext(), "Loading Activities", Toast.LENGTH_SHORT).show();
                        break;
                    case "Itinerary":
                        // TODO: Load user's itinerary
                        Toast.makeText(getContext(), "Loading Itinerary", Toast.LENGTH_SHORT).show();
                        break;
                    case "My Trips":
                        // TODO: Load user's trips
                        Toast.makeText(getContext(), "Loading My Trips", Toast.LENGTH_SHORT).show();
                        break;
                    case "Saved":
                        // TODO: Load saved items
                        Toast.makeText(getContext(), "Loading Saved Items", Toast.LENGTH_SHORT).show();
                        break;
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }
}