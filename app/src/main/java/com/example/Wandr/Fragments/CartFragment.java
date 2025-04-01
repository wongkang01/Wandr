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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.Adapters.CartAdapter;
import com.example.Wandr.R;
import com.example.Wandr.Utils.CartManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class CartFragment extends Fragment implements CartManager.OnCartChangeListener {
    private RecyclerView cartItemsRecyclerView;
    private CartAdapter cartAdapter;
    private View emptyCartLayout;
    private MaterialCardView cartSummaryCard;
    private TextView subtotalText;
    private TextView shippingText;
    private TextView totalText;
    private MaterialButton checkoutButton;
    private CartManager cartManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize views
        cartItemsRecyclerView = view.findViewById(R.id.cartItemsRecyclerView);
        emptyCartLayout = view.findViewById(R.id.emptyCartLayout);
        cartSummaryCard = view.findViewById(R.id.cartSummaryCard);
        subtotalText = view.findViewById(R.id.subtotalText);
        shippingText = view.findViewById(R.id.shippingText);
        totalText = view.findViewById(R.id.totalText);
        checkoutButton = view.findViewById(R.id.checkoutButton);

        // Initialize CartManager
        cartManager = CartManager.getInstance();
        cartManager.setCartChangeListener(this);

        // Set up RecyclerView
        cartAdapter = new CartAdapter();
        cartItemsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        cartItemsRecyclerView.setAdapter(cartAdapter);

        // Set up toolbar
        view.findViewById(R.id.toolbar).setOnClickListener(v -> {
            if (getActivity() != null) {
                getParentFragmentManager().popBackStack();
            }
        });

        // Set up checkout button
        checkoutButton.setOnClickListener(v -> {
            if (cartManager.getCartItems().isEmpty()) {
                Toast.makeText(getContext(), "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            PaymentBottomSheetFragment paymentBottomSheet = new PaymentBottomSheetFragment();
            paymentBottomSheet.show(getParentFragmentManager(), "payment_bottom_sheet");
        });

        // Update UI
        updateUI();
    }

    private void updateUI() {
        if (cartManager.getCartItems().isEmpty()) {
            emptyCartLayout.setVisibility(View.VISIBLE);
            cartSummaryCard.setVisibility(View.GONE);
        } else {
            emptyCartLayout.setVisibility(View.GONE);
            cartSummaryCard.setVisibility(View.VISIBLE);

            // Update summary
            double subtotal = cartManager.getTotalPrice();
            double shipping = subtotal > 0 ? 5.99 : 0; // Example shipping cost
            double total = subtotal + shipping;

            subtotalText.setText(String.format("$%.2f", subtotal));
            shippingText.setText(String.format("$%.2f", shipping));
            totalText.setText(String.format("$%.2f", total));
        }

        cartAdapter.updateCartItems();
    }

    @Override
    public void onCartChanged() {
        updateUI();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        cartManager.setCartChangeListener(null);
    }
} 