package com.example.youtubeguide;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class AdminDashboard extends AppCompatActivity {

    TextView adminWelcomeText;
    MaterialCardView manageAbsencesCard;
    ImageButton adminLogoutIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        adminWelcomeText = findViewById(R.id.adminWelcomeText);
        manageAbsencesCard = findViewById(R.id.manageAbsencesCard);
        adminLogoutIcon = findViewById(R.id.adminLogoutIcon);

        String fullName = getIntent().getStringExtra("ADMIN_NAME");
        if (fullName != null && !fullName.isEmpty()) {
            String[] parts = fullName.split(" ");
            String lastName = parts[parts.length - 1];
            adminWelcomeText.setText("Welcome " + lastName);
        } else {
            adminWelcomeText.setText("Welcome Admin");
        }

        adminLogoutIcon.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboard.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        manageAbsencesCard.setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboard.this, AdminManageAbsencesActivity.class));
        });
    }
}