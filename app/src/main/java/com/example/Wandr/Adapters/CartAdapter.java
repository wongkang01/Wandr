package com.example.Wandr.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Wandr.Models.CartItem;
import com.example.Wandr.Models.Product;
import com.example.Wandr.R;

public class CartAdapter extends ListAdapter<CartItem, CartAdapter.CartViewHolder> {
    private Context context;
    private CartItemClickListener listener;

    public interface CartItemClickListener {
        void onQuantityChanged(Product product, int newQuantity);
        void onItemRemoved(Product product);
    }

    public CartAdapter(Context context, CartItemClickListener listener) {
        super(new CartDiffCallback());
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.cart_item, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem cartItem = getItem(position);
        holder.bind(cartItem);
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivProduct;
        private final TextView tvProductName;
        private final TextView tvPrice;
        private final TextView tvQuantity;
        private final ImageButton btnDecrease;
        private final ImageButton btnIncrease;
        private final ImageButton btnRemove;
        private CartItem currentItem;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivProduct);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            btnDecrease = itemView.findViewById(R.id.btnDecrease);
            btnIncrease = itemView.findViewById(R.id.btnIncrease);
            btnRemove = itemView.findViewById(R.id.btnRemove);

            setupClickListeners();
        }

        private void setupClickListeners() {
            btnDecrease.setOnClickListener(v -> {
                if (currentItem != null && currentItem.getQuantity() > 1) {
                    int newQuantity = currentItem.getQuantity() - 1;
                    updateQuantityWithAnimation(newQuantity);
                    listener.onQuantityChanged(currentItem.getProduct(), newQuantity);
                }
            });

            btnIncrease.setOnClickListener(v -> {
                if (currentItem != null) {
                    int newQuantity = currentItem.getQuantity() + 1;
                    updateQuantityWithAnimation(newQuantity);
                    listener.onQuantityChanged(currentItem.getProduct(), newQuantity);
                }
            });

            btnRemove.setOnClickListener(v -> {
                if (currentItem != null) {
                    animateRemoval();
                    listener.onItemRemoved(currentItem.getProduct());
                }
            });
        }

        private void updateQuantityWithAnimation(int newQuantity) {
            tvQuantity.startAnimation(AnimationUtils.loadAnimation(context, R.anim.quantity_change));
            tvQuantity.setText(String.valueOf(newQuantity));
        }

        private void animateRemoval() {
            itemView.startAnimation(AnimationUtils.loadAnimation(context, R.anim.item_remove));
        }

        public void bind(CartItem cartItem) {
            currentItem = cartItem;
            Product product = cartItem.getProduct();

            tvProductName.setText(product.getName());
            tvPrice.setText(String.format("$%.2f", product.getPrice()));
            tvQuantity.setText(String.valueOf(cartItem.getQuantity()));

            Glide.with(context)
                .load(product.getImage())
                .centerCrop()
                .into(ivProduct);
        }
    }

    private static class CartDiffCallback extends DiffUtil.ItemCallback<CartItem> {
        @Override
        public boolean areItemsTheSame(@NonNull CartItem oldItem, @NonNull CartItem newItem) {
            return oldItem.getProduct().getId().equals(newItem.getProduct().getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull CartItem oldItem, @NonNull CartItem newItem) {
            // Check if quantity has changed
            if (oldItem.getQuantity() != newItem.getQuantity()) {
                return false;
            }
            
            // Check if price has changed (in case of currency conversion)
            double oldPrice = oldItem.getProduct().getConvertedPrice() > 0 ? 
                oldItem.getProduct().getConvertedPrice() : 
                oldItem.getProduct().getPrice();
                
            double newPrice = newItem.getProduct().getConvertedPrice() > 0 ? 
                newItem.getProduct().getConvertedPrice() : 
                newItem.getProduct().getPrice();
                
            return oldPrice == newPrice;
        }
    }
} 