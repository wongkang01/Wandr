package com.example.Wandr.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.Wandr.R;

import java.util.List;

public class CurrencyAdapter extends ListAdapter<String, CurrencyAdapter.CurrencyViewHolder> {
    private String selectedCurrency;
    private final OnCurrencyClickListener listener;

    public interface OnCurrencyClickListener {
        void onCurrencyClick(String currency);
    }

    public CurrencyAdapter(List<String> currencies, String selectedCurrency, OnCurrencyClickListener listener) {
        super(new CurrencyDiffCallback());
        this.selectedCurrency = selectedCurrency;
        this.listener = listener;
        submitList(currencies);
    }

    public void setSelectedCurrency(String currency) {
        String oldSelection = this.selectedCurrency;
        this.selectedCurrency = currency;
        
        // Find and update the old selected item
        for (int i = 0; i < getCurrentList().size(); i++) {
            if (getCurrentList().get(i).equals(oldSelection) || 
                getCurrentList().get(i).equals(currency)) {
                notifyItemChanged(i);
            }
        }
    }

    @NonNull
    @Override
    public CurrencyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_currency, parent, false);
        return new CurrencyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CurrencyViewHolder holder, int position) {
        String currency = getItem(position);
        holder.bind(currency);
    }

    class CurrencyViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvCurrency;
        private final ImageView ivCheck;

        public CurrencyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCurrency = itemView.findViewById(R.id.tvCurrency);
            ivCheck = itemView.findViewById(R.id.ivCheck);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    String currency = getItem(position);
                    setSelectedCurrency(currency);
                    listener.onCurrencyClick(currency);
                }
            });
        }

        void bind(String currency) {
            tvCurrency.setText(currency);
            ivCheck.setVisibility(currency.equals(selectedCurrency) ? View.VISIBLE : View.GONE);
        }
    }

    private static class CurrencyDiffCallback extends DiffUtil.ItemCallback<String> {
        @Override
        public boolean areItemsTheSame(@NonNull String oldItem, @NonNull String newItem) {
            return oldItem.equals(newItem);
        }

        @Override
        public boolean areContentsTheSame(@NonNull String oldItem, @NonNull String newItem) {
            return oldItem.equals(newItem);
        }
    }
} 