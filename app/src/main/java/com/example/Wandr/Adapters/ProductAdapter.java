package com.example.Wandr.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.Wandr.Models.Product;
import com.example.Wandr.R;
import com.example.Wandr.Fragments.ShopPageFragment;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {
    private Context context;
    private List<Product> products;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Product product);
    }

    public ProductAdapter(Context context, List<Product> products) {
        this.context = context;
        this.products = products;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        
        // Set product image
        Glide.with(context)
                .load(product.getImageUrl())
                .centerCrop()
                .into(holder.productImage);

        // Set product name
        holder.productName.setText(product.getName());

        // Set product price using formatted price
        holder.productPrice.setText(formatPrice(product.getPrice()));

        // Set click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(product);
            }
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    private String formatPrice(double price) {
        try {
            AppCompatActivity activity = (AppCompatActivity) context;
            ShopPageFragment fragment = (ShopPageFragment) activity
                    .getSupportFragmentManager()
                    .findFragmentByTag("shop_fragment");
            
            if (fragment != null) {
                double convertedPrice = price * fragment.getCurrentRate();
                String currencySymbol = getCurrencySymbol(fragment.getCurrentCurrency());
                return String.format("%s%.2f", currencySymbol, convertedPrice);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return String.format("$%.2f", price); // Default format if fragment not found
    }

    private String getCurrencySymbol(String currency) {
        switch (currency) {
            case "USD": return "$";
            case "EUR": return "€";
            case "GBP": return "£";
            case "JPY": return "¥";
            case "AUD": return "A$";
            case "CAD": return "C$";
            case "CHF": return "Fr";
            case "CNY": return "¥";
            case "INR": return "₹";
            default: return "$";
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName;
        TextView productPrice;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.productImage);
            productName = itemView.findViewById(R.id.productName);
            productPrice = itemView.findViewById(R.id.productPrice);
        }
    }
} 