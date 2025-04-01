package com.example.Wandr.Fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.Wandr.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.concurrent.Executor;

public class ChangePasswordFragment extends Fragment {
    private TextInputLayout currentPasswordLayout;
    private TextInputLayout newPasswordLayout;
    private TextInputLayout confirmPasswordLayout;
    private MaterialButton changePasswordButton;
    private MaterialButton biometricButton;
    private FirebaseAuth mAuth;
    private MaterialToolbar toolbar;
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mAuth = FirebaseAuth.getInstance();
        setupBiometricPrompt();
    }

    private void setupBiometricPrompt() {
        Executor executor = ContextCompat.getMainExecutor(requireContext());
        biometricPrompt = new BiometricPrompt(this, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        // After successful biometric authentication, proceed with password change
                        String newPassword = newPasswordLayout.getEditText().getText().toString().trim();
                        String confirmPassword = confirmPasswordLayout.getEditText().getText().toString().trim();
                        
                        if (validateNewPassword(newPassword, confirmPassword)) {
                            updatePassword(newPassword);
                        }
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        Toast.makeText(getContext(), "Authentication error: " + errString, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        super.onAuthenticationFailed();
                        Toast.makeText(getContext(), "Authentication failed", Toast.LENGTH_SHORT).show();
                    }
                });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Confirm Password Change")
                .setSubtitle("Use biometric to confirm your password change")
                .setNegativeButtonText("Cancel")
                .build();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_change_password, container, false);
        
        // Initialize views
        toolbar = view.findViewById(R.id.toolbar);
        currentPasswordLayout = view.findViewById(R.id.currentPasswordLayout);
        newPasswordLayout = view.findViewById(R.id.newPasswordLayout);
        confirmPasswordLayout = view.findViewById(R.id.confirmPasswordLayout);
        changePasswordButton = view.findViewById(R.id.changePasswordButton);
        biometricButton = view.findViewById(R.id.biometricButton);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Set up toolbar
        if (getActivity() != null) {
            AppCompatActivity activity = (AppCompatActivity) getActivity();
            activity.setSupportActionBar(toolbar);
            activity.getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            activity.getSupportActionBar().setDisplayShowHomeEnabled(true);
            activity.getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_back);
        }

        // Set up click listeners and validation
        setupToolbar();
        setupPasswordValidation();
        setupChangePasswordButton();
        setupBiometricButton();
    }

    private void setupToolbar() {
        toolbar.setNavigationOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });
    }

    private void setupPasswordValidation() {
        // Add text change listeners for real-time validation
        newPasswordLayout.getEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String newPassword = s.toString();
                if (newPassword.length() < 6) {
                    newPasswordLayout.setError("Password must be at least 6 characters");
                } else {
                    newPasswordLayout.setError(null);
                }
                validatePasswords();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        confirmPasswordLayout.getEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validatePasswords();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void validatePasswords() {
        String newPassword = newPasswordLayout.getEditText().getText().toString();
        String confirmPassword = confirmPasswordLayout.getEditText().getText().toString();
        
        if (!newPassword.equals(confirmPassword)) {
            confirmPasswordLayout.setError("Passwords do not match");
        } else {
            confirmPasswordLayout.setError(null);
        }
    }

    private void setupChangePasswordButton() {
        changePasswordButton.setOnClickListener(v -> {
            String currentPassword = currentPasswordLayout.getEditText().getText().toString().trim();
            String newPassword = newPasswordLayout.getEditText().getText().toString().trim();
            String confirmPassword = confirmPasswordLayout.getEditText().getText().toString().trim();

            // Validate inputs
            if (currentPassword.isEmpty()) {
                currentPasswordLayout.setError("Current password is required");
                return;
            }
            if (newPassword.isEmpty()) {
                newPasswordLayout.setError("New password is required");
                return;
            }
            if (newPassword.length() < 6) {
                newPasswordLayout.setError("Password must be at least 6 characters");
                return;
            }
            if (!newPassword.equals(confirmPassword)) {
                confirmPasswordLayout.setError("Passwords do not match");
                return;
            }

            // Clear any previous errors
            currentPasswordLayout.setError(null);
            newPasswordLayout.setError(null);
            confirmPasswordLayout.setError(null);

            // Disable button while processing
            changePasswordButton.setEnabled(false);
            changePasswordButton.setText("Updating...");

            FirebaseUser user = mAuth.getCurrentUser();
            if (user != null) {
                // First reauthenticate the user
                mAuth.signInWithEmailAndPassword(user.getEmail(), currentPassword)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                // Update password
                                user.updatePassword(newPassword)
                                        .addOnCompleteListener(updateTask -> {
                                            if (updateTask.isSuccessful()) {
                                                Toast.makeText(getContext(), "Password updated successfully", Toast.LENGTH_SHORT).show();
                                                if (getActivity() != null) {
                                                    getActivity().getSupportFragmentManager().popBackStack();
                                                }
                                            } else {
                                                Toast.makeText(getContext(), "Failed to update password", Toast.LENGTH_SHORT).show();
                                            }
                                            // Re-enable button
                                            changePasswordButton.setEnabled(true);
                                            changePasswordButton.setText("Change Password");
                                        });
                            } else {
                                currentPasswordLayout.setError("Current password is incorrect");
                                // Re-enable button
                                changePasswordButton.setEnabled(true);
                                changePasswordButton.setText("Change Password");
                            }
                        });
            } else {
                Toast.makeText(getContext(), "User not found", Toast.LENGTH_SHORT).show();
                // Re-enable button
                changePasswordButton.setEnabled(true);
                changePasswordButton.setText("Change Password");
            }
        });
    }

    private void setupBiometricButton() {
        biometricButton.setOnClickListener(v -> {
            String newPassword = newPasswordLayout.getEditText().getText().toString().trim();
            String confirmPassword = confirmPasswordLayout.getEditText().getText().toString().trim();
            
            if (validateNewPassword(newPassword, confirmPassword)) {
                biometricPrompt.authenticate(promptInfo);
            }
        });
    }

    private boolean validateNewPassword(String newPassword, String confirmPassword) {
        if (newPassword.isEmpty()) {
            newPasswordLayout.setError("New password is required");
            return false;
        }
        if (newPassword.length() < 6) {
            newPasswordLayout.setError("Password must be at least 6 characters");
            return false;
        }
        if (!newPassword.equals(confirmPassword)) {
            confirmPasswordLayout.setError("Passwords do not match");
            return false;
        }

        // Clear any previous errors
        newPasswordLayout.setError(null);
        confirmPasswordLayout.setError(null);
        return true;
    }

    private void updatePassword(String newPassword) {
        // Disable button while processing
        changePasswordButton.setEnabled(false);
        biometricButton.setEnabled(false);
        changePasswordButton.setText("Updating...");

        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            user.updatePassword(newPassword)
                    .addOnCompleteListener(updateTask -> {
                        if (updateTask.isSuccessful()) {
                            Toast.makeText(getContext(), "Password updated successfully", Toast.LENGTH_SHORT).show();
                            if (getActivity() != null) {
                                getActivity().getSupportFragmentManager().popBackStack();
                            }
                        } else {
                            Toast.makeText(getContext(), "Failed to update password", Toast.LENGTH_SHORT).show();
                        }
                        // Re-enable buttons
                        changePasswordButton.setEnabled(true);
                        biometricButton.setEnabled(true);
                        changePasswordButton.setText("Change Password");
                    });
        } else {
            Toast.makeText(getContext(), "User not found", Toast.LENGTH_SHORT).show();
            // Re-enable buttons
            changePasswordButton.setEnabled(true);
            biometricButton.setEnabled(true);
            changePasswordButton.setText("Change Password");
        }
    }
} 