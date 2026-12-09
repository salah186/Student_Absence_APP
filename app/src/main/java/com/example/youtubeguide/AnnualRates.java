package com.example.youtubeguide;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class AnnualRates extends AppCompatActivity {

    ImageButton backArrowButton;
    LinearLayout buttonsContainer;
    String currentSemesterFromDB, regNum;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_annual_rates);

        regNum = getIntent().getStringExtra("REG_NUM");
        currentSemesterFromDB = getIntent().getStringExtra("CURRENT_SEMESTER");

        backArrowButton = findViewById(R.id.backArrowButton);
        buttonsContainer = findViewById(R.id.buttonsContainer);

        backArrowButton.setOnClickListener(v -> finish());

        generateSemesterButtons();
    }

    private void generateSemesterButtons() {
        int currentNum = Integer.parseInt(currentSemesterFromDB.replace("S", ""));

        for (int i = 1; i < currentNum; i++) {
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(65));
            cardParams.setMargins(0, 0, 0, dpToPx(12));
            card.setLayoutParams(cardParams);

            card.setRadius(dpToPx(12));
            card.setCardElevation(dpToPx(2));
            card.setCardBackgroundColor(Color.WHITE);
            card.setStrokeWidth(dpToPx(1));
            card.setStrokeColor(Color.parseColor("#F1F5F9"));

            card.setClickable(true);
            card.setFocusable(true);
            card.setRippleColor(ColorStateList.valueOf(Color.parseColor("#402563EB")));

            LinearLayout innerLayout = new LinearLayout(this);
            innerLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            innerLayout.setOrientation(LinearLayout.HORIZONTAL);
            innerLayout.setGravity(Gravity.CENTER_VERTICAL);
            innerLayout.setPadding(dpToPx(20), 0, dpToPx(20), 0);

            TextView title = new TextView(this);
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            title.setLayoutParams(textParams);
            title.setText("Semester " + i);
            title.setTextColor(Color.parseColor("#0F172A"));
            title.setTextSize(16);
            title.setTypeface(null, Typeface.BOLD);

            TextView arrow = new TextView(this);
            arrow.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            arrow.setText(">");
            arrow.setTextColor(Color.parseColor("#CBD5E1"));
            arrow.setTextSize(18);
            arrow.setTypeface(null, Typeface.BOLD);

            innerLayout.addView(title);
            innerLayout.addView(arrow);
            card.addView(innerLayout);

            int finalI = i;
            card.setOnClickListener(v -> {
                Intent intent = new Intent(AnnualRates.this, SemesterGrades.class);
                intent.putExtra("REG_NUM", regNum);
                intent.putExtra("SELECTED_SEMESTER", "S" + finalI);
                startActivity(intent);
            });

            buttonsContainer.addView(card);
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }
}