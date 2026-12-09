package com.example.youtubeguide;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class AppealActivity extends AppCompatActivity {

    ImageButton backArrowButton;
    TextView moduleNameDisplay, fileNameDisplay;
    Spinner reasonSpinner;
    EditText detailsInput;
    Button submitAppealBtn, attachFileBtn;

    String regNum, moduleName;
    String encodedFileBase64 = "";
    String selectedFileName = "";
    String url = Constants.BASE_URL + "submit_appeal.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appeal);

        backArrowButton = findViewById(R.id.backArrowButton);
        moduleNameDisplay = findViewById(R.id.moduleNameDisplay);
        fileNameDisplay = findViewById(R.id.fileNameDisplay);
        reasonSpinner = findViewById(R.id.reasonSpinner);
        detailsInput = findViewById(R.id.detailsInput);
        submitAppealBtn = findViewById(R.id.submitAppealBtn);
        attachFileBtn = findViewById(R.id.attachFileBtn);

        moduleName = getIntent().getStringExtra("MODULE_NAME");
        regNum = getIntent().getStringExtra("REG_NUM");

        if (moduleName != null) {
            moduleNameDisplay.setText(moduleName);
        }

        backArrowButton.setOnClickListener(v -> finish());

        String[] reasons = {"mistake in counting", "my absence was justified", "other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, reasons);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        reasonSpinner.setAdapter(adapter);

        attachFileBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            String[] mimetypes = {"image/*", "application/pdf"};
            intent.putExtra(Intent.EXTRA_MIME_TYPES, mimetypes);
            filePickerLauncher.launch(intent);
        });

        submitAppealBtn.setOnClickListener(v -> {
            submitAppealBtn.setEnabled(false);
            submitAppealBtn.setText("Sending...");

            String selectedReason = reasonSpinner.getSelectedItem().toString();
            String detailsText = detailsInput.getText().toString().trim();

            if (detailsText.isEmpty()) {
                detailsText = "No additional details provided.";
            }

            final String finalDetails = detailsText;

            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, response -> {
                try {
                    String cleanResponse = response;
                    if (response.contains("{") && response.contains("}")) {
                        cleanResponse = response.substring(response.indexOf("{"), response.lastIndexOf("}") + 1);
                    }

                    JSONObject jsonObject = new JSONObject(cleanResponse);
                    if(jsonObject.getString("status").equals("success")) {
                        Toast.makeText(AppealActivity.this, "Appeal Submitted Successfully!", Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        Toast.makeText(AppealActivity.this, "Warning: " + jsonObject.getString("message"), Toast.LENGTH_LONG).show();
                        resetButton();
                    }
                } catch (Exception e) {
                    Toast.makeText(AppealActivity.this, "Server Error", Toast.LENGTH_LONG).show();
                    resetButton();
                }
            }, error -> {
                String errorMsg = "Please check your internet connection.";
                if (error instanceof TimeoutError) errorMsg = "Connection timed out. Try again.";
                Toast.makeText(AppealActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                resetButton();
            }){
                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put("registration_number", regNum != null ? regNum : "Unknown");
                    params.put("module_name", moduleName != null ? moduleName : "Unknown");
                    params.put("reason", selectedReason);
                    params.put("details", finalDetails);
                    params.put("file_data", encodedFileBase64);
                    params.put("file_name", selectedFileName);
                    return params;
                }
            };
            Volley.newRequestQueue(this).add(stringRequest);
        });
    }

    private final ActivityResultLauncher<Intent> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri fileUri = result.getData().getData();
                    try {
                        Cursor returnCursor = getContentResolver().query(fileUri, null, null, null, null);
                        if (returnCursor != null) {
                            int nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                            returnCursor.moveToFirst();
                            selectedFileName = returnCursor.getString(nameIndex);
                            fileNameDisplay.setText(selectedFileName);
                            returnCursor.close();
                        }

                        InputStream inputStream = getContentResolver().openInputStream(fileUri);
                        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
                        int bufferSize = 1024;
                        byte[] buffer = new byte[bufferSize];
                        int len;
                        while ((len = inputStream.read(buffer)) != -1) {
                            byteBuffer.write(buffer, 0, len);
                        }
                        byte[] fileBytes = byteBuffer.toByteArray();
                        encodedFileBase64 = Base64.encodeToString(fileBytes, Base64.DEFAULT);
                        inputStream.close();

                    } catch (Exception e) {
                        Toast.makeText(this, "Failed to load file", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    private void resetButton() {
        submitAppealBtn.setEnabled(true);
        submitAppealBtn.setText("Submit Appeal");
    }
}