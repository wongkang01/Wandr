package com.example.Wandr.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Wandr.Models.CartItem;
import com.example.Wandr.R;
import com.example.Wandr.Utils.CartManager;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private List<CartItem> cartItems;
    private CartManager cartManager;

    public CartAdapter() {
        this.cartManager = CartManager.getInstance();
        this.cartItems = cartManager.getCartItems();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem cartItem = cartItems.get(position);
        
        // Set product name and price
        holder.productName.setText(cartItem.getProduct().getName());
        holder.productPrice.setText(String.format("$%.2f", cartItem.getProduct().getPrice()));
        holder.quantityText.setText(String.valueOf(cartItem.getQuantity()));

        // Load product image
        Glide.with(holder.itemView.getContext())
                .load(cartItem.getProduct().getImageUrl())
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.error_image)
                .into(holder.productImage);

        // Set up quantity controls
        holder.increaseQuantity.setOnClickListener(v -> {
            cartManager.updateQuantity(cartItem.getProduct().getId(), cartItem.getQuantity() + 1);
            notifyDataSetChanged();
        });

        holder.decreaseQuantity.setOnClickListener(v -> {
            if (cartItem.getQuantity() > 1) {
                cartManager.updateQuantity(cartItem.getProduct().getId(), cartItem.getQuantity() - 1);
                notifyDataSetChanged();
            }
        });

        // Set up remove button
        holder.removeButton.setOnClickListener(v -> {
            cartManager.removeFromCart(cartItem.getProduct().getId());
            notifyDataSetChanged();
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public void updateCartItems() {
        this.cartItems = cartManager.getCartItems();
        notifyDataSetChanged();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName;
        TextView productPrice;
        TextView quantityText;
        ImageButton increaseQuantity;
        ImageButton decreaseQuantity;
        ImageButton removeButton;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.productImage);
            productName = itemView.findViewById(R.id.productName);
            productPrice = itemView.findViewById(R.id.productPrice);
            quantityText = itemView.findViewById(R.id.quantityText);
            increaseQuantity = itemView.findViewById(R.id.increaseQuantity);
            decreaseQuantity = itemView.findViewById(R.id.decreaseQuantity);
            removeButton = itemView.findViewById(R.id.removeButton);
        }
    }
} 