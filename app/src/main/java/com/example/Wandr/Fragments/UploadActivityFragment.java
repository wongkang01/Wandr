package com.example.Wandr.Fragments;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.nfc.Tag;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Type;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.Wandr.API.API;
import com.example.Wandr.Activities.MainActivity;
import com.google.android.gms.common.api.ApiException;
import com.google.android.libraries.places.api.model.AutocompletePrediction;
import com.google.android.libraries.places.api.model.AutocompleteSessionToken;
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest;
import com.google.android.libraries.places.api.net.FetchPlaceRequest;
import com.google.android.libraries.places.api.net.PlacesClient;

import com.example.Wandr.Adapters.MediaPagerAdapter;
import com.example.Wandr.Models.UploadContent;
import com.example.Wandr.R;
import com.example.Wandr.databinding.FragmentUploadActivityPageBinding;
import com.example.Wandr.databinding.FragmentUploadActivityPageBinding;
import com.google.android.gms.common.api.Status;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UploadActivityFragment extends Fragment {
    private static final String TAG = "UploadActivityFragment";
    private FragmentUploadActivityPageBinding binding;

    private static final int MAX_MEDIA_COUNT = 10;
    private final List<Uri> selectedMedia = new ArrayList<>();
    private MediaPagerAdapter mediaPagerAdapter;
    private UploadContent uploadContent;

    private ActivityResultLauncher<Intent> mediaPickerLauncher, cameraLauncher;

    private Uri capturedMediaUri;

    private static final int AUTOCOMPLETE_REQUEST_CODE = 1001;
    private Place selectedPlace;

    // Add these as class member variables
    private PlacesClient placesClient;
    private ArrayAdapter<PlaceAutocomplete> placesAdapter;
    private List<PlaceAutocomplete> placeAutocompleteList = new ArrayList<>();
    private TextView selectedLocationText;
    private EditText locationInput;
    private TextInputEditText priceInput;
    private AutoCompleteTextView currencyDropdown;
    private String selectedCurrency = "USD";


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        uploadContent = new UploadContent();

        mediaPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Log.d(TAG, "Media selected: " + result.getData().getData());
                        handleMediaResult(result.getData());
                    }
                }
        );

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        if (capturedMediaUri != null) {
                            Log.d(TAG, "Media captured: " + capturedMediaUri);
                            selectedMedia.add(capturedMediaUri);
                            uploadMedia(uploadContent, capturedMediaUri);
                            mediaPagerAdapter.setMediaItems(selectedMedia);
                            updateMediaPreviewVisibility();
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentUploadActivityPageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        locationInput = binding.locationInput;
        selectedLocationText = binding.selectedLocationText;
        priceInput = binding.priceInput;
        currencyDropdown = binding.currencyDropdown;

        binding.btnChangeMedia.setOnClickListener(v -> {
            showMediaSelectionDialog();
        });
//        // Initialize Places
//        if (!Places.isInitialized() && getContext() != null) {
//            Places.initialize(getContext(), getString(R.string.google_maps_key));
//        }
//        placesClient = Places.createClient(requireContext());


        setupMediaPicker();
        setupViewPager();
        setupTagInput();
        setupUploadButton();
        setupLocationInput();
        setupPriceInput();
        setupListeners();
        setupCurrencyDropdown();

    }

    private void updateMediaPreviewVisibility() {
        binding.uploadPlaceholder.setVisibility(selectedMedia.isEmpty() ? View.VISIBLE : View.GONE);
        binding.mediaViewPager.setVisibility(selectedMedia.isEmpty() ? View.GONE : View.VISIBLE);
        binding.btnChangeMedia.setVisibility(selectedMedia.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void showMediaSelectionDialog() {
        int currentPosition = binding.mediaViewPager.getCurrentItem();

        String[] options = {"Replace with new media", "Remove this media", "Cancel"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Media Options")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // Replace with new media
                        String[] mediaOptions = {"Pick from Gallery", "Capture with Camera"};
                        new AlertDialog.Builder(requireContext())
                                .setTitle("Select Media")
                                .setItems(mediaOptions, (mediaDialog, mediaOption) -> {
                                    if (mediaOption == 0) {
                                        // Pick from gallery
                                        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                                        intent.setType("image/* video/*");
                                        mediaPickerLauncher.launch(intent);
                                        // Add a flag to indicate we're replacing content
                                        uploadContent.setCurrentMediaPosition(currentPosition);
                                    } else if (mediaOption == 1) {
                                        // Capture with camera
                                        uploadContent.setCurrentMediaPosition(currentPosition);
                                        openCamera();
                                    }
                                })
                                .show();
                    } else if (which == 1) {
                        // Remove this media
                        if (selectedMedia.size() > 0 && currentPosition < selectedMedia.size()) {
                            selectedMedia.remove(currentPosition);
                            mediaPagerAdapter.setMediaItems(selectedMedia);

                            if (selectedMedia.isEmpty()) {
                                updateMediaPreviewVisibility();
                            }
                        }
                    }
                })
                .show();
    }



    private void setupLocationInput() {
        // Just track text changes and update the model
        locationInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String location = s.toString().trim();
                uploadContent.setLocation(location);
            }
        });
    }


//    private void setupLocationInput() {
//        // Create adapter with empty list (will be updated as user types)
//        placesAdapter = new ArrayAdapter<>(
//                requireContext(),
//                android.R.layout.simple_dropdown_item_1line,
//                placeAutocompleteList
//        );
//
//        locationInput.setAdapter(placesAdapter);
//        locationInput.setThreshold(2); // Show suggestions after 3 characters
//
//        // Force display dropdown when clicking on input
//        locationInput.setOnClickListener(v -> {
//            if (locationInput.getText().length() >= 3 && !placeAutocompleteList.isEmpty()) {
//                locationInput.showDropDown();
//            }
//        });
//
//        // Make sure dropdown appears above keyboard
//        locationInput.setDropDownHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
//        // Ensure dropdown is displayed when typing
//        locationInput.setOnFocusChangeListener((v, hasFocus) -> {
//            if (hasFocus && locationInput.getText().length() >= 3) {
//                locationInput.showDropDown();
//            }
//        });
//        // Add text change listener for location input
//        locationInput.addTextChangedListener(new TextWatcher() {
//            private final Handler handler = new Handler(Looper.getMainLooper());
//            private Runnable runnable;
//
//            @Override
//            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
//
//            @Override
//            public void onTextChanged(CharSequence s, int start, int before, int count) {
//                handler.removeCallbacks(runnable);
//            }
//
//            @Override
//            public void afterTextChanged(Editable s) {
//                String query = s.toString();
//                selectedLocationText.setVisibility(View.GONE);
//                selectedPlace = null;
//
//                if (query.length() >= 3) {
//                    // Delay network call to avoid too many requests while typing
//                    runnable = () -> fetchPlacePredictions(query);
//                    handler.postDelayed(runnable, 300);
//                } else {
//                    placeAutocompleteList.clear();
//                    placesAdapter.notifyDataSetChanged();
//                }
//            }
//        });
//
//        // Handle item selection
//        locationInput.setOnItemClickListener((parent, view, position, id) -> {
//            PlaceAutocomplete placeAutocomplete = placesAdapter.getItem(position);
//            if (placeAutocomplete != null) {
//                locationInput.setText(placeAutocomplete.getPrimaryText());
//                fetchPlaceDetails(placeAutocomplete.getPlaceId());
//            }
//        });
//    }

    //    private void fetchPlacePredictions(String query) {
//        Log.d("Places", "Fetching predictions for: " + query);
//
//        // Create a session token to group related requests
//        AutocompleteSessionToken token = AutocompleteSessionToken.newInstance();
//
//        FindAutocompletePredictionsRequest request = FindAutocompletePredictionsRequest.builder()
//                .setQuery(query)
//                .setSessionToken(token)
//                .build();
//
//        placesClient.findAutocompletePredictions(request)
//                .addOnSuccessListener(response -> {
//                    Log.d("Places", "SUCCESS - Got " + response.getAutocompletePredictions().size() + " predictions");
//
//                    placeAutocompleteList.clear();
//                    for (AutocompletePrediction prediction : response.getAutocompletePredictions()) {
//                        Log.d("Places", "Prediction: " + prediction.getPrimaryText(null));
//                        placeAutocompleteList.add(new PlaceAutocomplete(
//                                prediction.getPlaceId(),
//                                prediction.getPrimaryText(null).toString(),
//                                prediction.getSecondaryText(null).toString()
//                        ));
//                    }
//
//                    placesAdapter.notifyDataSetChanged();
//
//                    // Force dropdown to show
//                    if (locationInput.hasFocus() && !placeAutocompleteList.isEmpty()) {
//                        locationInput.showDropDown();
//                    }
//                })
//                .addOnFailureListener(exception -> {
//                    if (exception instanceof ApiException) {
//                        ApiException apiException = (ApiException) exception;
//                        Log.e("Places", "ERROR - API exception: " + apiException.getStatusCode() +
//                               " - " + apiException.getMessage());
//                    } else {
//                        Log.e("Places", "ERROR - Unknown exception: " + exception.getMessage());
//                        exception.printStackTrace();
//                    }
//                });
//    }
//
//    private void fetchPlaceDetails(String placeId) {
//        // Specify the fields to return
//        List<Place.Field> placeFields = Arrays.asList(
//                Place.Field.ID,
//                Place.Field.NAME,
//                Place.Field.ADDRESS,
//                Place.Field.LAT_LNG
//        );
//
//        // Construct a request object, passing the place ID and fields array
//        FetchPlaceRequest request = FetchPlaceRequest.builder(placeId, placeFields).build();
//
//        // Add a listener to handle the response
//        placesClient.fetchPlace(request)
//                .addOnSuccessListener(response -> {
//                    Place place = response.getPlace();
//                    selectedPlace = place;
//                    selectedLocationText.setText(place.getAddress());
//                    selectedLocationText.setVisibility(View.VISIBLE);
//                    uploadContent.setLocation(place.getName());
//                    uploadContent.setLatLng(place.getLatLng());
//                })
//                .addOnFailureListener(exception -> {
//                    if (exception instanceof ApiException) {
//                        ApiException apiException = (ApiException) exception;
//                        Log.e("Places", "Place not found: " + apiException.getStatusCode());
//                        Toast.makeText(getContext(), "Error fetching place details", Toast.LENGTH_SHORT).show();
//                    }
//                });
//    }
    private void setupPriceInput() {
        priceInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String priceText = s.toString().trim();
                if (!priceText.isEmpty()) {
                    try {
                        double price = Double.parseDouble(priceText);
                        uploadContent.setPrice(price);
                        binding.priceInputLayout.setError(null);
                    } catch (NumberFormatException e) {
                        binding.priceInputLayout.setError("Invalid price");
                    }
                }
            }
        });
    }

    private void setupCurrencyDropdown() {
        // Define currency options
        String[] currencies = {"USD", "EUR", "GBP", "JPY", "AUD", "CAD", "CNY", "INR"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                currencies
        );

        currencyDropdown.setAdapter(adapter);
        currencyDropdown.setText(selectedCurrency, false);

        currencyDropdown.setOnItemClickListener((parent, view, position, id) -> {
            selectedCurrency = (String) parent.getItemAtPosition(position);
            uploadContent.setCurrency(selectedCurrency);
        });
    }

    private void setupListeners() {
        binding.titleInput.addTextChangedListener(new SimpleTextWatcher(text ->
                uploadContent.setTitle(text.toString())));

        binding.descriptionInput.addTextChangedListener(new SimpleTextWatcher(text ->
                uploadContent.setDescription(text.toString())));

//        binding.musicInput.addTextChangedListener(new SimpleTextWatcher(text ->
//            uploadContent.setMusic(text.toString())));
    }

    private void setupMediaPicker() {
        binding.btnAddMedia.setOnClickListener(v -> {
            if (selectedMedia.size() >= MAX_MEDIA_COUNT) {
                Toast.makeText(getContext(),
                        "Maximum " + MAX_MEDIA_COUNT + " media items allowed",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String[] options = {"Pick from Gallery", "Capture with Camera"};
            new AlertDialog.Builder(requireContext())
                    .setTitle("Select Media")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            // Pick from gallery
                            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                            intent.setType("image/* video/*");
                            mediaPickerLauncher.launch(intent);
                        } else if (which == 1) {
                            // Capture with camera
                            openCamera();
                        }
                    })
                    .show();
        });
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);

        // Create a file to save the captured image

        File mediaFile = new File(getContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                "captured_image_" + System.currentTimeMillis() + ".jpg");
        capturedMediaUri = FileProvider.getUriForFile(requireContext(),
                requireContext().getPackageName() + ".provider",
                mediaFile);
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, capturedMediaUri);

        if (cameraIntent.resolveActivity(requireContext().getPackageManager()) != null) {
            cameraLauncher.launch(cameraIntent);
        }
    }

    private void setupViewPager() {
        mediaPagerAdapter = new MediaPagerAdapter(requireActivity());
        binding.mediaViewPager.setAdapter(mediaPagerAdapter);
        binding.mediaViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                uploadContent.setCurrentMediaPosition(position);
            }
        });
    }

    private void setupTagInput() {
        API api = new API();
        SharedPreferences prefs = getContext().getSharedPreferences("WandrPrefs", Activity.MODE_PRIVATE);
        ArrayList<String> predefinedTags = api.getTags(prefs);

        LinearLayout tagsContainer = binding.tagsLinearLayout;

        for (String tag : predefinedTags) {
            // Inflate the custom layout
            View buttonView = getLayoutInflater().inflate(R.layout.item_tag_button, tagsContainer, false);
            MaterialButton button = buttonView.findViewById(R.id.tagButton);

            // Set the text
            button.setText(tag);

            // Set the click listener
            button.setOnClickListener(v -> {
                if (button.isSelected()) {
                    // Deselect the button
                    button.setSelected(false);
                    button.setBackgroundColor(getResources().getColor(R.color.White));
                    button.setStrokeColor(ColorStateList.valueOf(getResources().getColor(R.color.textbox_color)));
                    button.setTextColor(getResources().getColor(R.color.SecondaryText));
                    uploadContent.removeTag(tag);
                } else {
                    // Select the button
                    button.setSelected(true);
                    button.setBackgroundColor(getResources().getColor(R.color.SecondaryBlue));
                    button.setStrokeColor(ColorStateList.valueOf(getResources().getColor(R.color.PrimaryBlue)));
                    button.setTextColor(getResources().getColor(R.color.PrimaryBlue));
                    uploadContent.addTag(tag);
                }
            });

            // Add the button to the layout
            tagsContainer.addView(buttonView);
        }
    }

    private void setupUploadButton() {
        binding.uploadButton.setOnClickListener(v -> {
            if (validateInput()) {
                performUpload();
            }
        });
    }

    private void uploadMedia(UploadContent uploadContent, Uri mediaUri) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        FirebaseApp app = FirebaseApp.initializeApp(getActivity());
        String fileName = System.currentTimeMillis() + "_" + mediaUri.getLastPathSegment();
        StorageReference file = FirebaseStorage.getInstance(app).getReference().child(fileName);
        String uid = FirebaseAuth.getInstance(app).getCurrentUser().getUid();
        uploadContent.setUid(uid);
        executor.execute(new Runnable() {
            @Override
            public void run() {
                String type = getContext().getContentResolver().getType(mediaUri);
                UploadTask uploadTask = file.putFile(mediaUri);
                uploadTask.addOnSuccessListener(taskSnapshot -> {
                    // Get the download URL
                    file.getDownloadUrl().addOnSuccessListener(uri -> {
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                uploadContent.addMediaUrl(type, uri.toString());
//                                Toast.makeText(getContext(), "Upload successful", Toast.LENGTH_LONG).show();
                                Log.d("Firebase", "File uploaded successfully: " + uri.toString());
                            }
                        });
                    });
                }).addOnFailureListener(e -> {
                    Log.e("Firebase", "Upload failed", e);
                    Toast.makeText(getContext(), "Upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void handleMediaResult(Intent data) {
        Uri selectedMediaUri = data.getData();
        if (selectedMediaUri != null) {
            selectedMedia.add(selectedMediaUri);
            uploadMedia(uploadContent, selectedMediaUri);
            mediaPagerAdapter.setMediaItems(selectedMedia);
            updateMediaPreviewVisibility();
        }
    }
    private boolean validateInput() {
        boolean isValid = true;

        if (selectedMedia.isEmpty()) {
            Toast.makeText(getContext(), "Please select at least one media item", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (binding.titleInput.getText().toString().trim().isEmpty()) {
            binding.titleInputLayout.setError("Title is required");
            isValid = false;
        } else {
            binding.titleInputLayout.setError(null);
        }

        if (binding.descriptionInput.getText().toString().trim().isEmpty()) {
            binding.descriptionInputLayout.setError("Description is required");
            isValid = false;
        } else {
            binding.descriptionInputLayout.setError(null);
        }

        String priceText = binding.priceInput.getText().toString().trim();
        if (priceText.isEmpty()) {
            binding.priceInputLayout.setError("Price is required");
            isValid = false;
        } else {
            try {
                double price = Double.parseDouble(priceText);
                if (price < 0) {
                    binding.priceInputLayout.setError("Price cannot be negative");
                    isValid = false;
                } else {
                    binding.priceInputLayout.setError(null);
                }
            } catch (NumberFormatException e) {
                binding.priceInputLayout.setError("Invalid price format");
                isValid = false;
            }
        }

        return isValid;
    }

    private void performUpload() {
        prepareUploadContent();
        JSONObject uploadJSON = uploadContent.convertToJSON();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        Toast.makeText(getContext(), "Upload started for real...", Toast.LENGTH_SHORT).show();

        executor.execute(() -> {
            try {
                API api = new API();
                boolean isUploaded = api.uploadActivity(uploadJSON);

                if (isUploaded) {
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(getContext(), "Uploaded", Toast.LENGTH_SHORT).show();
                            Intent i = new Intent(getActivity(), MainActivity.class);
                            getActivity().finish();
                        }
                    });
                }


            } catch (Exception e) {
                Log.e(TAG, "Error uploading content", e);
            }
        });

        // TODO: Implement actual upload logic

    }

    private void prepareUploadContent() {
        // gmaps api implementation
//        if (selectedPlace != null) {
//            uploadContent.setLocation(selectedPlace.getName());
//            uploadContent.setLatLng(selectedPlace.getLatLng());
//        }

        // normal location implementation
        String location = locationInput.getText().toString().trim();
        uploadContent.setLocation(location);

        // Get price as a single value
        String priceText = binding.priceInput.getText().toString();
        if (!priceText.isEmpty()) {
            try {
                double price = Double.parseDouble(priceText);
                uploadContent.setPrice(price);
                uploadContent.setCurrency(selectedCurrency); // Add this method to your UploadContent class
            } catch (NumberFormatException e) {
                // Handle invalid input
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private static class SimpleTextWatcher implements TextWatcher {
        private final TextChangeListener listener;

        SimpleTextWatcher(TextChangeListener listener) {
            this.listener = listener;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            listener.onTextChanged(s);
        }
    }

    private interface TextChangeListener {
        void onTextChanged(Editable text);
    }

    private static class PlaceAutocomplete {
        private final String placeId;
        private final String primaryText;
        private final String secondaryText;

        PlaceAutocomplete(String placeId, String primaryText, String secondaryText) {
            this.placeId = placeId;
            this.primaryText = primaryText;
            this.secondaryText = secondaryText;
        }

        String getPlaceId() {
            return placeId;
        }

        String getPrimaryText() {
            return primaryText;
        }

        @Override
        public String toString() {
            return primaryText + ", " + secondaryText;
        }
    }
}
