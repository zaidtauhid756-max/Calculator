package com.zaid.calculator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AdvancedCalculatorActivity extends AppCompatActivity {

    private EditText etN, etR;
    private TextView tvPandCResult;
    private RadioGroup rgPandC;
    private RadioButton rbnPr;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_advanced_calculator);

        etN = findViewById(R.id.etN);
        etR = findViewById(R.id.etR);
        tvPandCResult = findViewById(R.id.tvPandCResult);
        rgPandC = findViewById(R.id.rgPandC);
        rbnPr = findViewById(R.id.rbnPr);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnMatrixOps).setOnClickListener(v -> {
            Intent intent = new Intent(this, MatrixActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnCalculatePandC).setOnClickListener(v -> {
            if (rbnPr.isChecked()) {
                calculatePermutation();
            } else {
                calculateCombination();
            }
        });

        findViewById(R.id.btnStats).setOnClickListener(v -> {
            Intent intent = new Intent(this, StatisticsActivity.class);
            startActivity(intent);
        });
    }

    private void calculatePermutation() {
        try {
            int n = Integer.parseInt(etN.getText().toString());
            int r = Integer.parseInt(etR.getText().toString());
            if (n < r) {
                tvPandCResult.setText(getString(R.string.n_must_be_ge_r));
                return;
            }
            long result = factorial(n) / factorial(n - r);
            tvPandCResult.setText(getString(R.string.npr_result, String.valueOf(result)));
        } catch (Exception e) {
            tvPandCResult.setText(getString(R.string.invalid_input));
        }
    }

    private void calculateCombination() {
        try {
            int n = Integer.parseInt(etN.getText().toString());
            int r = Integer.parseInt(etR.getText().toString());
            if (n < r) {
                tvPandCResult.setText(getString(R.string.n_must_be_ge_r));
                return;
            }
            long result = factorial(n) / (factorial(r) * factorial(n - r));
            tvPandCResult.setText(getString(R.string.ncr_result, String.valueOf(result)));
        } catch (Exception e) {
            tvPandCResult.setText(getString(R.string.invalid_input));
        }
    }

    private long factorial(int n) {
        if (n < 0) return 0;
        long fact = 1;
        for (int i = 2; i <= n; i++) fact *= i;
        return fact;
    }
}
