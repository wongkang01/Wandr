package com.example.Wandr.Fragments;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.UUID;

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
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class UploadActivityFragment extends Fragment {
    private FragmentUploadActivityPageBinding binding;

    private static final int MAX_MEDIA_COUNT = 10;
    private final List<Uri> selectedMedia = new ArrayList<>();
    private MediaPagerAdapter mediaPagerAdapter;
    private UploadContent uploadContent;

    private ActivityResultLauncher<Intent> mediaPickerLauncher;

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
                    handleMediaResult(result.getData());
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

        refreshMediaLibrary();

    }
    private void refreshMediaLibrary() {
        // Get directory to scan
        File picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
        Log.d("MediaScanner", "Scanning directory: " + picturesDir.getAbsolutePath());

        // List all files before scanning
        File[] files = picturesDir.listFiles();
        if (files != null) {
            Log.d("MediaScanner", "Found " + files.length + " files before scanning:");
            for (File file : files) {
                Log.d("MediaScanner", "- " + file.getName());
            }
        }

        // Scan the entire Pictures directory
        MediaScannerConnection.scanFile(requireContext(),
                new String[]{picturesDir.getAbsolutePath()},
                new String[]{"image/jpeg", "image/png", "image/jpg"},
                (path, uri) -> {
                    Log.d("MediaScanner", "Media scan completed for: " + path);
                    Log.d("MediaScanner", "-> uri=" + uri);
                    new Handler(Looper.getMainLooper()).post(() ->
                        Toast.makeText(getContext(), "Media library refreshed", Toast.LENGTH_SHORT).show());
                });
    }
    private void setupMediaPicker() {
        binding.btnAddMedia.setOnClickListener(v -> openMediaPicker());

        // Add a debug button to scan media library first
        binding.uploadButton.setOnLongClickListener(v -> {
            refreshMediaLibrary();
            Toast.makeText(getContext(), "Scanning media files...", Toast.LENGTH_SHORT).show();
            return true;
        });
    }
    private void openMediaPicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.setType("image/*,video/*");

        try {
            mediaPickerLauncher.launch(intent);
        } catch (Exception e) {
            Log.e("MediaPicker", "Error opening media picker", e);
            Toast.makeText(getContext(), "Error opening media picker: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();

            // Fallback to loading directly from Pictures folder if media picker fails
            loadFirstImageFromPictures();
        }
    }

    private void loadFirstImageFromPictures() {
        File picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
        File[] files = picturesDir.listFiles((dir, name) ->
                name.toLowerCase().endsWith(".jpg") ||
                name.toLowerCase().endsWith(".jpeg") ||
                name.toLowerCase().endsWith(".png"));

        if (files != null && files.length > 0) {
            Uri imageUri = Uri.fromFile(files[0]);
            selectedMedia.add(imageUri);

            // Fix: Don't call the non-existent setMediaUris method
            // Instead, just update the media adapter directly

            // Update UI
            binding.uploadPlaceholder.setVisibility(View.GONE);
            binding.mediaViewPager.setVisibility(View.VISIBLE);

            if (mediaPagerAdapter != null) {
                // Update adapter with new media
                mediaPagerAdapter.notifyDataSetChanged();
            }

            Toast.makeText(getContext(), "Loaded image: " + files[0].getName(),
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getContext(), "No images found in Pictures folder",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void updateMediaPreviewVisibility() {
        if (selectedMedia.isEmpty()) {
            binding.uploadPlaceholder.setVisibility(View.VISIBLE);
            binding.mediaViewPager.setVisibility(View.GONE);
        } else {
            binding.uploadPlaceholder.setVisibility(View.GONE);
            binding.mediaViewPager.setVisibility(View.VISIBLE);
        }
    }

    private void setupLocationInput() {
        // Just track text changes and update the model
        locationInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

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
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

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

//    private void setupMediaPicker() {
//        binding.btnAddMedia.setOnClickListener(v -> {
//            if (selectedMedia.size() >= MAX_MEDIA_COUNT) {
//                Toast.makeText(getContext(),
//                    "Maximum " + MAX_MEDIA_COUNT + " media items allowed",
//                    Toast.LENGTH_SHORT).show();
//                return;
//            }
//
//            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
//            intent.setType("image/* video/*");
//            mediaPickerLauncher.launch(intent);
//        });
//    }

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
        binding.tagInput.setOnEditorActionListener((v, actionId, event) -> {
            String tag = binding.tagInput.getText().toString().trim();
            if (!tag.isEmpty()) {
                addTag(tag);
                binding.tagInput.setText("");
                return true;
            }
            return false;
        });
    }

    private void setupUploadButton() {
        binding.uploadButton.setOnClickListener(v -> {
            if (validateInput()) {
                performUpload();
            }
        });
    }

    private void handleMediaResult(Intent data) {
        Uri selectedMediaUri = data.getData();
        if (selectedMediaUri != null) {
            selectedMedia.add(selectedMediaUri);
            uploadContent.addMediaUri(selectedMediaUri);
            mediaPagerAdapter.setMediaItems(selectedMedia);
            updateMediaPreviewVisibility();
        }
    }

    private void addTag(String tag) {
        Chip chip = new Chip(requireContext());
        chip.setText(tag);
        chip.setCloseIconVisible(true);
        chip.setOnCloseIconClickListener(v -> {
            binding.tagsChipGroup.removeView(chip);
            uploadContent.removeTag(tag);
        });
        binding.tagsChipGroup.addView(chip);
        uploadContent.addTag(tag);
    }

//    private void updateMediaPreviewVisibility() {
//        binding.uploadPlaceholder.setVisibility(selectedMedia.isEmpty() ? View.VISIBLE : View.GONE);
//        binding.mediaViewPager.setVisibility(selectedMedia.isEmpty() ? View.GONE : View.VISIBLE);
//    }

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

        if (uploadContent.getMediaUris().isEmpty()) {
            Toast.makeText(getContext(), "Please add at least one photo or video", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create JSON structure for the activity
        JSONObject activityJson = createActivityJson();

        // Save the JSON file
        saveJsonToFile(activityJson);

        Toast.makeText(getContext(), "Activity uploaded successfully", Toast.LENGTH_SHORT).show();
    }

    private JSONObject createActivityJson() {
        try {
            JSONObject activityJson = new JSONObject();

            // Generate a unique activity ID
            String activityId = "activity_" + System.currentTimeMillis();

            // User info - would be fetched from authentication in a real app
            JSONObject userObject = new JSONObject();
            userObject.put("username", "current_user"); // Replace with actual username
            userObject.put("uuid", UUID.randomUUID().toString());

            // Add user to the activity
            activityJson.put("user", userObject);
            activityJson.put("activity_id", activityId);

            // Basic info
            activityJson.put("title", uploadContent.getTitle());
            activityJson.put("description", uploadContent.getDescription());
            activityJson.put("location", uploadContent.getLocation());

            // Map location would be used in a real app
            activityJson.put("location_link", "https://goo.gl/maps/placeholder");

            // Default values
            activityJson.put("rating", 0.0); // New activities start with no rating
            activityJson.put("price", uploadContent.getPrice());

            // First media item becomes the thumbnail
            if (!uploadContent.getMediaUris().isEmpty()) {
                activityJson.put("thumbnail", uploadContent.getMediaUris().get(0).toString());
            }

            // Media array
            JSONArray mediaArray = new JSONArray();
            for (Uri mediaUri : uploadContent.getMediaUris()) {
                JSONObject mediaObject = new JSONObject();
                // Determine if it's an image or video (simplified)
                String mimeType = getContext().getContentResolver().getType(mediaUri);
                String type = mimeType != null && mimeType.startsWith("video") ? "video" : "image";

                mediaObject.put("type", type);
                mediaObject.put("url", mediaUri.toString());
                mediaArray.put(mediaObject);
            }
            activityJson.put("media", mediaArray);

            // Tags array
            JSONArray tagsArray = new JSONArray();
            for (String tag : uploadContent.getTags()) {
                tagsArray.put(tag);
            }
            activityJson.put("tags", tagsArray);

            // Empty initial likes/comments
            activityJson.put("likes", 0);
            activityJson.put("comments", new JSONArray());

            return activityJson;
        } catch (JSONException e) {
            Log.e("UploadActivity", "Error creating JSON: " + e.getMessage());
            return new JSONObject();
        }
    }

    private void saveJsonToFile(JSONObject jsonObject) {
        try {
            // Create filename with timestamp to ensure uniqueness
            String filename = "activity_" + System.currentTimeMillis() + ".json";

            // Get app's private files directory
            File dir = new File(requireContext().getFilesDir(), "activities");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File file = new File(dir, filename);
            FileWriter writer = new FileWriter(file);
            writer.write(jsonObject.toString(2)); // Pretty print with indentation
            writer.close();

            Log.d("UploadActivity", "Saved activity to: " + file.getAbsolutePath());
        } catch (IOException | JSONException e) {
            Log.e("UploadActivity", "Error saving JSON file: " + e.getMessage());
            Toast.makeText(getContext(), "Error saving activity", Toast.LENGTH_SHORT).show();
        }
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

    private static class SimpleTextWatcher implements android.text.TextWatcher {
        private final TextChangeListener listener;

        SimpleTextWatcher(TextChangeListener listener) {
            this.listener = listener;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void afterTextChanged(android.text.Editable s) {
            listener.onTextChanged(s);
        }
    }

    private interface TextChangeListener {
        void onTextChanged(android.text.Editable text);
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
