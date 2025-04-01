package com.example.Wandr.Fragments;

import android.app.Activity;
import android.content.Intent;
import androidx.biometric.BiometricPrompt;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.Wandr.R;
import com.example.Wandr.Utils.CartManager;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.wallet.AutoResolveHelper;
import com.google.android.gms.wallet.IsReadyToPayRequest;
import com.google.android.gms.wallet.PaymentData;
import com.google.android.gms.wallet.PaymentDataRequest;
import com.google.android.gms.wallet.PaymentsClient;
import com.google.android.gms.wallet.Wallet;
import com.google.android.gms.wallet.WalletConstants;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.concurrent.Executor;

public class PaymentBottomSheetFragment extends BottomSheetDialogFragment {
    private static final int LOAD_PAYMENT_DATA_REQUEST_CODE = 991;
    private static final String MERCHANT_NAME = "Wandr Store";
    private static final String MERCHANT_ID = "01234567890123456789"; // Replace with your merchant ID

    private MaterialButton googlePayButton;
    private MaterialButton confirmPaymentButton;
    private TextView paymentAmountText;
    private LinearProgressIndicator progressIndicator;
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;
    private boolean isGooglePayReady = false;
    private PaymentsClient paymentsClient;
    private double totalAmount;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_payment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        googlePayButton = view.findViewById(R.id.googlePayButton);
        confirmPaymentButton = view.findViewById(R.id.confirmPaymentButton);
        paymentAmountText = view.findViewById(R.id.paymentAmountText);
        progressIndicator = view.findViewById(R.id.progressIndicator);

        // Set payment amount
        totalAmount = CartManager.getInstance().getTotalPrice();
        paymentAmountText.setText(String.format("$%.2f", totalAmount));

        // Initialize Google Pay
        initializeGooglePay();

        // Initialize biometric prompt
        setupBiometricPrompt();

        // Set up Google Pay button
        googlePayButton.setOnClickListener(v -> {
            if (isGooglePayReady) {
                requestPayment();
            } else {
                Toast.makeText(getContext(), "Google Pay is not available", Toast.LENGTH_SHORT).show();
            }
        });

        // Set up confirm payment button
        confirmPaymentButton.setOnClickListener(v -> {
            if (isGooglePayReady) {
                authenticateAndProcessPayment();
            }
        });
    }

    private void initializeGooglePay() {
        // Create a PaymentsClient
        Wallet.WalletOptions walletOptions = new Wallet.WalletOptions.Builder()
                .setEnvironment(WalletConstants.ENVIRONMENT_TEST)
                .build();

        paymentsClient = Wallet.getPaymentsClient(requireActivity(), walletOptions);

        // Check if Google Pay is ready
        IsReadyToPayRequest request = createIsReadyToPayRequest();
        Task<Boolean> task = paymentsClient.isReadyToPay(request);
        task.addOnCompleteListener(
                completedTask -> {
                    try {
                        boolean result = completedTask.getResult(ApiException.class);
                        isGooglePayReady = result;
                        googlePayButton.setEnabled(result);
                        if (!result) {
                            Toast.makeText(getContext(), "Google Pay is not available", Toast.LENGTH_SHORT).show();
                        }
                    } catch (ApiException e) {
                        handleError("Error checking Google Pay availability: " + e.getMessage());
                    }
                });
    }

    private IsReadyToPayRequest createIsReadyToPayRequest() {
        JSONObject isReadyToPayJson = new JSONObject();
        try {
            JSONArray allowedPaymentMethods = new JSONArray();
            allowedPaymentMethods.put(new JSONObject()
                    .put("type", "CARD")
                    .put("parameters", new JSONObject()
                            .put("allowedAuthMethods", new JSONArray()
                                    .put("PAN_ONLY")
                                    .put("CRYPTOGRAM_3DS"))
                            .put("allowedCardNetworks", new JSONArray()
                                    .put("VISA")
                                    .put("MASTERCARD"))));
            isReadyToPayJson.put("apiVersion", 2);
            isReadyToPayJson.put("apiVersionMinor", 0);
            isReadyToPayJson.put("allowedPaymentMethods", allowedPaymentMethods);
        } catch (JSONException e) {
            handleError("Error creating Google Pay request: " + e.getMessage());
        }
        return IsReadyToPayRequest.fromJson(isReadyToPayJson.toString());
    }

    private void requestPayment() {
        PaymentDataRequest request = createPaymentDataRequest();
        AutoResolveHelper.resolveTask(
                paymentsClient.loadPaymentData(request),
                requireActivity(),
                LOAD_PAYMENT_DATA_REQUEST_CODE);
    }

    private PaymentDataRequest createPaymentDataRequest() {
        JSONObject paymentDataRequest = new JSONObject();
        try {
            paymentDataRequest.put("apiVersion", 2);
            paymentDataRequest.put("apiVersionMinor", 0);
            paymentDataRequest.put("allowedPaymentMethods", new JSONArray()
                    .put(new JSONObject()
                            .put("type", "CARD")
                            .put("parameters", new JSONObject()
                                    .put("allowedAuthMethods", new JSONArray()
                                            .put("PAN_ONLY")
                                            .put("CRYPTOGRAM_3DS"))
                                    .put("allowedCardNetworks", new JSONArray()
                                            .put("VISA")
                                            .put("MASTERCARD")))
                            .put("tokenizationSpecification", new JSONObject()
                                    .put("type", "PAYMENT_GATEWAY")
                                    .put("parameters", new JSONObject()
                                            .put("gateway", "example")
                                            .put("gatewayMerchantId", MERCHANT_ID)))));
            paymentDataRequest.put("merchantInfo", new JSONObject()
                    .put("merchantName", MERCHANT_NAME)
                    .put("merchantId", MERCHANT_ID));
            paymentDataRequest.put("transactionInfo", new JSONObject()
                    .put("totalPriceStatus", "FINAL")
                    .put("totalPrice", String.format("%.2f", totalAmount))
                    .put("currencyCode", "USD"));
        } catch (JSONException e) {
            handleError("Error creating payment request: " + e.getMessage());
        }
        return PaymentDataRequest.fromJson(paymentDataRequest.toString());
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        switch (requestCode) {
            case LOAD_PAYMENT_DATA_REQUEST_CODE:
                switch (resultCode) {
                    case Activity.RESULT_OK:
                        if (data != null) {
                            PaymentData paymentData = PaymentData.getFromIntent(data);
                            if (paymentData != null) {
                                handlePaymentSuccess(paymentData);
                            } else {
                                handleError("Payment data is null");
                            }
                        }
                        break;
                    case Activity.RESULT_CANCELED:
                        // User cancelled the payment
                        break;
                    case AutoResolveHelper.RESULT_ERROR:
                        Status status = AutoResolveHelper.getStatusFromIntent(data);
                        if (status != null) {
                            handleError("Payment error: " + status.getStatusMessage());
                        }
                        break;
                    default:
                        handleError("Unknown error occurred");
                }
                break;
            default:
                super.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void handlePaymentSuccess(PaymentData paymentData) {
        // Show loading state
        setLoading(true);

        // Process the payment token
        String paymentToken = paymentData.getPaymentMethodToken().getToken();
        // TODO: Send paymentToken to your backend for processing
        // For now, we'll simulate a successful payment
        new android.os.Handler().postDelayed(() -> {
            setLoading(false);
            authenticateAndProcessPayment();
        }, 2000);
    }

    private void setupBiometricPrompt() {
        Executor executor = ContextCompat.getMainExecutor(requireContext());
        biometricPrompt = new BiometricPrompt(this, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        processPayment();
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        handleError("Authentication error: " + errString);
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        super.onAuthenticationFailed();
                        handleError("Authentication failed");
                    }
                });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Confirm Payment")
                .setSubtitle("Use biometric to confirm your payment")
                .setNegativeButtonText("Cancel")
                .build();
    }

    private void authenticateAndProcessPayment() {
        biometricPrompt.authenticate(promptInfo);
    }

    private void processPayment() {
        setLoading(true);
        // TODO: Implement actual payment processing with your backend
        // For now, we'll simulate a successful payment
        new android.os.Handler().postDelayed(() -> {
            setLoading(false);
            Toast.makeText(getContext(), "Payment successful!", Toast.LENGTH_SHORT).show();
            CartManager.getInstance().clearCart();
            dismiss();
        }, 1500);
    }

    private void setLoading(boolean isLoading) {
        progressIndicator.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        googlePayButton.setEnabled(!isLoading);
        confirmPaymentButton.setEnabled(!isLoading);
    }

    private void handleError(String errorMessage) {
        setLoading(false);
        Toast.makeText(getContext(), errorMessage, Toast.LENGTH_LONG).show();
    }
} 