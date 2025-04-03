package com.example.Wandr.Fragments;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewpager2.widget.ViewPager2;

import com.example.Wandr.Adapters.MediaPagerAdapter;
import com.example.Wandr.Models.UploadContent;
import com.example.Wandr.R;
import com.example.Wandr.core.BaseFragment;
import com.example.Wandr.databinding.FragmentUploadPageBinding;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.slider.RangeSlider;
import com.google.android.material.textview.MaterialTextView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;


public class UploadPageFragment extends BaseFragment<FragmentUploadPageBinding> {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private static final int MAX_MEDIA_COUNT = 10;
    private final List<Uri> selectedMedia = new ArrayList<>();
    private MediaPagerAdapter mediaPagerAdapter;
    private UploadContent uploadContent;
    
    private final ActivityResultLauncher<Intent> mediaPickerLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                handleMediaResult(result.getData());
            }
        }
    );

    private static final int AUTOCOMPLETE_REQUEST_CODE = 1001;
    private Place selectedPlace;
    private RangeSlider priceRangeSlider;
    private TextView priceRangeText;
    private TextView selectedLocationText;

    public UploadPageFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment UploadFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static UploadPageFragment newInstance(String param1, String param2) {
        UploadPageFragment fragment = new UploadPageFragment();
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
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentUploadPageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        uploadContent = new UploadContent();
        setupMediaPicker();
        setupViewPager();
        setupTagInput();
        setupUploadButton();
        
        // Initialize Places
        if (!Places.isInitialized()) {
            Places.initialize(requireContext(), getString(R.string.google_maps_key));
        }

        // Setup location input
        TextInputEditText locationInput = binding.locationInput;
        selectedLocationText = binding.selectedLocationText;
        
        locationInput.setOnClickListener(v -> {
            // Initialize the Places SDK
            List<Place.Field> fields = Arrays.asList(Place.Field.ID, Place.Field.NAME, 
                Place.Field.LAT_LNG, Place.Field.ADDRESS);
            
            // Start the autocomplete intent
            Intent intent = new Autocomplete.IntentBuilder(
                AutocompleteActivityMode.OVERLAY, fields)
                .build(requireContext());
            
            startActivityForResult(intent, AUTOCOMPLETE_REQUEST_CODE);
        });

        // Setup price range
        priceRangeSlider = binding.priceRangeSlider;
        priceRangeText = binding.priceRangeText;
        
        priceRangeSlider.addOnChangeListener((slider, value, fromUser) -> {
            List<Float> values = slider.getValues();
            updatePriceRangeText(values.get(0), values.get(1));
        });
        
        // Initialize price range text
        List<Float> initialValues = priceRangeSlider.getValues();
        updatePriceRangeText(initialValues.get(0), initialValues.get(1));
    }

    @Override
    protected FragmentUploadPageBinding getViewBinding(LayoutInflater inflater, ViewGroup container) {
        return FragmentUploadPageBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initializeViews() {
        // Empty as we're handling initialization in onViewCreated
    }

    @Override
    protected void setupListeners() {
        binding.titleInput.addTextChangedListener(new SimpleTextWatcher(text -> 
            uploadContent.setTitle(text.toString())));
            
        binding.descriptionInput.addTextChangedListener(new SimpleTextWatcher(text -> 
            uploadContent.setDescription(text.toString())));
            
        binding.musicInput.addTextChangedListener(new SimpleTextWatcher(text -> 
            uploadContent.setMusic(text.toString())));
    }

    private void setupMediaPicker() {
        binding.btnAddMedia.setOnClickListener(v -> {
            if (selectedMedia.size() >= MAX_MEDIA_COUNT) {
                Toast.makeText(requireContext(), 
                    "Maximum " + MAX_MEDIA_COUNT + " media items allowed", 
                    Toast.LENGTH_SHORT).show();
                return;
            }
            
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            intent.setType("image/* video/*");
            mediaPickerLauncher.launch(intent);
        });
    }

    private void setupViewPager() {
        mediaPagerAdapter = new MediaPagerAdapter(requireContext());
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

    private void updateMediaPreviewVisibility() {
        binding.uploadPlaceholder.setVisibility(selectedMedia.isEmpty() ? View.VISIBLE : View.GONE);
        binding.mediaViewPager.setVisibility(selectedMedia.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private boolean validateInput() {
        boolean isValid = true;

        if (selectedMedia.isEmpty()) {
            Toast.makeText(requireContext(), "Please select at least one media item", Toast.LENGTH_SHORT).show();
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

        return isValid;
    }

    private void performUpload() {
        // TODO: Implement actual upload logic
        Toast.makeText(requireContext(), "Upload started...", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (requestCode == AUTOCOMPLETE_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                Place place = Autocomplete.getPlaceFromIntent(data);
                selectedPlace = place;
                binding.locationInput.setText(place.getName());
                selectedLocationText.setText(place.getAddress());
                selectedLocationText.setVisibility(View.VISIBLE);
            } else if (resultCode == AutocompleteActivity.RESULT_ERROR) {
                Status status = Autocomplete.getStatusFromIntent(data);
                Toast.makeText(requireContext(), "Error: " + status.getStatusMessage(), 
                    Toast.LENGTH_SHORT).show();
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void updatePriceRangeText(float min, float max) {
        String priceText = String.format(Locale.getDefault(), "$%.0f - $%.0f", min, max);
        priceRangeText.setText(priceText);
    }

    private void prepareUploadContent() {
        if (selectedPlace != null) {
            uploadContent.setLocation(selectedPlace.getName());
            uploadContent.setLatLng(selectedPlace.getLatLng());
        }
        
        List<Float> priceRange = priceRangeSlider.getValues();
        uploadContent.setPriceRange(new double[]{priceRange.get(0), priceRange.get(1)});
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
}