package com.example.Wandr.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.Wandr.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;

public class AccountSettingsFragment extends Fragment {

    private View view;
    private ShapeableImageView settingsProfilePicture;
    private TextInputEditText usernameInput;
    private TextInputEditText bioInput;
    private TextInputEditText emailInput;
    private MaterialButton changeProfilePictureButton;
    private MaterialButton saveButton;
    private MaterialButton changePasswordButton;
    private MaterialButton deleteAccountButton;
    private MaterialButton backButton;
    private MaterialButton notificationSettingsButton;
    private MaterialButton privacySettingsButton;
    private MaterialButton helpSupportButton;
    private MaterialButton aboutButton;
    private MaterialButton logoutButton;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                           Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_account_settings, container, false);
        initializeViews(view);
        setupListeners();
        loadUserData();
        return view;
    }

    private void initializeViews(View view) {
        settingsProfilePicture = view.findViewById(R.id.settingsProfilePicture);
        usernameInput = view.findViewById(R.id.usernameInput);
        bioInput = view.findViewById(R.id.bioInput);
        emailInput = view.findViewById(R.id.emailInput);
        changeProfilePictureButton = view.findViewById(R.id.changeProfilePictureButton);
        saveButton = view.findViewById(R.id.saveButton);
        changePasswordButton = view.findViewById(R.id.changePasswordButton);
        deleteAccountButton = view.findViewById(R.id.deleteAccountButton);
        backButton = view.findViewById(R.id.backButton);
        notificationSettingsButton = view.findViewById(R.id.notificationSettingsButton);
        privacySettingsButton = view.findViewById(R.id.privacySettingsButton);
        helpSupportButton = view.findViewById(R.id.helpSupportButton);
        aboutButton = view.findViewById(R.id.aboutButton);
        logoutButton = view.findViewById(R.id.logoutButton);
        
        // Set up back button click listener
        backButton.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });
    }

    private void setupListeners() {
        changeProfilePictureButton.setOnClickListener(v -> {
            // TODO: Implement profile picture change functionality
            Toast.makeText(getContext(), "Change profile picture clicked", Toast.LENGTH_SHORT).show();
        });

        saveButton.setOnClickListener(v -> {
            // TODO: Implement save changes functionality
            String newUsername = usernameInput.getText().toString();
            String newBio = bioInput.getText().toString();
            String newEmail = emailInput.getText().toString();
            
            // Here you would typically update the user's data in your backend
            Toast.makeText(getContext(), "Changes saved", Toast.LENGTH_SHORT).show();
            
            // Navigate back to profile page
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });

        changePasswordButton.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .add(R.id.frameLayout, new ChangePasswordFragment())
                        .addToBackStack("change_password")
                        .commit();
            }
        });

        notificationSettingsButton.setOnClickListener(v -> {
            // TODO: Implement notification settings functionality
            Toast.makeText(getContext(), "Notification settings clicked", Toast.LENGTH_SHORT).show();
        });

        privacySettingsButton.setOnClickListener(v -> {
            // TODO: Implement privacy settings functionality
            Toast.makeText(getContext(), "Privacy settings clicked", Toast.LENGTH_SHORT).show();
        });

        helpSupportButton.setOnClickListener(v -> {
            // TODO: Implement help and support functionality
            Toast.makeText(getContext(), "Help & Support clicked", Toast.LENGTH_SHORT).show();
        });

        aboutButton.setOnClickListener(v -> {
            // TODO: Implement about functionality
            Toast.makeText(getContext(), "About clicked", Toast.LENGTH_SHORT).show();
        });

        logoutButton.setOnClickListener(v -> {
            // TODO: Implement logout functionality
            // This should:
            // 1. Clear user session data
            // 2. Navigate to login screen
            Toast.makeText(getContext(), "Logout clicked", Toast.LENGTH_SHORT).show();
        });

        deleteAccountButton.setOnClickListener(v -> {
            // TODO: Implement account deletion functionality
            // This should:
            // 1. Show confirmation dialog
            // 2. Delete user data
            // 3. Navigate to login screen
            Toast.makeText(getContext(), "Delete account clicked", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadUserData() {
        // TODO: Load actual user data from your backend
        // For now, we'll use sample data
        usernameInput.setText("@kantosaurus");
        bioInput.setText("Travel enthusiast | Photography lover | Adventure seeker");
        emailInput.setText("kantosaurus@example.com");

        // Load profile picture
        Glide.with(this)
                .load(R.drawable.user_profile_photo)
                .placeholder(R.drawable.person_48px)
                .error(R.drawable.person_48px)
                .circleCrop()
                .into(settingsProfilePicture);
    }
} 