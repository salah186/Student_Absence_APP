package com.example.youtubeguide;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminAbsenceAdapter extends RecyclerView.Adapter<AdminAbsenceAdapter.AdminViewHolder> {

    private List<JSONObject> studentList;
    private Context context;
    private String moduleId;
    private String updateUrl = Constants.BASE_URL + "absence_api/update_admin_absence.php";

    public AdminAbsenceAdapter(Context context, List<JSONObject> studentList, String moduleId) {
        this.context = context;
        this.studentList = studentList;
        this.moduleId = moduleId;
    }

    @NonNull
    @Override
    public AdminViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_student, parent, false);
        return new AdminViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminViewHolder holder, int position) {
        JSONObject student = studentList.get(position);

        String name = student.optString("full_name", "Unknown");
        String regNum = student.optString("registration_number", "N/A");

        final int[] originalTd = {student.optInt("td_absences", 0)};
        final int[] originalTp = {student.optInt("tp_absences", 0)};

        int[] currentTd = {student.optInt("current_td", originalTd[0])};
        int[] currentTp = {student.optInt("current_tp", originalTp[0])};

        holder.studentNameText.setText(name);
        holder.regNumText.setText(regNum);
        holder.tvTdCount.setText(String.valueOf(currentTd[0]));
        holder.tvTpCount.setText(String.valueOf(currentTp[0]));

        holder.btnAddTd.setOnClickListener(v -> {
            currentTd[0]++;
            holder.tvTdCount.setText(String.valueOf(currentTd[0]));
            updateStudentJson(student, "current_td", currentTd[0]);
        });

        holder.btnMinusTd.setOnClickListener(v -> {
            if (currentTd[0] > 0) {
                currentTd[0]--;
                holder.tvTdCount.setText(String.valueOf(currentTd[0]));
                updateStudentJson(student, "current_td", currentTd[0]);
            }
        });

        holder.btnAddTp.setOnClickListener(v -> {
            currentTp[0]++;
            holder.tvTpCount.setText(String.valueOf(currentTp[0]));
            updateStudentJson(student, "current_tp", currentTp[0]);
        });

        holder.btnMinusTp.setOnClickListener(v -> {
            if (currentTp[0] > 0) {
                currentTp[0]--;
                holder.tvTpCount.setText(String.valueOf(currentTp[0]));
                updateStudentJson(student, "current_tp", currentTp[0]);
            }
        });

        holder.btnReset.setOnClickListener(v -> {
            currentTd[0] = originalTd[0];
            currentTp[0] = originalTp[0];
            holder.tvTdCount.setText(String.valueOf(currentTd[0]));
            holder.tvTpCount.setText(String.valueOf(currentTp[0]));
            updateStudentJson(student, "current_td", currentTd[0]);
            updateStudentJson(student, "current_tp", currentTp[0]);
        });

        holder.btnConfirm.setOnClickListener(v -> {
            holder.btnConfirm.setEnabled(false);
            holder.btnConfirm.setText("Saving...");

            StringRequest request = new StringRequest(Request.Method.POST, updateUrl, response -> {
                holder.btnConfirm.setEnabled(true);
                holder.btnConfirm.setText("Confirm");
                try {
                    JSONObject json = new JSONObject(response);
                    if (json.getString("status").equals("success")) {
                        originalTd[0] = currentTd[0];
                        originalTp[0] = currentTp[0];
                        updateStudentJson(student, "td_absences", currentTd[0]);
                        updateStudentJson(student, "tp_absences", currentTp[0]);
                        Toast.makeText(context, "Saved successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, json.optString("message"), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    Toast.makeText(context, "Data error", Toast.LENGTH_SHORT).show();
                }
            }, error -> {
                holder.btnConfirm.setEnabled(true);
                holder.btnConfirm.setText("Confirm");
                Toast.makeText(context, "Network error", Toast.LENGTH_SHORT).show();
            }) {
                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put("registration_number", regNum);
                    params.put("module_id", moduleId); // 🔴 هنا استخدمنا المادة الحقيقية المختارة بدلا من "1"
                    params.put("td_absences", String.valueOf(currentTd[0]));
                    params.put("tp_absences", String.valueOf(currentTp[0]));
                    return params;
                }
            };
            Volley.newRequestQueue(context).add(request);
        });
    }

    private void updateStudentJson(JSONObject student, String key, int value) {
        try {
            student.put(key, value);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public static class AdminViewHolder extends RecyclerView.ViewHolder {
        TextView studentNameText, regNumText, tvTdCount, tvTpCount, btnReset;
        Button btnConfirm;
        com.google.android.material.card.MaterialCardView btnAddTd, btnMinusTd, btnAddTp, btnMinusTp;

        public AdminViewHolder(@NonNull View itemView) {
            super(itemView);
            studentNameText = itemView.findViewById(R.id.studentNameText);
            regNumText = itemView.findViewById(R.id.regNumText);
            tvTdCount = itemView.findViewById(R.id.tvTdCount);
            tvTpCount = itemView.findViewById(R.id.tvTpCount);
            btnAddTd = itemView.findViewById(R.id.btnAddTd);
            btnMinusTd = itemView.findViewById(R.id.btnMinusTd);
            btnAddTp = itemView.findViewById(R.id.btnAddTp);
            btnMinusTp = itemView.findViewById(R.id.btnMinusTp);
            btnReset = itemView.findViewById(R.id.btnReset);
            btnConfirm = itemView.findViewById(R.id.btnConfirm);
        }
    }
}