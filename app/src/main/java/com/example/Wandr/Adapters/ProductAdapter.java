package com.example.Wandr.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Wandr.Models.Product;
import com.example.Wandr.R;

import java.util.List;

public class ProductAdapter extends ListAdapter<Product, ProductAdapter.ProductViewHolder> {
    private Context context;
    private OnProductClickListener listener;
    private String currentCurrency = "USD";
    private double exchangeRate = 1.0;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public ProductAdapter(Context context, List<Product> products, OnProductClickListener listener) {
        super(new ProductDiffCallback());
        this.context = context;
        this.listener = listener;
        submitList(products);
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.product_card_item, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = getItem(position);
        holder.bind(product);
    }

    public void updateCurrency(String currency, double rate) {
        this.currentCurrency = currency;
        this.exchangeRate = rate;
        notifyDataSetChanged();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvProductName;
        TextView tvRating;
        TextView tvPrice;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivProduct);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvPrice = itemView.findViewById(R.id.tvPrice);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onProductClick(getItem(position));
                }
            });
        }

        void bind(Product product) {
            tvProductName.setText(product.getName());
            tvRating.setText(String.format("%.1f", product.getRating()));
            
            String priceText = product.getFormattedPrice();
            if (priceText == null) {
                double priceToShow = product.getConvertedPrice() > 0 ? 
                    product.getConvertedPrice() : 
                    product.getPrice();
                priceText = getCurrencySymbol(currentCurrency) + String.format("%.2f", priceToShow);
            }
            tvPrice.setText(priceText);
            
            Glide.with(context)
                    .load(product.getImage())
                    .into(ivProduct);
        }

        private String getCurrencySymbol(String currencyCode) {
            switch (currencyCode) {
                case "USD": return "$";
                case "EUR": return "€";
                case "GBP": return "£";
                case "JPY": return "¥";
                case "AUD": return "A$";
                case "CAD": return "C$";
                case "CHF": return "Fr";
                case "CNY": return "¥";
                default: return "$";
            }
        }
    }

    private static class ProductDiffCallback extends DiffUtil.ItemCallback<Product> {
        @Override
        public boolean areItemsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            // Check if any price-related fields have changed
            String oldFormattedPrice = oldItem.getFormattedPrice();
            String newFormattedPrice = newItem.getFormattedPrice();
            
            if (oldFormattedPrice == null && newFormattedPrice == null) {
                // Both are null, check other price fields
                if (oldItem.getConvertedPrice() != newItem.getConvertedPrice()) {
                    return false;
                }
            } else if (oldFormattedPrice == null || newFormattedPrice == null) {
                // One is null and the other isn't
                return false;
            } else if (!oldFormattedPrice.equals(newFormattedPrice)) {
                // Both are non-null but different
                return false;
            }
            
            return oldItem.equals(newItem);
        }
    }
} 