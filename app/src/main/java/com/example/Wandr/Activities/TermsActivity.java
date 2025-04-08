package com.example.Wandr.Activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;

import com.example.Wandr.R;
import com.example.Wandr.core.SettingsBaseActivity;

public class TermsActivity extends SettingsBaseActivity {
    private Toolbar toolbar;
    private TextView termsText;

    @Override
    protected void initializeViews() {
        setContentView(R.layout.activity_terms);
        rootView = findViewById(android.R.id.content);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.terms);
        }

        // Initialize views
        termsText = findViewById(R.id.terms_text);

        // Set up terms content
        termsText.setText(R.string.terms_content);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 