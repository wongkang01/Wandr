package com.example.Wandr.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.example.Wandr.Adapters.ProductImageAdapter;
import com.example.Wandr.Models.Product;
import com.example.Wandr.R;
import com.example.Wandr.Utils.ActivityPageUIHelper;
import com.example.Wandr.Utils.CartManager;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class ProductDetailsFragment extends Fragment {
    private static final String ARG_PRODUCT = "product";
    private Product product;
    private ViewPager2 productImagesPager;
    private TextView productName;
    private TextView productPrice;
    private TextView productDescription;
    private TextView quantityText;
    private TextView ratingText;
    private int currentQuantity = 1;
    private ViewPager2 viewPager;
    private TextView productNameText;
    private TextView productPriceText;
    private TextView productDescriptionText;
    private MaterialButton addToCartButton;
    private MaterialButton goToCartButton;

    public static ProductDetailsFragment newInstance(Product product) {
        ProductDetailsFragment fragment = new ProductDetailsFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PRODUCT, product);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            product = (Product) getArguments().getSerializable(ARG_PRODUCT);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_product_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        productImagesPager = view.findViewById(R.id.productImagesPager);
        productName = view.findViewById(R.id.productName);
        productPrice = view.findViewById(R.id.productPrice);
        productDescription = view.findViewById(R.id.productDescription);
        quantityText = view.findViewById(R.id.quantityText);
        ratingText = view.findViewById(R.id.ratingText);
        addToCartButton = view.findViewById(R.id.addToCartButton);
        goToCartButton = view.findViewById(R.id.goToCartButton);
        ImageButton decreaseQuantityButton = view.findViewById(R.id.decreaseQuantity);
        ImageButton increaseQuantityButton = view.findViewById(R.id.increaseQuantity);

        // Set up toolbar
        Toolbar toolbar = view.findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> {
            if (getActivity() != null) {
                getParentFragmentManager().popBackStack();
            }
        });

        // Set product details
        if (product != null) {
            productName.setText(product.getName());
            productPrice.setText(String.format("$%.2f", product.getPrice()));
            productDescription.setText(product.getDescription());
            ratingText.setText(String.format("%.1f/5", product.getRating()));

            // Set up rating stars
            ActivityPageUIHelper.setRatingStars(requireContext(), view.findViewById(R.id.ratingContainer), product.getRating());

            // Set up image pager (for now, just showing the main image)
            // TODO: Implement image pager adapter when multiple images are supported
            ProductImageAdapter imageAdapter = new ProductImageAdapter();
            productImagesPager.setAdapter(imageAdapter);
            
            // For now, just add the main image
            List<String> imageUrls = new ArrayList<>();
            imageUrls.add(product.getImageUrl());
            imageAdapter.setImageUrls(imageUrls);

            // Set up quantity controls
            decreaseQuantityButton.setOnClickListener(v -> {
                if (currentQuantity > 1) {
                    currentQuantity--;
                    quantityText.setText(String.valueOf(currentQuantity));
                }
            });

            increaseQuantityButton.setOnClickListener(v -> {
                currentQuantity++;
                quantityText.setText(String.valueOf(currentQuantity));
            });

            // Set up add to cart button
            addToCartButton.setOnClickListener(v -> {
                int quantity = Integer.parseInt(quantityText.getText().toString());
                CartManager.getInstance().addToCart(product, quantity);
                Toast.makeText(getContext(), "Added to cart", Toast.LENGTH_SHORT).show();
            });

            // Set up go to cart button
            goToCartButton.setOnClickListener(v -> {
                if (getActivity() != null) {
                    getActivity().getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.frameLayout, new CartFragment())
                            .addToBackStack(null)
                            .commit();
                }
            });
        }
    }
} 