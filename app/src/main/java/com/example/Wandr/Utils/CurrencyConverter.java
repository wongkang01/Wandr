package com.example.Wandr.Utils;

import android.util.Log;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Iterator;

public class CurrencyConverter {
    private static final String API_KEY = "fd28ce28d457ce5aab65df61";
    private static final String BASE_URL = "https://v6.exchangerate-api.com/v6/";
    private static Map<String, Double> exchangeRates = new HashMap<>();
    private static String baseCurrency = "USD";

    public static void updateExchangeRates() {
        new Thread(() -> {
            try {
                URL url = new URL(BASE_URL + API_KEY + "/latest/" + baseCurrency);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Accept", "application/json");

                if (connection.getResponseCode() == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONObject rates = jsonResponse.getJSONObject("conversion_rates");

                    // Clear existing rates
                    exchangeRates.clear();

                    // Add new rates using Iterator
                    Iterator<String> keys = rates.keys();
                    while (keys.hasNext()) {
                        String currency = keys.next();
                        exchangeRates.put(currency, rates.getDouble(currency));
                    }
                }
                connection.disconnect();
            } catch (Exception e) {
                Log.e("CurrencyConverter", "Error updating exchange rates: " + e.getMessage());
            }
        }).start();
    }

    public static double convert(double amount, String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return amount;
        }

        // If we don't have the exchange rates yet, update them
        if (exchangeRates.isEmpty()) {
            updateExchangeRates();
        }

        // Get the exchange rates
        Double fromRate = exchangeRates.get(fromCurrency);
        Double toRate = exchangeRates.get(toCurrency);

        if (fromRate == null || toRate == null) {
            Log.e("CurrencyConverter", "Exchange rate not found for " + fromCurrency + " or " + toCurrency);
            return amount;
        }

        // Convert to base currency first, then to target currency
        double amountInBase = amount / fromRate;
        return amountInBase * toRate;
    }

    public static void setBaseCurrency(String currency) {
        baseCurrency = currency;
        updateExchangeRates();
    }

    public static String getBaseCurrency() {
        return baseCurrency;
    }
} 