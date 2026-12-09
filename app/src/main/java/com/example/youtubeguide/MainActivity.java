package com.example.youtubeguide;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import org.json.*;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    EditText username, password;
    Button loginButton;
    String url = Constants.BASE_URL + "login.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        username = findViewById(R.id.username);
        password = findViewById(R.id.password);
        loginButton = findViewById(R.id.loginButton);

        loginButton.setOnClickListener(v -> {
            final String reg_num = username.getText().toString().trim();
            final String pass = password.getText().toString().trim();

            if (reg_num.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, response -> {
                try {
                    JSONObject jsonObject = new JSONObject(response);

                    if(jsonObject.optString("status").equals("success")) {
                        String userType = jsonObject.optString("user_type");

                        if (userType.equals("admin")) {
                            Intent intent = new Intent(MainActivity.this, AdminDashboard.class);
                            intent.putExtra("ADMIN_NAME", jsonObject.optString("name"));
                            startActivity(intent);
                            finish();
                        }
                        else if (userType.equals("teacher")) {
                            Intent intent = new Intent(MainActivity.this, TeacherDashboard.class);
                            intent.putExtra("TEACHER_NAME", jsonObject.optString("name"));
                            intent.putExtra("REG_NUM", reg_num);
                            intent.putExtra("MODULE_ID", jsonObject.optString("module_id"));

                            intent.putExtra("MODULE_NAME", jsonObject.optString("module_name"));

                            startActivity(intent);
                            finish();
                        }
                        else {
                            Intent intent = new Intent(MainActivity.this, DashBoard.class);
                            intent.putExtra("STUDENT_NAME", jsonObject.optString("name", "Unknown"));
                            intent.putExtra("REG_NUM", reg_num);
                            intent.putExtra("CURRENT_SEMESTER", jsonObject.optString("current_semester", "S1"));
                            intent.putExtra("OVERALL_STATUS", jsonObject.optString("overall_status", "Safe"));
                            intent.putExtra("TOTAL_SEMESTERS", jsonObject.optInt("total_semesters", 6));
                            intent.putExtra("SPECIALTY", jsonObject.optString("specialty", "N/A"));
                            intent.putExtra("LEVEL", jsonObject.optString("level", "L3"));
                            intent.putExtra("BAC_GRADE", jsonObject.optString("bac_grade", "0.00"));
                            intent.putExtra("OVERALL_GPA", jsonObject.optString("overall_gpa", "0.00"));
                            intent.putExtra("RESIDENCY", jsonObject.optString("residency", "N/A"));
                            startActivity(intent);
                            finish();
                        }

                    } else {
                        Toast.makeText(this, jsonObject.optString("message"), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    android.util.Log.e("SERVER_ERROR", "Exception Error: " + e.getMessage());
                    android.util.Log.e("SERVER_ERROR", "Response was: " + response);
                    Toast.makeText(this, "System Error: Please try again", Toast.LENGTH_SHORT).show();
                }
            }, error -> Toast.makeText(this, "Connection Error: Check Internet or IP", Toast.LENGTH_SHORT).show()){
                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put("registration_number", reg_num);
                    params.put("password", pass);
                    return params;
                }
            };

            stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                    10000,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

            Volley.newRequestQueue(this).add(stringRequest);
        });
    }
}