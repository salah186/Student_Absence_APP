package com.example.youtubeguide;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class RiskDisplayActivity extends AppCompatActivity {

    private TextView studentNameText, statusBadgeText, riskScoreText, totalAbsencesText;
    private ImageButton backArrow;
    private static final String API_URL = Constants.BASE_URL + "get_student_risk.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_risk_display);

        studentNameText = findViewById(R.id.studentNameText);
        statusBadgeText = findViewById(R.id.statusBadgeText);
        riskScoreText = findViewById(R.id.riskScoreText);
        totalAbsencesText = findViewById(R.id.totalAbsencesText);
        backArrow = findViewById(R.id.backArrow);

        backArrow.setOnClickListener(v -> finish());

        String regNumber = getIntent().getStringExtra("REG_NUM");

        if (regNumber != null) {
            regNumber = regNumber.trim();
        }

        if (regNumber == null || regNumber.isEmpty()) {
            regNumber = "202251296516";
        }

        fetchRiskData(regNumber);
    }

    private void fetchRiskData(String regNumber) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, API_URL,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        if (jsonObject.has("status") && jsonObject.getString("status").equals("error")) {
                            Toast.makeText(RiskDisplayActivity.this, jsonObject.optString("message"), Toast.LENGTH_LONG).show();
                            return;
                        }

                        String name = jsonObject.optString("name", "Unknown Student");
                        double riskScore = jsonObject.optDouble("risk_score", 0.0);
                        int totalAbsences = jsonObject.optInt("total_absences", 0);

                        studentNameText.setText(name);
                        totalAbsencesText.setText("Total Absences in all modules: " + totalAbsences);

                        String formattedScore = String.format("%.2f%%", riskScore);
                        riskScoreText.setText(formattedScore);

                        GradientDrawable badgeBackground = new GradientDrawable();
                        badgeBackground.setCornerRadius(50f);

                        if (riskScore >= 70) {
                            riskScoreText.setTextColor(Color.parseColor("#D32F2F"));
                            statusBadgeText.setText("Status: Danger of Exclusion");
                            statusBadgeText.setTextColor(Color.parseColor("#991B1B"));
                            badgeBackground.setColor(Color.parseColor("#FEE2E2"));
                        } else if (riskScore >= 40) {
                            riskScoreText.setTextColor(Color.parseColor("#F57C00"));
                            statusBadgeText.setText("Status: Warning");
                            statusBadgeText.setTextColor(Color.parseColor("#E65100"));
                            badgeBackground.setColor(Color.parseColor("#FFF3E0"));
                        } else {
                            riskScoreText.setTextColor(Color.parseColor("#2E7D32"));
                            statusBadgeText.setText("Status: Safe");
                            statusBadgeText.setTextColor(Color.parseColor("#065F46"));
                            badgeBackground.setColor(Color.parseColor("#D1FAE5"));
                        }

                        statusBadgeText.setBackground(badgeBackground);
                        statusBadgeText.setVisibility(View.VISIBLE);

                    } catch (Exception e) {
                        Toast.makeText(RiskDisplayActivity.this, "Parse Error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(RiskDisplayActivity.this, "Server Error", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("registration_number", regNumber);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(stringRequest);
    }
}