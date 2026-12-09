package com.example.youtubeguide;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.messaging.FirebaseMessaging;
import java.util.HashMap;
import java.util.Map;

public class DashBoard extends AppCompatActivity {

    com.google.android.material.imageview.ShapeableImageView guestButton;
    MaterialCardView modulesButton, reportButton, annualRatesButton;
    TextView helloText;

    // THE FIX: Changed from ImageView to MaterialCardView
    MaterialCardView guideHatButton;

    String studentName, regNum, currentSemester, overallStatus;
    int totalSemesters;
    String specialty, level, bacGrade, overallGpa, residency;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dash_board);

        studentName = getIntent().getStringExtra("STUDENT_NAME");
        regNum = getIntent().getStringExtra("REG_NUM");
        currentSemester = getIntent().getStringExtra("CURRENT_SEMESTER");
        overallStatus = getIntent().getStringExtra("OVERALL_STATUS");
        totalSemesters = getIntent().getIntExtra("TOTAL_SEMESTERS", 0);

        specialty = getIntent().getStringExtra("SPECIALTY");
        level = getIntent().getStringExtra("LEVEL");
        bacGrade = getIntent().getStringExtra("BAC_GRADE");
        overallGpa = getIntent().getStringExtra("OVERALL_GPA");
        residency = getIntent().getStringExtra("RESIDENCY");

        if ("Excluded".equals(overallStatus)) {
            Toast.makeText(this, "WARNING: You are EXCLUDED in one or more modules!", Toast.LENGTH_LONG).show();
        }

        guestButton = findViewById(R.id.guest_button);
        modulesButton = findViewById(R.id.modules_button);
        reportButton = findViewById(R.id.report_button);
        annualRatesButton = findViewById(R.id.Annual_rates);
        helloText = findViewById(R.id.helloText);
        guideHatButton = findViewById(R.id.guide_hat_button);

        String displayName = "Student";

        if (studentName != null && !studentName.trim().isEmpty()) {
            String[] nameParts = studentName.trim().split("\\s+");
            displayName = nameParts[nameParts.length - 1];

            if (displayName.length() > 0) {
                displayName = displayName.substring(0, 1).toUpperCase() + displayName.substring(1).toLowerCase();
            }
        }

        helloText.setText("Hello, " + displayName);

        guideHatButton.setOnClickListener(v -> {
            Intent intent = new Intent(DashBoard.this, AppGuideActivity.class);
            startActivity(intent);
        });

        annualRatesButton.setOnClickListener(v -> {
            Intent intent = new Intent(DashBoard.this, AnnualRates.class);
            intent.putExtra("REG_NUM", regNum);
            intent.putExtra("CURRENT_SEMESTER", currentSemester);
            intent.putExtra("TOTAL_SEMESTERS", totalSemesters);
            startActivity(intent);
        });

        guestButton.setOnClickListener(v -> {
            Intent intent = new Intent(DashBoard.this, UserProfile.class);
            intent.putExtra("STUDENT_NAME", studentName);
            intent.putExtra("REG_NUM", regNum);
            intent.putExtra("OVERALL_STATUS", overallStatus);
            intent.putExtra("SPECIALTY", specialty);
            intent.putExtra("LEVEL", level);
            intent.putExtra("BAC_GRADE", bacGrade);
            intent.putExtra("OVERALL_GPA", overallGpa);
            intent.putExtra("RESIDENCY", residency);
            startActivity(intent);
        });

        modulesButton.setOnClickListener(v -> {
            Intent intent = new Intent(DashBoard.this, ViewModules.class);
            intent.putExtra("REG_NUM", regNum);
            intent.putExtra("TOTAL_SEMESTERS", totalSemesters);
            intent.putExtra("CURRENT_SEMESTER", currentSemester);
            startActivity(intent);
        });

        reportButton.setOnClickListener(v -> {
            Intent intent = new Intent(DashBoard.this, RiskDisplayActivity.class);
            intent.putExtra("REG_NUM", regNum);
            startActivity(intent);
        });

        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        return;
                    }
                    String token = task.getResult();
                    sendTokenToServer(token);
                });
    }

    private void sendTokenToServer(String token) {
        String tokenUrl = Constants.BASE_URL + "update_token.php";

        StringRequest request = new StringRequest(Request.Method.POST, tokenUrl,
                response -> Log.d("FCM_TOKEN", "Token saved: " + response),
                error -> Log.e("FCM_TOKEN", "Failed to save token")) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("registration_number", regNum);
                params.put("fcm_token", token);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}