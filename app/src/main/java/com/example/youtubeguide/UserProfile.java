package com.example.youtubeguide; // غيرها لتطابق الباكيج الخاص بك

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class UserProfile extends AppCompatActivity {

    ImageButton backArrowButton;
    Button logoutButton;
    TextView profileName, profileRegNum, profileCollege, profileLevel, profileBacGrade, profileCgpa, profileResidency;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        backArrowButton = findViewById(R.id.backArrowButton);
        logoutButton = findViewById(R.id.logoutButton);
        profileName = findViewById(R.id.profileName);
        profileRegNum = findViewById(R.id.profileRegNum);
        profileCollege = findViewById(R.id.profileCollege);
        profileLevel = findViewById(R.id.profileLevel);
        profileBacGrade = findViewById(R.id.profileBacGrade);
        profileCgpa = findViewById(R.id.profileCgpa);
        profileResidency = findViewById(R.id.profileResidency);

        profileName.setText(getIntent().getStringExtra("STUDENT_NAME"));
        profileRegNum.setText("Registration ID: " + getIntent().getStringExtra("REG_NUM"));
        profileCollege.setText("Specialty: " + getIntent().getStringExtra("SPECIALTY"));
        profileLevel.setText("Level: " + getIntent().getStringExtra("LEVEL"));
        profileBacGrade.setText("Bac Result: " + getIntent().getStringExtra("BAC_GRADE"));
        profileCgpa.setText("Overall GPA: " + getIntent().getStringExtra("OVERALL_GPA"));
        profileResidency.setText("Campus Status: " + getIntent().getStringExtra("RESIDENCY"));

        backArrowButton.setOnClickListener(v -> finish());

        logoutButton.setOnClickListener(v -> {
            Intent intent = new Intent(UserProfile.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}