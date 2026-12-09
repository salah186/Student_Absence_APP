package com.example.youtubeguide;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class TeacherProfile extends AppCompatActivity {

    ImageButton backArrowButton;
    Button logoutButton;
    TextView teacherProfileName, teacherProfileRegNum, teacherProfileModule;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_profile);

        backArrowButton = findViewById(R.id.backArrowButton);
        logoutButton = findViewById(R.id.logoutButton);
        teacherProfileName = findViewById(R.id.teacherProfileName);
        teacherProfileRegNum = findViewById(R.id.teacherProfileRegNum);
        teacherProfileModule = findViewById(R.id.teacherProfileModule);

        teacherProfileName.setText(getIntent().getStringExtra("TEACHER_NAME"));
        teacherProfileRegNum.setText("Registration ID:  " + getIntent().getStringExtra("REG_NUM"));
        teacherProfileModule.setText("Teaching Module:  " + getIntent().getStringExtra("MODULE_NAME"));

        backArrowButton.setOnClickListener(v -> finish());

        logoutButton.setOnClickListener(v -> {
            Intent intent = new Intent(TeacherProfile.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}