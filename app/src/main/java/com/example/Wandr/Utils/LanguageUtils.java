package com.example.Wandr.Utils;

import android.content.Context;
import android.util.Log;

import com.google.mlkit.nl.languageid.LanguageIdentification;
import com.google.mlkit.nl.languageid.LanguageIdentifier;
import com.google.mlkit.nl.translate.TranslateLanguage;
import com.google.mlkit.nl.translate.Translation;
import com.google.mlkit.nl.translate.Translator;
import com.google.mlkit.nl.translate.TranslatorOptions;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class LanguageUtils {
    private static final String TAG = "LanguageUtils";
    private final LanguageIdentifier languageIdentifier;
    private final Context context;

    public LanguageUtils(Context context) {
        this.context = context;
        this.languageIdentifier = LanguageIdentification.getClient();
    }

    public CompletableFuture<String> detectLanguage(String text) {
        CompletableFuture<String> future = new CompletableFuture<>();
        
        languageIdentifier.identifyLanguage(text)
            .addOnSuccessListener(languageCode -> {
                if (languageCode.equals("und")) {
                    future.complete(null);
                } else {
                    future.complete(languageCode);
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Language detection failed", e);
                future.complete(null);
            });
            
        return future;
    }

    public CompletableFuture<String> translateText(String text, String sourceLanguage, String targetLanguage) {
        CompletableFuture<String> future = new CompletableFuture<>();
        
        if (sourceLanguage.equals(targetLanguage)) {
            future.complete(text);
            return future;
        }

        TranslatorOptions options = new TranslatorOptions.Builder()
            .setSourceLanguage(sourceLanguage)
            .setTargetLanguage(targetLanguage)
            .build();

        Translator translator = Translation.getClient(options);

        translator.downloadModelIfNeeded()
            .addOnSuccessListener(v -> {
                translator.translate(text)
                    .addOnSuccessListener(translatedText -> {
                        future.complete(translatedText);
                        translator.close();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Translation failed", e);
                        future.complete(text);
                        translator.close();
                    });
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Model download failed", e);
                future.complete(text);
                translator.close();
            });

        return future;
    }

    public String getDeviceLanguage() {
        return Locale.getDefault().getLanguage();
    }
} 