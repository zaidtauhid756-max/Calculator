package com.zaid.calculator;

import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MatrixActivity extends AppCompatActivity {

    private GridLayout glMatrixInput;
    private RadioGroup rgMatrixSize;
    private TextView tvMatrixResult;
    private int matrixSize = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_matrix);

        glMatrixInput = findViewById(R.id.glMatrixInput);
        rgMatrixSize = findViewById(R.id.rgMatrixSize);
        tvMatrixResult = findViewById(R.id.tvMatrixResult);

        rgMatrixSize.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb2x2) matrixSize = 2;
            else if (checkedId == R.id.rb3x3) matrixSize = 3;
            else if (checkedId == R.id.rb4x4) matrixSize = 4;
            setupMatrixInput();
        });

        findViewById(R.id.btnDet).setOnClickListener(v -> calculateDeterminant());
        findViewById(R.id.btnInvMatrix).setOnClickListener(v -> calculateInverse());
        findViewById(R.id.btnTrans).setOnClickListener(v -> calculateTranspose());
        findViewById(R.id.btnMatrixBack).setOnClickListener(v -> finish());

        setupMatrixInput();
    }

    private void setupMatrixInput() {
        glMatrixInput.removeAllViews();
        glMatrixInput.setColumnCount(matrixSize);
        glMatrixInput.setRowCount(matrixSize);

        int widthPx = dpToPx(65);
        int heightPx = dpToPx(50);
        int marginPx = dpToPx(4);

        for (int i = 0; i < matrixSize * matrixSize; i++) {
            EditText et = new EditText(this);
            et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
            et.setHint(R.string.zero);
            et.setTextColor(getResources().getColor(R.color.white));
            et.setGravity(Gravity.CENTER);
            et.setBackgroundResource(android.R.drawable.edit_text);
            et.getBackground().setTint(getResources().getColor(R.color.calc_btn_utility_bg));
            
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = widthPx;
            params.height = heightPx;
            params.setMargins(marginPx, marginPx, marginPx, marginPx);
            et.setLayoutParams(params);
            glMatrixInput.addView(et);
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }

    private double[][] getMatrixFromInput() {
        double[][] matrix = new double[matrixSize][matrixSize];
        for (int i = 0; i < glMatrixInput.getChildCount(); i++) {
            EditText et = (EditText) glMatrixInput.getChildAt(i);
            String val = et.getText().toString();
            matrix[i / matrixSize][i % matrixSize] = val.isEmpty() ? 0 : Double.parseDouble(val);
        }
        return matrix;
    }

    private void calculateDeterminant() {
        try {
            double[][] matrix = getMatrixFromInput();
            double det = determinant(matrix);
            tvMatrixResult.setText(getString(R.string.determinant_result, String.valueOf(det)));
        } catch (Exception e) {
            Toast.makeText(this, R.string.invalid_input, Toast.LENGTH_SHORT).show();
        }
    }

    private void calculateTranspose() {
        try {
            double[][] matrix = getMatrixFromInput();
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < matrixSize; j++) {
                for (int i = 0; i < matrixSize; i++) {
                    sb.append(String.format(Locale.US, "%.2f ", matrix[i][j]));
                }
                sb.append("\n");
            }
            tvMatrixResult.setText(getString(R.string.transpose_result, sb.toString()));
        } catch (Exception e) {
            Toast.makeText(this, R.string.invalid_input, Toast.LENGTH_SHORT).show();
        }
    }

    private void calculateInverse() {
        try {
            double[][] matrix = getMatrixFromInput();
            double det = determinant(matrix);
            if (det == 0) {
                tvMatrixResult.setText(getString(R.string.inverse_not_exist));
                return;
            }
            double[][] inv = inverse(matrix, det);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < matrixSize; i++) {
                for (int j = 0; j < matrixSize; j++) {
                    sb.append(String.format(Locale.US, "%.3f ", inv[i][j]));
                }
                sb.append("\n");
            }
            tvMatrixResult.setText(getString(R.string.inverse_result, sb.toString()));
        } catch (Exception e) {
            Toast.makeText(this, R.string.invalid_input, Toast.LENGTH_SHORT).show();
        }
    }

    private double[][] inverse(double[][] m, double det) {
        int n = m.length;
        double[][] adj = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                adj[j][i] = Math.pow(-1, i + j) * determinant(minor(m, i, j));
            }
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                adj[i][j] /= det;
            }
        }
        return adj;
    }

    private double determinant(double[][] m) {
        int n = m.length;
        if (n == 1) return m[0][0];
        if (n == 2) return m[0][0] * m[1][1] - m[0][1] * m[1][0];
        double det = 0;
        for (int j = 0; j < n; j++) {
            det += Math.pow(-1, j) * m[0][j] * determinant(minor(m, 0, j));
        }
        return det;
    }

    private double[][] minor(double[][] m, int row, int col) {
        int n = m.length;
        double[][] minor = new double[n - 1][n - 1];
        int r = 0;
        for (int i = 0; i < n; i++) {
            if (i == row) continue;
            int c = 0;
            for (int j = 0; j < n; j++) {
                if (j == col) continue;
                minor[r][c] = m[i][j];
                c++;
            }
            r++;
        }
        return minor;
    }
}