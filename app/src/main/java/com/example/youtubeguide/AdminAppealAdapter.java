// This adapter maps the Appeal data to the UI and handles Accept/Reject interactions via Volley.
package com.example.youtubeguide;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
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

public class AdminAppealAdapter extends RecyclerView.Adapter<AdminAppealAdapter.AppealViewHolder> {

    private Context context;
    private List<JSONObject> appealList;
    private Runnable onUpdateSuccess;
    String updateUrl = Constants.BASE_URL + "update_appeal_status.php";

    public AdminAppealAdapter(Context context, List<JSONObject> appealList, Runnable onUpdateSuccess) {
        this.context = context;
        this.appealList = appealList;
        this.onUpdateSuccess = onUpdateSuccess;
    }

    @NonNull
    @Override
    public AppealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_appeal, parent, false);
        return new AppealViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppealViewHolder holder, int position) {
        JSONObject appeal = appealList.get(position);

        String appealId = appeal.optString("appeal_id", "");
        String name = appeal.optString("full_name", "Unknown");
        String regNum = appeal.optString("registration_number", "N/A");
        String module = appeal.optString("module_name", "Module");
        String reason = appeal.optString("reason", "Reason");
        String details = appeal.optString("details", "No details");
        String status = appeal.optString("status", "Pending");

        String attachmentUrl = appeal.optString("attachment_path", "");

        holder.appealStudentName.setText(name);
        holder.appealRegNum.setText(regNum);
        holder.appealModuleName.setText(module.toUpperCase());
        holder.appealReasonTitle.setText("Reason: " + reason);
        holder.appealDetailsText.setText(details);

        if (!attachmentUrl.isEmpty() && !attachmentUrl.equals("null")) {
            holder.btnViewAttachment.setVisibility(View.VISIBLE);
            holder.btnViewAttachment.setOnClickListener(v -> {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(attachmentUrl));
                context.startActivity(browserIntent);
            });
        } else {
            holder.btnViewAttachment.setVisibility(View.GONE);
        }

        if (status.equalsIgnoreCase("Pending")) {
            holder.appealActionButtons.setVisibility(View.VISIBLE);
        } else {
            holder.appealActionButtons.setVisibility(View.GONE);
        }

        holder.btnAcceptAppeal.setOnClickListener(v -> updateStatus(appealId, "Resolved"));
        holder.btnRejectAppeal.setOnClickListener(v -> updateStatus(appealId, "Rejected"));
    }

    private void updateStatus(String appealId, String newStatus) {
        StringRequest request = new StringRequest(Request.Method.POST, updateUrl, response -> {
            try {
                JSONObject json = new JSONObject(response);
                if (json.getString("status").equals("success")) {
                    Toast.makeText(context, "Appeal marked as " + newStatus, Toast.LENGTH_SHORT).show();
                    if (onUpdateSuccess != null) onUpdateSuccess.run(); // تحديث الواجهة فوراً
                } else {
                    Toast.makeText(context, "Error updating status", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(context, "System Error", Toast.LENGTH_SHORT).show();
            }
        }, error -> Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("appeal_id", appealId);
                params.put("status", newStatus);
                return params;
            }
        };
        Volley.newRequestQueue(context).add(request);
    }

    @Override
    public int getItemCount() {
        return appealList.size();
    }

    public static class AppealViewHolder extends RecyclerView.ViewHolder {
        TextView appealStudentName, appealRegNum, appealModuleName, appealReasonTitle, appealDetailsText;
        LinearLayout appealActionButtons;
        MaterialButton btnRejectAppeal, btnAcceptAppeal, btnViewAttachment;

        public AppealViewHolder(@NonNull View itemView) {
            super(itemView);
            appealStudentName = itemView.findViewById(R.id.appealStudentName);
            appealRegNum = itemView.findViewById(R.id.appealRegNum);
            appealModuleName = itemView.findViewById(R.id.appealModuleName);
            appealReasonTitle = itemView.findViewById(R.id.appealReasonTitle);
            appealDetailsText = itemView.findViewById(R.id.appealDetailsText);
            appealActionButtons = itemView.findViewById(R.id.appealActionButtons);
            btnRejectAppeal = itemView.findViewById(R.id.btnRejectAppeal);
            btnAcceptAppeal = itemView.findViewById(R.id.btnAcceptAppeal);

            btnViewAttachment = itemView.findViewById(R.id.btnViewAttachment);
        }
    }
}