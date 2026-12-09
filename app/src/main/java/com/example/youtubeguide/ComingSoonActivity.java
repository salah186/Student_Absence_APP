package com.example.youtubeguide;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ComingSoonActivity extends AppCompatActivity {

    ImageButton backArrowButton;
    TextView moduleComingSoon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coming_soon);

        backArrowButton = findViewById(R.id.backArrowButton);
        moduleComingSoon = findViewById(R.id.moduleComingSoonText);

        String moduleName = getIntent().getStringExtra("MODULE_NAME");
        if (moduleName != null) {
            moduleComingSoon.setText("Appeals for " + moduleName + " will be available soon!");
        }

        backArrowButton.setOnClickListener(v -> finish());
    }
}