package com.example.youtubeguide;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import org.json.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ViewModules extends AppCompatActivity {

    ImageButton backArrowButton;
    LinearLayout semestersContainer, absencesContainer;
    TextView emptyTextMsg;
    String regNum, currentSemesterStr;
    String currentSemName = "S1";

    List<Button> semesterButtons = new ArrayList<>();
    String url = Constants.BASE_URL + "get_absences.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_modules);

        regNum = getIntent().getStringExtra("REG_NUM");
        currentSemesterStr = getIntent().getStringExtra("CURRENT_SEMESTER");

        backArrowButton = findViewById(R.id.backArrowButton);
        semestersContainer = findViewById(R.id.semestersContainer);
        absencesContainer = findViewById(R.id.absencesContainer);
        emptyTextMsg = findViewById(R.id.emptyTextMsg);

        backArrowButton.setOnClickListener(v -> finish());

        if (currentSemesterStr != null) {
            String numberOnly = currentSemesterStr.replaceAll("[^0-9]", "");
            if (!numberOnly.isEmpty()) {
                currentSemName = "S" + numberOnly;
            }
        }

        setupDynamicButtons();
    }

    private void setupDynamicButtons() {
        semestersContainer.removeAllViews();
        semesterButtons.clear();

        int currentSemNum = 1;
        if (currentSemesterStr != null) {
            String numberOnly = currentSemesterStr.replaceAll("[^0-9]", "");
            if (!numberOnly.isEmpty()) {
                currentSemNum = Integer.parseInt(numberOnly);
            }
        }

        for (int i = currentSemNum; i >= 1; i--) {
            String semName = "S" + i;
            Button btn = new Button(this);
            btn.setText(semName);
            btn.setTextSize(16f);
            btn.setAllCaps(false);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    220,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 24, 0);
            btn.setLayoutParams(params);

            btn.setOnClickListener(v -> {
                updateButtonStyles(btn);
                loadAbsencesData(semName);
            });

            semesterButtons.add(btn);
            semestersContainer.addView(btn);
        }

        if (!semesterButtons.isEmpty()) {
            semesterButtons.get(0).performClick();
        }
    }

    private void updateButtonStyles(Button selectedButton) {
        for (Button btn : semesterButtons) {
            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.RECTANGLE);
            drawable.setCornerRadius(30f);

            if (btn == selectedButton) {
                drawable.setColor(Color.parseColor("#1E3A8A"));
                btn.setTextColor(Color.WHITE);
            } else {
                drawable.setColor(Color.parseColor("#EAECEF"));
                btn.setTextColor(Color.parseColor("#555555"));
            }
            btn.setBackground(drawable);
        }
    }

    private void loadAbsencesData(String semester) {
        absencesContainer.removeAllViews();
        emptyTextMsg.setVisibility(View.GONE);

        boolean isCurrentSemester = semester.equals(currentSemName);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                if(jsonObject.getString("status").equals("success")) {
                    JSONArray dataArray = jsonObject.getJSONArray("data");

                    if(dataArray.length() == 0) {
                        emptyTextMsg.setText("No modules found for " + semester);
                        emptyTextMsg.setVisibility(View.VISIBLE);
                        absencesContainer.addView(emptyTextMsg);
                        return;
                    }

                    for(int i = 0; i < dataArray.length(); i++) {
                        JSONObject mod = dataArray.getJSONObject(i);
                        String name = mod.optString("module_name", "Unknown");
                        int threshold = mod.optInt("threshold", 5);
                        int coefficient = mod.optInt("coefficient", 1);
                        int td = mod.optInt("td_absences", 0);
                        int tp = mod.optInt("tp_absences", 0);
                        int total = mod.optInt("unjustified", 0);

                        addAbsenceRow(name, coefficient, td, tp, total, threshold, isCurrentSemester);
                    }
                } else {
                    Toast.makeText(this, jsonObject.optString("message"), Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Data Parsing Error", Toast.LENGTH_SHORT).show();
            }
        }, error -> Toast.makeText(this, "Connection Error", Toast.LENGTH_SHORT).show()){
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("registration_number", regNum);
                params.put("semester", semester);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void addAbsenceRow(String name, int coefficient, int td, int tp, int total, int threshold, boolean isCurrentSemester) {
        View rowView = getLayoutInflater().inflate(R.layout.absence_row, null);

        TextView modNameText = rowView.findViewById(R.id.modNameText);
        TextView modCoefText = rowView.findViewById(R.id.modCoefText);
        TextView tdCountText = rowView.findViewById(R.id.tdCountText);
        TextView tpCountText = rowView.findViewById(R.id.tpCountText);
        TextView totalCountText = rowView.findViewById(R.id.totalCountText);

        modNameText.setText(name);

        if (modCoefText != null) {
            modCoefText.setText("Coefficient: " + coefficient);
        }

        tdCountText.setText(String.valueOf(td));
        tpCountText.setText(String.valueOf(tp));
        totalCountText.setText(total + " / " + threshold);

        if (total == 0) {
            totalCountText.setTextColor(Color.parseColor("#4CAF50"));
        } else if (total >= threshold) {
            totalCountText.setTextColor(Color.parseColor("#E63946"));
        } else if (total == (threshold - 1)) {
            totalCountText.setTextColor(Color.parseColor("#F44336"));
        } else {
            totalCountText.setTextColor(Color.parseColor("#FF9800"));
        }

        ImageButton appealButton = rowView.findViewById(R.id.appealButton);

        if (isCurrentSemester) {
            appealButton.setVisibility(View.VISIBLE);
            appealButton.setOnClickListener(v -> {
                Intent intent = new Intent(ViewModules.this, AppealActivity.class);
                intent.putExtra("MODULE_NAME", name);
                intent.putExtra("REG_NUM", regNum);
                startActivity(intent);
            });
        } else {
            appealButton.setVisibility(View.GONE);
        }

        absencesContainer.addView(rowView);
    }
}