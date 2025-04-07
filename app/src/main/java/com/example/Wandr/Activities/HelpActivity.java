package com.example.Wandr.Activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;

import com.example.Wandr.R;
import com.example.Wandr.core.SettingsBaseActivity;

public class HelpActivity extends SettingsBaseActivity {
    private Toolbar toolbar;
    private TextView faqText;
    private TextView contactText;
    private TextView reportText;

    @Override
    protected void initializeViews() {
        setContentView(R.layout.activity_help);
        rootView = findViewById(android.R.id.content);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.help);
        }

        // Initialize views
        faqText = findViewById(R.id.faq_text);
        contactText = findViewById(R.id.contact_text);
        reportText = findViewById(R.id.report_text);

        // Set up text content
        setupTextContent();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupTextContent() {
        // Set up click listeners
        faqText.setOnClickListener(v -> {
            // TODO: Implement FAQ section
            // For now, just show a message
            // You can create a separate FAQActivity later
        });

        contactText.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:support@wandr.com"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Wandr Support Request");
            startActivity(Intent.createChooser(intent, "Send Email"));
        });

        reportText.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:bugs@wandr.com"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Wandr Bug Report");
            startActivity(Intent.createChooser(intent, "Send Email"));
        });
    }
} 