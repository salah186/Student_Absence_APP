package com.example.youtubeguide;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private Context context;
    private List<JSONObject> studentList;
    private String moduleId, teacherRegNum, sessionType;
    private String markAbsenceUrl = Constants.BASE_URL + "mark_absence.php";
    private String removeAbsenceUrl = Constants.BASE_URL + "remove_absence.php";

    public StudentAdapter(Context context, List<JSONObject> studentList, String moduleId, String teacherRegNum, String sessionType) {
        this.context = context;
        this.studentList = studentList;
        this.moduleId = moduleId;
        this.teacherRegNum = teacherRegNum;
        this.sessionType = sessionType;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.student_item_teacher, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        JSONObject student = studentList.get(position);

        String name = student.optString("full_name", "Unknown");
        String regNum = student.optString("registration_number", "N/A");
        String group = student.optString("student_group", "Group");
        int originalTd = student.optInt("td_absences", 0);
        int originalTp = student.optInt("tp_absences", 0);
        boolean isAbsentToday = student.optBoolean("is_absent_today", false);

        holder.studentNameText.setText(name);
        holder.regNumText.setText("ID: " + regNum);
        holder.studentGroupText.setText(group);
        holder.tdCount.setText(String.valueOf(originalTd));
        holder.tpCount.setText(String.valueOf(originalTp));

        if (sessionType.equalsIgnoreCase("TD")) {
            holder.tpLayout.setVisibility(View.GONE);
            holder.centerDivider.setVisibility(View.GONE);

            if (isAbsentToday) {
                setupUndoStateTd(holder, regNum, originalTd);
            } else {
                setupAddStateTd(holder, regNum, originalTd);
            }

            holder.tdUndoBtn.setOnClickListener(v -> {
                holder.addTdBtn.setVisibility(View.VISIBLE);
                holder.tdActionLayout.setVisibility(View.GONE);
                holder.tdCount.setText(String.valueOf(originalTd));
            });

            holder.tdConfirmBtn.setOnClickListener(v -> {
                holder.tdConfirmBtn.setText("Saving...");
                holder.tdConfirmBtn.setEnabled(false);
                saveAbsence(regNum, "TD", holder.tdActionLayout, holder.addTdBtn, holder.tdConfirmBtn, holder.tdCount, Integer.parseInt(holder.tdCount.getText().toString()) - 1, holder);
            });

            holder.tdCancelRemoveBtn.setOnClickListener(v -> {
                holder.addTdBtn.setVisibility(View.VISIBLE);
                holder.tdRemoveActionLayout.setVisibility(View.GONE);
            });

            holder.tdConfirmRemoveBtn.setOnClickListener(v -> {
                holder.tdConfirmRemoveBtn.setText("Wait...");
                holder.tdConfirmRemoveBtn.setEnabled(false);
                removeAbsence(regNum, "TD", holder.tdRemoveActionLayout, holder.addTdBtn, holder.tdConfirmRemoveBtn, holder.tdCount, Integer.parseInt(holder.tdCount.getText().toString()), holder);
            });

        } else if (sessionType.equalsIgnoreCase("TP")) {
            holder.tdLayout.setVisibility(View.GONE);
            holder.centerDivider.setVisibility(View.GONE);

            if (isAbsentToday) {
                setupUndoStateTp(holder, regNum, originalTp);
            } else {
                setupAddStateTp(holder, regNum, originalTp);
            }

            holder.tpUndoBtn.setOnClickListener(v -> {
                holder.addTpBtn.setVisibility(View.VISIBLE);
                holder.tpActionLayout.setVisibility(View.GONE);
                holder.tpCount.setText(String.valueOf(originalTp));
            });

            holder.tpConfirmBtn.setOnClickListener(v -> {
                holder.tpConfirmBtn.setText("Saving...");
                holder.tpConfirmBtn.setEnabled(false);
                saveAbsence(regNum, "TP", holder.tpActionLayout, holder.addTpBtn, holder.tpConfirmBtn, holder.tpCount, Integer.parseInt(holder.tpCount.getText().toString()) - 1, holder);
            });

            holder.tpCancelRemoveBtn.setOnClickListener(v -> {
                holder.addTpBtn.setVisibility(View.VISIBLE);
                holder.tpRemoveActionLayout.setVisibility(View.GONE);
            });

            holder.tpConfirmRemoveBtn.setOnClickListener(v -> {
                holder.tpConfirmRemoveBtn.setText("Wait...");
                holder.tpConfirmRemoveBtn.setEnabled(false);
                removeAbsence(regNum, "TP", holder.tpRemoveActionLayout, holder.addTpBtn, holder.tpConfirmRemoveBtn, holder.tpCount, Integer.parseInt(holder.tpCount.getText().toString()), holder);
            });
        }
    }

    private void setupAddStateTd(StudentViewHolder holder, String regNum, int count) {
        holder.addTdBtn.setText("+ TD");
        holder.addTdBtn.setTextColor(Color.parseColor("#2563EB"));
        holder.addTdBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#EFF6FF")));
        holder.addTdBtn.setOnClickListener(v -> {
            holder.addTdBtn.setVisibility(View.GONE);
            holder.tdActionLayout.setVisibility(View.VISIBLE);
            holder.tdCount.setText(String.valueOf(count + 1));
        });
    }

    private void setupUndoStateTd(StudentViewHolder holder, String regNum, int count) {
        holder.addTdBtn.setText("Undo Absence");
        holder.addTdBtn.setTextColor(Color.parseColor("#E53935"));
        holder.addTdBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
        holder.addTdBtn.setOnClickListener(v -> {
            holder.addTdBtn.setVisibility(View.GONE);
            holder.tdRemoveActionLayout.setVisibility(View.VISIBLE);
        });
    }

    private void setupAddStateTp(StudentViewHolder holder, String regNum, int count) {
        holder.addTpBtn.setText("+ TP");
        holder.addTpBtn.setTextColor(Color.parseColor("#2563EB"));
        holder.addTpBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#EFF6FF")));
        holder.addTpBtn.setOnClickListener(v -> {
            holder.addTpBtn.setVisibility(View.GONE);
            holder.tpActionLayout.setVisibility(View.VISIBLE);
            holder.tpCount.setText(String.valueOf(count + 1));
        });
    }

    private void setupUndoStateTp(StudentViewHolder holder, String regNum, int count) {
        holder.addTpBtn.setText("Undo Absence");
        holder.addTpBtn.setTextColor(Color.parseColor("#E53935"));
        holder.addTpBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
        holder.addTpBtn.setOnClickListener(v -> {
            holder.addTpBtn.setVisibility(View.GONE);
            holder.tpRemoveActionLayout.setVisibility(View.VISIBLE);
        });
    }

    private void saveAbsence(String studentReg, String session, LinearLayout actionLayout, MaterialButton addBtn, MaterialButton confirmBtn, TextView countText, int originalCount, StudentViewHolder holder) {
        StringRequest request = new StringRequest(Request.Method.POST, markAbsenceUrl, response -> {
            confirmBtn.setText("Save");
            confirmBtn.setEnabled(true);
            try {
                JSONObject json = new JSONObject(response);
                if (json.getString("status").equals("success")) {
                    actionLayout.setVisibility(View.GONE);
                    addBtn.setVisibility(View.VISIBLE);
                    if (session.equals("TD")) {
                        setupUndoStateTd(holder, studentReg, originalCount + 1);
                    } else {
                        setupUndoStateTp(holder, studentReg, originalCount + 1);
                    }
                } else {
                    actionLayout.setVisibility(View.GONE);
                    addBtn.setVisibility(View.VISIBLE);
                    countText.setText(String.valueOf(originalCount));
                }
            } catch (Exception e) {
            }
        }, error -> {
            confirmBtn.setText("Save");
            confirmBtn.setEnabled(true);
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("student_reg", studentReg);
                params.put("module_id", moduleId);
                params.put("teacher_reg", teacherRegNum);
                params.put("session_type", session);
                return params;
            }
        };
        Volley.newRequestQueue(context).add(request);
    }

    private void removeAbsence(String studentReg, String session, LinearLayout removeActionLayout, MaterialButton addBtn, MaterialButton confirmRemoveBtn, TextView countText, int currentCount, StudentViewHolder holder) {
        StringRequest request = new StringRequest(Request.Method.POST, removeAbsenceUrl, response -> {
            confirmRemoveBtn.setText("Confirm");
            confirmRemoveBtn.setEnabled(true);
            try {
                JSONObject json = new JSONObject(response);
                if (json.getString("status").equals("success")) {
                    removeActionLayout.setVisibility(View.GONE);
                    addBtn.setVisibility(View.VISIBLE);
                    int newCount = Math.max(0, currentCount - 1);
                    countText.setText(String.valueOf(newCount));
                    if (session.equals("TD")) {
                        setupAddStateTd(holder, studentReg, newCount);
                    } else {
                        setupAddStateTp(holder, studentReg, newCount);
                    }
                }
            } catch (Exception e) {
            }
        }, error -> {
            confirmRemoveBtn.setText("Confirm");
            confirmRemoveBtn.setEnabled(true);
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("student_reg", studentReg);
                params.put("module_id", moduleId);
                params.put("session_type", session);
                return params;
            }
        };
        Volley.newRequestQueue(context).add(request);
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView studentNameText, regNumText, studentGroupText, tdCount, tpCount;
        MaterialButton addTdBtn, tdUndoBtn, tdConfirmBtn, tdCancelRemoveBtn, tdConfirmRemoveBtn;
        MaterialButton addTpBtn, tpUndoBtn, tpConfirmBtn, tpCancelRemoveBtn, tpConfirmRemoveBtn;
        LinearLayout tdLayout, tpLayout, tdActionLayout, tpActionLayout, tdRemoveActionLayout, tpRemoveActionLayout;
        View centerDivider;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            studentNameText = itemView.findViewById(R.id.studentNameText);
            regNumText = itemView.findViewById(R.id.regNumText);
            studentGroupText = itemView.findViewById(R.id.studentGroupText);
            tdCount = itemView.findViewById(R.id.tdCount);
            addTdBtn = itemView.findViewById(R.id.addTdBtn);
            tdUndoBtn = itemView.findViewById(R.id.tdUndoBtn);
            tdConfirmBtn = itemView.findViewById(R.id.tdConfirmBtn);
            tdCancelRemoveBtn = itemView.findViewById(R.id.tdCancelRemoveBtn);
            tdConfirmRemoveBtn = itemView.findViewById(R.id.tdConfirmRemoveBtn);
            tdLayout = itemView.findViewById(R.id.tdLayout);
            tdActionLayout = itemView.findViewById(R.id.tdActionLayout);
            tdRemoveActionLayout = itemView.findViewById(R.id.tdRemoveActionLayout);
            tpCount = itemView.findViewById(R.id.tpCount);
            addTpBtn = itemView.findViewById(R.id.addTpBtn);
            tpUndoBtn = itemView.findViewById(R.id.tpUndoBtn);
            tpConfirmBtn = itemView.findViewById(R.id.tpConfirmBtn);
            tpCancelRemoveBtn = itemView.findViewById(R.id.tpCancelRemoveBtn);
            tpConfirmRemoveBtn = itemView.findViewById(R.id.tpConfirmRemoveBtn);
            tpLayout = itemView.findViewById(R.id.tpLayout);
            tpActionLayout = itemView.findViewById(R.id.tpActionLayout);
            tpRemoveActionLayout = itemView.findViewById(R.id.tpRemoveActionLayout);
            centerDivider = itemView.findViewById(R.id.centerDivider);
        }
    }
}