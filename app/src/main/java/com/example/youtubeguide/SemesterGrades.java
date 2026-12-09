package com.example.youtubeguide;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import org.json.*;
import java.util.HashMap;
import java.util.Map;

public class SemesterGrades extends AppCompatActivity {

    ImageButton backArrowButton;
    LinearLayout modulesContainer;
    TextView finalGpaText, topHeader;
    String regNum, selectedSemester;
    String url = Constants.BASE_URL + "get_current_modules.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_semester_grades);

        regNum = getIntent().getStringExtra("REG_NUM");
        selectedSemester = getIntent().getStringExtra("SELECTED_SEMESTER");

        backArrowButton = findViewById(R.id.backArrowButton);
        modulesContainer = findViewById(R.id.modulesContainer);
        finalGpaText = findViewById(R.id.finalGpaText);
        topHeader = findViewById(R.id.topHeader);

        backArrowButton.setOnClickListener(v -> finish());

        if (selectedSemester != null) {
            String displaySemester = selectedSemester.replace("S", "Semester ");
            topHeader.setText(displaySemester + " Results");
        }

        loadModulesData();
    }

    private void loadModulesData() {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                if(jsonObject.getString("status").equals("success")) {

                    String semesterGpaStr = jsonObject.getString("semester_gpa");
                    finalGpaText.setText(semesterGpaStr);

                    JSONArray modulesArray = jsonObject.getJSONArray("modules");
                    modulesContainer.removeAllViews();

                    for(int i = 0; i < modulesArray.length(); i++) {
                        JSONObject mod = modulesArray.getJSONObject(i);
                        addModuleRow(
                                mod.getString("name"),
                                mod.getString("coef"),
                                mod.getString("grade"),
                                i == modulesArray.length() - 1
                        );
                    }
                }
            } catch (Exception e) {
                Toast.makeText(this, "Error parsing data", Toast.LENGTH_SHORT).show();
            }
        }, error -> Toast.makeText(this, "Connection Error", Toast.LENGTH_SHORT).show()){
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("registration_number", regNum);
                params.put("current_semester", selectedSemester);
                return params;
            }
        };

        stringRequest.setRetryPolicy(new DefaultRetryPolicy(10000, 1, 1.0f));
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void addModuleRow(String name, String coef, String grade, boolean isLast) {
        View rowView = getLayoutInflater().inflate(R.layout.new_module_row, null);

        TextView nameT = rowView.findViewById(R.id.moduleNameText);
        TextView coefT = rowView.findViewById(R.id.moduleCoefText);
        TextView gradeT = rowView.findViewById(R.id.moduleGradeText);

        nameT.setText(name);
        coefT.setText("Coef: " + coef);
        gradeT.setText(grade);

        try {
            double val = Double.parseDouble(grade);
            if (val >= 10.0) {
                gradeT.setTextColor(Color.parseColor("#065F46"));
                gradeT.setBackgroundResource(R.drawable.badge_green);
            } else {
                gradeT.setTextColor(Color.parseColor("#991B1B"));
                gradeT.setBackgroundResource(R.drawable.badge_red);
            }
        } catch (Exception e) {
            gradeT.setTextColor(Color.BLACK);
        }
        rowView.setClickable(true);
        rowView.setFocusable(true);

        final long[] lastClickTime = {0};

        rowView.setOnClickListener(v -> {
            long clickTime = System.currentTimeMillis();
            if (clickTime - lastClickTime[0] < 300) {
                Intent intent = new Intent(SemesterGrades.this, ComingSoonActivity.class);
                intent.putExtra("MODULE_NAME", name);
                startActivity(intent);
            }
            lastClickTime[0] = clickTime;
        });

        modulesContainer.addView(rowView);

        if (!isLast) {
            View divider = new View(this);
            divider.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 3));
            divider.setBackgroundColor(Color.parseColor("#F1F5F9"));
            modulesContainer.addView(divider);
        }
    }
}