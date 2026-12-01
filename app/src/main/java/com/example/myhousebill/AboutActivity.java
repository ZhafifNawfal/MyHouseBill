package com.example.myhousebill;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.content.Intent;
import android.net.Uri;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    TextView txtWebsite;
    Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        setTitle("About MyHouseBill");

        txtWebsite = findViewById(R.id.txtWebsite);
        btnBack = findViewById(R.id.btnBack);

        // Open GitHub website when clicked
        txtWebsite.setOnClickListener(v -> {
            String url = "https://github.com/ZhafifNawfal/MyHouseBill";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        });

        // Return to previous page
        btnBack.setOnClickListener(v -> finish());
    }
}