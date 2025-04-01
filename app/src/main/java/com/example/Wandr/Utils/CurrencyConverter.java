package com.example.Wandr.utils;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CurrencyConverter {
    /**
     * Callback interface for currency conversion operations.
     */
    public interface CurrencyConversionCallback {
        /**
         * Called when the exchange rate is successfully retrieved.
         * @param rate The exchange rate value
         */
        void onSuccess(double rate);

        /**
         * Called when an error occurs during the exchange rate retrieval.
         * @param message The error message
         */
        void onError(String message);
    }

    private static final String API_KEY = "fd28ce28d457ce5aab65df61";
    private static final String BASE_URL = "https://v6.exchangerate-api.com/v6/" + API_KEY + "/pair/";
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void getExchangeRate(String fromCurrency, String toCurrency, CurrencyConversionCallback callback) {
        executor.execute(() -> {
            try {
                URL url = new URL(BASE_URL + fromCurrency + "/" + toCurrency);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream())
                );
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject jsonResponse = new JSONObject(response.toString());
                double conversionRate = jsonResponse.getDouble("conversion_rate");

                mainHandler.post(() -> callback.onSuccess(conversionRate));

            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }
}