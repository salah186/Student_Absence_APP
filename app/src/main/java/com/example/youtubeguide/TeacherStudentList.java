package com.example.youtubeguide;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TeacherStudentList extends AppCompatActivity {

    RecyclerView studentsRecyclerView;
    ImageButton backArrowButton;
    EditText searchEditText;
    TextView headerTitle;

    String moduleId, teacherRegNum, sessionType, groupName;
    String fetchUrl = Constants.BASE_URL + "get_students_by_module.php";
    List<JSONObject> allStudents = new ArrayList<>();
    List<JSONObject> filteredStudents = new ArrayList<>();
    StudentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_student_list);

        studentsRecyclerView = findViewById(R.id.studentsRecyclerView);
        backArrowButton = findViewById(R.id.backArrowButton);
        searchEditText = findViewById(R.id.searchEditText);
        headerTitle = findViewById(R.id.headerTitle);

        moduleId = getIntent().getStringExtra("MODULE_ID");
        teacherRegNum = getIntent().getStringExtra("TEACHER_REG_NUM");
        sessionType = getIntent().getStringExtra("SESSION_TYPE");
        groupName = getIntent().getStringExtra("GROUP_NAME");

        if (headerTitle != null) {
            headerTitle.setText(groupName + " (" + sessionType + ")");
        }

        backArrowButton.setOnClickListener(v -> finish());
        studentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        fetchStudents();

        if (searchEditText != null) {
            searchEditText.addTextChangedListener(new TextWatcher() {
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filter(s.toString());
                }
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void fetchStudents() {
        StringRequest request = new StringRequest(Request.Method.POST, fetchUrl, response -> {
            try {
                JSONObject json = new JSONObject(response);
                if (json.getString("status").equals("success")) {
                    JSONArray arr = json.getJSONArray("data");
                    allStudents.clear();
                    filteredStudents.clear();

                    for (int i = 0; i < arr.length(); i++) {
                        allStudents.add(arr.getJSONObject(i));
                    }
                    filteredStudents.addAll(allStudents);

                    adapter = new StudentAdapter(TeacherStudentList.this, filteredStudents, moduleId, teacherRegNum, sessionType);
                    studentsRecyclerView.setAdapter(adapter);
                }
            } catch (Exception e) {
            }
        }, error -> {}) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("module_id", moduleId != null ? moduleId : "");
                params.put("group_name", groupName != null ? groupName : "");
                params.put("session_type", sessionType != null ? sessionType : "");
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private void filter(String text) {
        filteredStudents.clear();
        for (JSONObject student : allStudents) {
            String name = student.optString("full_name").toLowerCase();
            String id = student.optString("registration_number").toLowerCase();
            if (text.isEmpty() || name.contains(text.toLowerCase()) || id.contains(text.toLowerCase())) {
                filteredStudents.add(student);
            }
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
}