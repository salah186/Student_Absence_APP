package com.example.youtubeguide;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class TeacherDashboard extends AppCompatActivity {

    ImageButton teacherProfileButton;
    MaterialCardView manageStudentsCard;
    TextView welcomeTeacherText;

    String teacherName, regNum, moduleId, moduleName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_dashboard);

        teacherProfileButton = findViewById(R.id.teacherProfileButton);
        manageStudentsCard = findViewById(R.id.manageStudentsCard);
        welcomeTeacherText = findViewById(R.id.welcomeTeacherText);

        teacherName = getIntent().getStringExtra("TEACHER_NAME");
        regNum = getIntent().getStringExtra("REG_NUM");
        moduleId = getIntent().getStringExtra("MODULE_ID");
        moduleName = getIntent().getStringExtra("MODULE_NAME");

        if (teacherName != null && !teacherName.isEmpty()) {
            String[] parts = teacherName.split(" ");
            String lastName = parts[parts.length - 1];
            welcomeTeacherText.setText("Welcome " + lastName);
        }

        teacherProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(TeacherDashboard.this, TeacherProfile.class);
            intent.putExtra("TEACHER_NAME", teacherName);
            intent.putExtra("REG_NUM", regNum);
            intent.putExtra("MODULE_NAME", moduleName);
            startActivity(intent);
        });

        manageStudentsCard.setOnClickListener(v -> {
            Intent intent = new Intent(TeacherDashboard.this, TeacherSessionSelect.class);
            intent.putExtra("MODULE_ID", moduleId);
            intent.putExtra("MODULE_NAME", moduleName);
            intent.putExtra("TEACHER_REG_NUM", regNum);
            startActivity(intent);
        });
    }
}