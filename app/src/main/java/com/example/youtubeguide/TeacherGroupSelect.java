package com.example.youtubeguide;

import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class TeacherGroupSelect extends AppCompatActivity {

    String moduleId, moduleName, teacherRegNum, sessionType;
    LinearLayout groupsContainer;
    String url = Constants.BASE_URL + "get_module_groups.php";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_group_select);

        moduleId = getIntent().getStringExtra("MODULE_ID");
        moduleName = getIntent().getStringExtra("MODULE_NAME");
        teacherRegNum = getIntent().getStringExtra("TEACHER_REG_NUM");
        sessionType = getIntent().getStringExtra("SESSION_TYPE");

        groupsContainer = findViewById(R.id.groupsContainer);
        findViewById(R.id.backArrowButton).setOnClickListener(v -> finish());

        fetchGroups();
    }

    private void fetchGroups() {
        StringRequest request = new StringRequest(Request.Method.POST, url, response -> {
            try {
                JSONObject json = new JSONObject(response);
                if (json.getString("status").equals("success")) {
                    JSONArray arr = json.getJSONArray("data");
                    groupsContainer.removeAllViews();

                    for (int i = 0; i < arr.length(); i++) {
                        String groupName = arr.getString(i);

                        MaterialButton btn = new MaterialButton(this);
                        btn.setText(groupName);
                        btn.setTextSize(16f);
                        btn.setAllCaps(false);
                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 160);
                        params.setMargins(0, 0, 0, 24);
                        btn.setLayoutParams(params);
                        btn.setCornerRadius(24);
                        btn.setBackgroundTintList(getResources().getColorStateList(android.R.color.white));
                        btn.setTextColor(getResources().getColor(android.R.color.black));
                        btn.setStrokeColorResource(android.R.color.darker_gray);
                        btn.setStrokeWidth(2);

                        btn.setOnClickListener(v -> {
                            Intent intent = new Intent(TeacherGroupSelect.this, TeacherStudentList.class);
                            intent.putExtra("MODULE_ID", moduleId);
                            intent.putExtra("MODULE_NAME", moduleName);
                            intent.putExtra("TEACHER_REG_NUM", teacherRegNum);
                            intent.putExtra("SESSION_TYPE", sessionType);
                            intent.putExtra("GROUP_NAME", groupName);
                            startActivity(intent);
                        });

                        groupsContainer.addView(btn);
                    }
                }
            } catch (Exception e) {
            }
        }, error -> {}) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("module_id", moduleId);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }
}