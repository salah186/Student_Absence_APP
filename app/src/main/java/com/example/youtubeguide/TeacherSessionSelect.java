package com.example.youtubeguide;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class TeacherSessionSelect extends AppCompatActivity {

    String moduleId, moduleName, teacherRegNum;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_session_select);

        moduleId = getIntent().getStringExtra("MODULE_ID");
        moduleName = getIntent().getStringExtra("MODULE_NAME");
        teacherRegNum = getIntent().getStringExtra("TEACHER_REG_NUM");

        TextView moduleNameText = findViewById(R.id.moduleNameText);
        moduleNameText.setText("Module: " + moduleName);

        findViewById(R.id.backArrowButton).setOnClickListener(v -> finish());

        findViewById(R.id.cardTd).setOnClickListener(v -> openGroupSelect("TD"));
        findViewById(R.id.cardTp).setOnClickListener(v -> openGroupSelect("TP"));
    }

    private void openGroupSelect(String sessionType) {
        Intent intent = new Intent(TeacherSessionSelect.this, TeacherGroupSelect.class);
        intent.putExtra("MODULE_ID", moduleId);
        intent.putExtra("MODULE_NAME", moduleName);
        intent.putExtra("TEACHER_REG_NUM", teacherRegNum);
        intent.putExtra("SESSION_TYPE", sessionType);
        startActivity(intent);
    }
}