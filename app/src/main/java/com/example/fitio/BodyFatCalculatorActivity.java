package com.example.fitio;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.chip.ChipGroup;

import java.util.Locale;

public class BodyFatCalculatorActivity extends AppCompatActivity {

    // Views
    private ChipGroup chipSex;
    private TextView fatPercentageTextView;
    private TextView fatMessageTextView;

    private TextView heightTextDecimal;
    private TextView waistCircTextDecimal;
    private TextView neckCircTextDecimal;
    private TextView hipCircTextDecimal;
    private TextView hipTitleTextView;

    private Button fatCalculateBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Standard setup
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_body_fat_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        chipSex = findViewById(R.id.chipSex);
        hipTitleTextView = findViewById(R.id.hipTitleTextView);
        hipCircTextDecimal = findViewById(R.id.hipCircTextDecimal);

        fatPercentageTextView = findViewById(R.id.fatPercentageTextView);
        fatMessageTextView = findViewById(R.id.fatMessageTextView);

        heightTextDecimal = findViewById(R.id.heightTextDecimal);
        waistCircTextDecimal = findViewById(R.id.waistCircTextDecimal);
        neckCircTextDecimal = findViewById(R.id.neckCircTextDecimal);

        fatCalculateBtn = findViewById(R.id.fatCalculateBtn);

        // Show/hide hip fields based on sex selection
        chipSex.setOnCheckedChangeListener((group, checkedId) -> {
            boolean isFemale = checkedId == R.id.chipFemale;
            hipTitleTextView.setVisibility(isFemale ? View.VISIBLE : View.GONE);
            hipCircTextDecimal.setVisibility(isFemale ? View.VISIBLE : View.GONE);
        });

        // Button click listener
        fatCalculateBtn.setOnClickListener(v -> handleCalculateBodyFat());
    }

    /**
     * Handles all the body fat calculations and input checking
     */
    private void handleCalculateBodyFat() {
        int checkedId = chipSex.getCheckedChipId();

        if (checkedId != R.id.chipMale && checkedId != R.id.chipFemale) {
            Toast.makeText(this, "Select your sex", Toast.LENGTH_LONG).show();
            hideResults();
            return;
        }

        boolean isMale = checkedId == R.id.chipMale;

        // Calculating percentage depending on sex
        double bodyFatPercentage = calculateBodyFat(isMale);

        if (bodyFatPercentage == 0) {
            hideResults();
        } else {
            //Displaying formatted results
            fatPercentageTextView.setText(String.format(Locale.US, "%.1f%%", bodyFatPercentage));
            setBodyFatMessage(bodyFatPercentage, isMale);
            fatPercentageTextView.setVisibility(View.VISIBLE);
            fatMessageTextView.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Hide output TextViews
     */
    private void hideResults() {
        fatPercentageTextView.setVisibility(View.GONE);
        fatMessageTextView.setVisibility(View.GONE);
    }

    /**
     * Sets body fat message based on ranges
     */
    private void setBodyFatMessage(double percentage, boolean isMale) {
        String message;

        if (isMale) {
            if (percentage < 6) message = "Too low";
            else if (percentage <= 13) message = "Sport";
            else if (percentage <= 17) message = "Good";
            else if (percentage <= 24) message = "Average";
            else message = "High";
        } else {
            if (percentage < 14) message = "Too low";
            else if (percentage <= 20) message = "Sport";
            else if (percentage <= 24) message = "Good";
            else if (percentage <= 31) message = "Average";
            else message = "High";
        }

        fatMessageTextView.setText(message);
    }

    /**
     * Calculates body fat based on input fields
     */
    private double calculateBodyFat(boolean isMale) {
        Double heightCm = parseInput(heightTextDecimal, "Height field is empty");
        if (heightCm == null) return 0.0;

        Double waistCm = parseInput(waistCircTextDecimal, "Waist circumference field is empty");
        if (waistCm == null) return 0.0;

        Double neckCm = parseInput(neckCircTextDecimal, "Neck circumference field is empty");
        if (neckCm == null) return 0.0;

        if (isMale) {
            return 86.010 * Math.log10(waistCm - neckCm)
                    - 70.041 * Math.log10(heightCm)
                    + 36.76;
        } else {
            Double hipCm = parseInput(hipCircTextDecimal, "Hip circumference field is empty");
            if (hipCm == null) return 0.0;

            return 163.205 * Math.log10(waistCm + hipCm - neckCm)
                    - 97.684 * Math.log10(heightCm)
                    - 78.387;
        }
    }

    /**
     * Helper method to parse double input and show Toast if empty
     */
    private Double parseInput(TextView textView, String emptyMessage) {
        String input = textView.getText().toString().trim();
        if (input.isEmpty()) {
            Toast.makeText(this, emptyMessage, Toast.LENGTH_LONG).show();
            return null;
        }
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number: " + input, Toast.LENGTH_LONG).show();
            return null;
        }
    }
}
