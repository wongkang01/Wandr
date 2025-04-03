package com.example.Wandr.Fragments;

import static android.content.Context.MODE_PRIVATE;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.Wandr.Activities.ActPageActivity;
import com.example.Wandr.Activities.LandingActivity;
import com.example.Wandr.R;
import com.example.Wandr.utils.SwipeGestureListener;
import com.google.firebase.auth.FirebaseAuth;

import com.example.Wandr.Activities.ItineraryPageActivity;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link HomePageFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class HomePageFragment extends Fragment implements SwipeGestureListener.SwipeCallback {

    private FirebaseAuth mAuth;
    private GestureDetector gestureDetector;

    public HomePageFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @return A new instance of fragment HomeFragment.
     */
    public static HomePageFragment newInstance() {
        return new HomePageFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mAuth = FirebaseAuth.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home_page, container, false);
        
        // Initialize gesture detector
        gestureDetector = new GestureDetector(requireContext(), new SwipeGestureListener(this));
        
        // Set up touch listener for the root layout
        View rootLayout = view.findViewById(R.id.rootLayout);
        rootLayout.setOnTouchListener((v, event) -> {
            boolean handled = gestureDetector.onTouchEvent(event);

            // Return true if the gesture was handled to prevent it from propagating to the activity
            if (handled) {
                return true;
            }

            if (event.getAction() == MotionEvent.ACTION_UP) {
                v.performClick();
            }
            return false; // Allow the event to propagate if not handled
        });
        
        TextView textView = view.findViewById(R.id.displayName);
        String mSharedPrefFile = "com.example.Wandr";
        SharedPreferences mSharedPref = getActivity().getSharedPreferences(mSharedPrefFile, MODE_PRIVATE);
        String email = mSharedPref.getString("email", "No User is Logged In");

        textView.setText(email);

        Button logoutButton = view.findViewById(R.id.logoutButton);

        logoutButton.setOnClickListener(view1 -> {
            mAuth.signOut();
            SharedPreferences.Editor editor = mSharedPref.edit();
            editor.clear();
            editor.apply();
            Intent i = new Intent(getActivity(), LandingActivity.class);
            startActivity(i);
            getActivity().finish();
            Log.d("HomePageFragment", "User has logged out");
        });

        return view;
    }
    
    @Override
    public void onSwipeLeft() {
        // Launch ActPageActivity when swiping left
        Intent intent = new Intent(getActivity(), ActPageActivity.class);
        intent.putExtra("activity_id", "activity_1"); // Add a default activity ID
        startActivity(intent);
        // Add animation for smooth transition
        if (getActivity() != null) {
            getActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        }
    }

    @Override
    public void onSwipeRight() {
        // Open ItineraryPageActivity with a default itinerary ID
        Intent intent = new Intent(getActivity(), ItineraryPageActivity.class);
        intent.putExtra("itinerary_id", "itinerary_123"); // Using a default ID from your sample
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        }
        return; // Add this to prevent the event from propagating further
    }
}