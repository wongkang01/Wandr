package com.example.Wandr.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.example.Wandr.R;
import java.util.List;

public class CurrencySpinnerAdapter extends ArrayAdapter<String> {
    private Context context;
    private List<String> currencies;

    public CurrencySpinnerAdapter(Context context, List<String> currencies) {
        super(context, R.layout.item_currency_spinner, currencies);
        this.context = context;
        this.currencies = currencies;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_currency_spinner, parent, false);
        }

        TextView textView = convertView.findViewById(R.id.currencyText);
        textView.setText(currencies.get(position));
        textView.setTextColor(context.getResources().getColor(R.color.PrimaryBlue));

        return convertView;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_currency_spinner_dropdown, parent, false);
        }

        TextView textView = convertView.findViewById(R.id.currencyText);
        textView.setText(currencies.get(position));
        textView.setTextColor(context.getResources().getColor(R.color.PrimaryBlue));

        return convertView;
    }
} 