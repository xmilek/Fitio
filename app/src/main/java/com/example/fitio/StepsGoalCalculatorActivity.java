package com.example.fitio;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.chip.ChipGroup;

public class StepsGoalCalculatorActivity extends AppCompatActivity {

    // Modifiers to adjust base steps based on user input
    private int ageModifier = 0;
    private int activityModifier = 0;
    private final int baseStepsValue = 8000;

    // Views
    private TextView stepTextView;
    private ChipGroup chipGroupAge;
    private ChipGroup chipGroupActivity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Standard setup
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this); // Enable edge-to-edge layout
        setContentView(R.layout.activity_steps_goal_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        stepTextView = findViewById(R.id.stepTextView);
        chipGroupAge = findViewById(R.id.chipGroupAge);
        chipGroupActivity = findViewById(R.id.chipGroupActivity);

        // Initialize total steps display
        updateTotal();

        // Age selection listener
        chipGroupAge.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipUnder30) {
                ageModifier = 1000;
            } else if (checkedId == R.id.chip30to50) {
                ageModifier = 0;
            } else if (checkedId == R.id.chip50Plus) {
                ageModifier = -1000;
            } else {
                ageModifier = 0;
            }
            updateTotal();
        });

        // Activity selection listener
        chipGroupActivity.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipLow) {
                activityModifier = -1000;
            } else if (checkedId == R.id.chipMedium) {
                activityModifier = 0;
            } else if (checkedId == R.id.chipHigh) {
                activityModifier = 2000;
            } else {
                activityModifier = 0;
            }
            updateTotal();
        });
    }

    /**
     * Update the total steps based on base value and modifiers
     */
    private void updateTotal() {
        int total = baseStepsValue + ageModifier + activityModifier;

        // Display formatted steps
        stepTextView.setText(total + " Steps");
    }
}