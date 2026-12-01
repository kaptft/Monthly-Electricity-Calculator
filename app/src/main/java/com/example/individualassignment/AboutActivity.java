package com.example.individualassignment;

import android.os.Bundle;
import android.widget.TextView;

import android.content.Intent;
import android.net.Uri;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    TextView tvWebsite;

    // Replace this with your actual GitHub repository URL
    private static final String WEBSITE_URL =
            "https://github.com/yourusername/WattWise";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        tvWebsite = findViewById(R.id.tvWebsite);

        // Open application website
        tvWebsite.setOnClickListener(v -> {

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(WEBSITE_URL)
            );

            startActivity(intent);
        });
    }
}
