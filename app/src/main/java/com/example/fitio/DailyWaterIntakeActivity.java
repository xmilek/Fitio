package com.example.fitio;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class DailyWaterIntakeActivity extends AppCompatActivity {

    // Views
    private SeekBar seekBar;
    private TextView seekBarValueText;
    private TextView waterWeightNumberDecimal;
    private Switch heatSwitch;
    private TextView waterOutputTextView;
    private Button waterCalculateBtn;

    // Labels for SeekBar progress
    private final String[] labels = {"None", "Low", "Medium", "High"};

    // Extra water per SeekBar progress (None, Low, Medium, High)
    private final double[] progressWaterExtra = {0.0, 0.25, 0.5, 0.75};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Standard setup
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_daily_water_intake);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        seekBar = findViewById(R.id.seekBar);
        seekBarValueText = findViewById(R.id.seekBarValueText);
        waterWeightNumberDecimal = findViewById(R.id.waterWeightNumberDecimal);
        heatSwitch = findViewById(R.id.heatSwitch);
        waterOutputTextView = findViewById(R.id.waterOutputTextView);
        waterCalculateBtn = findViewById(R.id.waterCalculateBtn);

        setupSeekBar();

        // Button click listener to calculate water intake
        waterCalculateBtn.setOnClickListener(v -> {
            double recommendedWaterIntake = calculateWaterIntake();
            if (recommendedWaterIntake == 0) {
                waterOutputTextView.setVisibility(View.GONE);
            } else {
                waterOutputTextView.setVisibility(View.VISIBLE);
                String formatted = String.format(Locale.US, "%.2f", recommendedWaterIntake);
                waterOutputTextView.setText(formatted + " liters");
            }
        });
    }

    /**
     * Configure the SeekBar with labels and max value
     */
    private void setupSeekBar() {
        // Calculate the number of steps based on the number of labels
        seekBar.setMax(labels.length - 1);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                seekBarValueText.setText(labels[progress]);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    /**
     * Calculate recommended daily water intake based on weight, activity, and heat
     */
    private double calculateWaterIntake() {
        String weightInput = waterWeightNumberDecimal.getText().toString().trim();

        if (weightInput.isEmpty()) {
            Toast.makeText(this, "Weight field is empty", Toast.LENGTH_LONG).show();
            return 0;
        }

        double weight = Double.parseDouble(weightInput);
        double recommendedWaterIntake = weight * 0.033; // Base water intake

        // Add extra water based on SeekBar progress
        int progress = seekBar.getProgress();
        if (progress >= 0 && progress < progressWaterExtra.length) {
            recommendedWaterIntake += progressWaterExtra[progress];
        }

        // Add extra water if heat switch is on
        if (heatSwitch.isChecked()) {
            recommendedWaterIntake += 0.25;
        }

        // Return capped maximum water intake
        return Math.min(recommendedWaterIntake, 3.75);
    }
}