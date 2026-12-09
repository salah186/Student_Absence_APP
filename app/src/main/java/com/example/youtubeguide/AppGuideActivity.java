package com.example.youtubeguide;

import android.os.Bundle;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;

public class AppGuideActivity extends AppCompatActivity {

    ImageButton backArrowButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_guide);

        backArrowButton = findViewById(R.id.backArrowButton);

        backArrowButton.setOnClickListener(v -> finish());
    }
}