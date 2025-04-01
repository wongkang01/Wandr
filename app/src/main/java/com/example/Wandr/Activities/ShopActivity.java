package com.example.Wandr.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Arrays;

import com.example.Wandr.Adapters.ProductAdapter;
import com.example.Wandr.Models.Product;
import com.example.Wandr.R;

public class ShopActivity extends AppCompatActivity {

    private RecyclerView productRecyclerView;
    private RecyclerView featuredProductRecyclerView;
    private ProductAdapter productAdapter;
    private ProductAdapter featuredProductAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop);

        productRecyclerView = findViewById(R.id.productRecyclerView);
        featuredProductRecyclerView = findViewById(R.id.featuredProductRecyclerView);

        // Initialize adapters with empty lists
        productAdapter = new ProductAdapter(this, new ArrayList<>());
        featuredProductAdapter = new ProductAdapter(this, new ArrayList<>());

        productRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        featuredProductRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        productRecyclerView.setAdapter(productAdapter);
        featuredProductRecyclerView.setAdapter(featuredProductAdapter);

        setupProductCardClickListeners();
        loadTestData();
    }

    private void loadTestData() {
        // Create some test products
        ArrayList<Product> featuredProducts = new ArrayList<>();
        featuredProducts.add(new Product(
            "Premium Backpack",
            129.99,
            "https://example.com/backpack.jpg",
            "A durable and stylish backpack perfect for travel.",
            "Backpacks"
        ));
        featuredProducts.add(new Product(
            "Hiking Boots",
            159.99,
            "https://example.com/boots.jpg",
            "Comfortable and waterproof hiking boots.",
            "Footwear"
        ));

        ArrayList<Product> allProducts = new ArrayList<>();
        allProducts.addAll(featuredProducts);
        allProducts.add(new Product(
            "Travel Camera",
            299.99,
            "https://example.com/camera.jpg",
            "High-quality camera for capturing travel memories.",
            "Electronics"
        ));

        // Set the data to adapters
        featuredProductAdapter.setProducts(featuredProducts);
        productAdapter.setProducts(allProducts);
    }

    private void setupProductCardClickListeners() {
        // For regular products
        productAdapter.setOnItemClickListener(product -> {
            Intent intent = new Intent(this, ProductDetailActivity.class);
            intent.putExtra("product_name", product.getName());
            intent.putExtra("product_price", product.getFormattedPrice());
            intent.putExtra("product_rating", product.getRating());
            intent.putExtra("product_description", product.getDescription());
            intent.putStringArrayListExtra("product_images", new ArrayList<>(product.getImageUrls()));
            startActivity(intent);
        });

        // For featured products
        featuredProductAdapter.setOnItemClickListener(product -> {
            Intent intent = new Intent(this, ProductDetailActivity.class);
            intent.putExtra("product_name", product.getName());
            intent.putExtra("product_price", product.getFormattedPrice());
            intent.putExtra("product_rating", product.getRating());
            intent.putExtra("product_description", product.getDescription());
            intent.putStringArrayListExtra("product_images", new ArrayList<>(product.getImageUrls()));
            startActivity(intent);
        });
    }
} 