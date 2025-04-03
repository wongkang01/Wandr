package com.example.Wandr.Activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.Wandr.R;

public class HelpActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.help);
        }

        // Initialize views
        TextView faqText = findViewById(R.id.faq_text);
        TextView contactSupportText = findViewById(R.id.contact_support_text);
        TextView reportBugText = findViewById(R.id.report_bug_text);

        // Set up click listeners
        faqText.setOnClickListener(v -> {
            // TODO: Implement FAQ section
            // For now, just show a message
            // You can create a separate FAQActivity later
        });

        contactSupportText.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:support@wandr.com"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Wandr Support Request");
            startActivity(Intent.createChooser(intent, "Send Email"));
        });

        reportBugText.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:bugs@wandr.com"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Wandr Bug Report");
            startActivity(Intent.createChooser(intent, "Send Email"));
        });
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 