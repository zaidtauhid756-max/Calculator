package com.zaid.calculator;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class StatisticsActivity extends AppCompatActivity {

    private EditText etStatsInput;
    private TextView tvStatsResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        etStatsInput = findViewById(R.id.etStatsInput);
        tvStatsResult = findViewById(R.id.tvStatsResult);

        findViewById(R.id.btnCalculateStats).setOnClickListener(v -> calculateStats());
        findViewById(R.id.btnStatsBack).setOnClickListener(v -> finish());
    }

    private void calculateStats() {
        String input = etStatsInput.getText().toString();
        if (input.isEmpty()) {
            Toast.makeText(this, R.string.stats_error_input, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String[] parts = input.split(",");
            List<Double> numbers = new ArrayList<>();
            double sum = 0;
            for (String part : parts) {
                double val = Double.parseDouble(part.trim());
                numbers.add(val);
                sum += val;
            }

            if (numbers.isEmpty()) return;

            int n = numbers.size();
            double mean = sum / n;

            Collections.sort(numbers);
            double median;
            if (n % 2 == 0) {
                median = (numbers.get(n / 2 - 1) + numbers.get(n / 2)) / 2.0;
            } else {
                median = numbers.get(n / 2);
            }

            double sumSqDiff = 0;
            for (double val : numbers) {
                sumSqDiff += Math.pow(val - mean, 2);
            }
            double variance = sumSqDiff / n;
            double stdDev = Math.sqrt(variance);

            String result = getString(R.string.stats_result_format,
                    n, sum, mean, median, variance, stdDev, numbers.get(0), numbers.get(n - 1));

            tvStatsResult.setText(result);

        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.stats_invalid_format, Toast.LENGTH_SHORT).show();
        }
    }
}