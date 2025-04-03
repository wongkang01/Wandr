package com.example.Wandr.Activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Adapters.CartAdapter;
import com.example.Wandr.Models.CartItem;
import com.example.Wandr.Models.CartManager;
import com.example.Wandr.Models.Product;
import com.example.Wandr.R;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity implements CartAdapter.CartItemClickListener, CartManager.CartUpdateListener {
    private CartManager cartManager;
    private CartAdapter cartAdapter;
    private TextView tvTotalPrice;
    private TextView tvEmptyCart;
    private RecyclerView rvCartItems;
    private MaterialButton btnPay;
    private BottomSheetDialog checkoutBottomSheet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        // Initialize views
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        tvEmptyCart = findViewById(R.id.tvEmptyCart);
        rvCartItems = findViewById(R.id.rvCartItems);
        btnPay = findViewById(R.id.btnPay);

        // Initialize cart manager
        cartManager = CartManager.getInstance();
        cartManager.addListener(this);

        // Set up RecyclerView
        rvCartItems.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(this, this);
        rvCartItems.setAdapter(cartAdapter);

        // Set up pay button
        btnPay.setOnClickListener(v -> showCheckoutBottomSheet());

        // Update UI
        updateUI();
    }

    private void showCheckoutBottomSheet() {
        if (checkoutBottomSheet == null) {
            checkoutBottomSheet = new BottomSheetDialog(this);
            View bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_checkout, null);
            
            TextView tvCheckoutTotal = bottomSheetView.findViewById(R.id.tvCheckoutTotal);
            MaterialButton btnGooglePay = bottomSheetView.findViewById(R.id.btnGooglePay);
            ImageButton btnClose = bottomSheetView.findViewById(R.id.btnClose);
            
            // Set the total amount
            tvCheckoutTotal.setText(tvTotalPrice.getText());
            
            // Set up close button
            btnClose.setOnClickListener(v -> checkoutBottomSheet.dismiss());
            
            // Set up Google Pay button
            btnGooglePay.setOnClickListener(v -> {
                // TODO: Implement Google Pay integration
                Toast.makeText(this, "Google Pay integration coming soon!", Toast.LENGTH_SHORT).show();
                checkoutBottomSheet.dismiss();
            });
            
            checkoutBottomSheet.setContentView(bottomSheetView);
        }
        
        checkoutBottomSheet.show();
    }

    private void updateUI() {
        List<CartItem> cartItems = cartManager.getCartItems();
        
        if (cartItems.isEmpty()) {
            tvEmptyCart.setVisibility(View.VISIBLE);
            rvCartItems.setVisibility(View.GONE);
            btnPay.setEnabled(false);
        } else {
            tvEmptyCart.setVisibility(View.GONE);
            rvCartItems.setVisibility(View.VISIBLE);
            btnPay.setEnabled(true);
        }

        // Submit the new list without clearing first
        cartAdapter.submitList(cartItems);
        updateTotal();
    }

    private void updateTotal() {
        double total = cartManager.getTotalConvertedPrice();
        String formattedTotal = String.format("$%.2f", total);
        tvTotalPrice.setText(formattedTotal);
    }

    @Override
    public void onQuantityChanged(Product product, int newQuantity) {
        cartManager.updateQuantity(product, newQuantity);
        updateTotal();
    }

    @Override
    public void onItemRemoved(Product product) {
        cartManager.removeItem(product);
        updateTotal();
    }

    @Override
    public void onCartUpdated() {
        updateUI();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cartManager.removeListener(this);
    }
} 