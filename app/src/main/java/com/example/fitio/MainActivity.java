package com.example.fitio;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private TextView quoteView;
    private Button bodyFatCalculatorBtn;
    private Button dailyWaterIntakeBtn;
    private Button stepsGoalCalculatorBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Standard setup
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        quoteView = findViewById(R.id.quoteView);
        bodyFatCalculatorBtn = findViewById(R.id.bodyFatCalculatorBtn);
        dailyWaterIntakeBtn = findViewById(R.id.dailyWaterIntakeBtn);
        stepsGoalCalculatorBtn = findViewById(R.id.stepsGoalCalculatorBtn);

        // Set click listeners for navigation buttons
        bodyFatCalculatorBtn.setOnClickListener(v -> openActivity(BodyFatCalculatorActivity.class));
        dailyWaterIntakeBtn.setOnClickListener(v -> openActivity(DailyWaterIntakeActivity.class));
        stepsGoalCalculatorBtn.setOnClickListener(v -> openActivity(StepsGoalCalculatorActivity.class));

        // Fetch a random quote
        getRandomQuote(new QuoteCallback() {
            @Override
            public void onSuccess(String quote, String author) {
                runOnUiThread(() -> quoteView.setText("\"" + quote + "\"\n" + author));
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> quoteView.setText("\"Amateurs sit and wait for inspiration, " +
                        "the rest of us just get up and got to work.\"\nStephen King"));
            }
        });
    }

    /**
     * Launch a new activity
     */
    private void openActivity(Class<?> activityClass) {
        startActivity(new Intent(MainActivity.this, activityClass));
    }

    /**
     * Callback interface for quote fetching
     */
    public interface QuoteCallback {
        void onSuccess(String quote, String author);
        void onError(String error);
    }

    /**
     * Fetch a random quote from the API
     */
    public static void getRandomQuote(QuoteCallback callback) {
        new Thread(() -> {
            try {
                URL url = new URL("https://zenquotes.io/api/random");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream())
                );

                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }

                JSONArray arr = new JSONArray(result.toString());
                JSONObject obj = arr.getJSONObject(0);

                callback.onSuccess(obj.getString("q"), obj.getString("a"));

            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        }).start();
    }
}