package com.zaid.calculator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView tvExpression, tvResult;
    private StringBuilder currentExpression = new StringBuilder();
    private boolean isOperatorClicked = false;
    private boolean isCalculated = false;
    private boolean isDegreeMode = true;
    private boolean isInverseMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);

        int[] buttonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
                R.id.btnDot, R.id.btnC, R.id.btnDelete, R.id.btnDivide,
                R.id.btnMultiply, R.id.btnSubtract, R.id.btnAdd, R.id.btnEquals,
                R.id.btnMode, R.id.btnSin, R.id.btnCos, R.id.btnTan,
                R.id.btnSinh, R.id.btnCosh, R.id.btnTanh, R.id.btnLog, R.id.btnLn,
                R.id.btnDegRad, R.id.btnInv
        };

        for (int id : buttonIds) {
            View btn = findViewById(id);
            if (btn != null) {
                btn.setOnClickListener(this);
            }
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.btnC) {
            clear();
        } else if (id == R.id.btnDelete) {
            deleteLast();
        } else if (id == R.id.btnEquals) {
            calculateResult();
        } else if (id == R.id.btnMode) {
            Intent intent = new Intent(this, AdvancedCalculatorActivity.class);
            startActivity(intent);
        } else if (id == R.id.btnAdd || id == R.id.btnSubtract || id == R.id.btnMultiply || id == R.id.btnDivide) {
            String op = "";
            if (id == R.id.btnAdd) op = "+";
            else if (id == R.id.btnSubtract) op = "-";
            else if (id == R.id.btnMultiply) op = "*";
            else if (id == R.id.btnDivide) op = "/";
            appendOperator(op);
        } else if (id == R.id.btnSin || id == R.id.btnCos || id == R.id.btnTan ||
                   id == R.id.btnSinh || id == R.id.btnCosh || id == R.id.btnTanh ||
                   id == R.id.btnLog || id == R.id.btnLn) {
            applyScientificFunction(id);
        } else if (id == R.id.btnDegRad) {
            toggleDegRad();
        } else if (id == R.id.btnInv) {
            toggleInverse();
        } else {
            if (v instanceof Button) {
                appendNumber(((Button) v).getText().toString());
            }
        }
    }

    private void toggleDegRad() {
        isDegreeMode = !isDegreeMode;
        Button btn = findViewById(R.id.btnDegRad);
        if (btn != null) {
            btn.setText(isDegreeMode ? R.string.deg : R.string.rad);
        }
    }

    private void toggleInverse() {
        isInverseMode = !isInverseMode;
        Button btnSin = findViewById(R.id.btnSin);
        Button btnCos = findViewById(R.id.btnCos);
        Button btnTan = findViewById(R.id.btnTan);
        if (btnSin != null) btnSin.setText(isInverseMode ? R.string.asin : R.string.sin);
        if (btnCos != null) btnCos.setText(isInverseMode ? R.string.acos : R.string.cos);
        if (btnTan != null) btnTan.setText(isInverseMode ? R.string.atan : R.string.tan);
    }

    private void applyScientificFunction(int id) {
        String resultStr = tvResult.getText().toString().replace("= ", "").replace(",", "");
        if (resultStr.equals("Error") || resultStr.isEmpty()) return;

        try {
            double val = Double.parseDouble(resultStr);
            double result = 0;

            if (id == R.id.btnSin) {
                if (isInverseMode) {
                    result = Math.asin(val);
                    if (isDegreeMode) result = Math.toDegrees(result);
                } else {
                    result = Math.sin(isDegreeMode ? Math.toRadians(val) : val);
                }
            } else if (id == R.id.btnCos) {
                if (isInverseMode) {
                    result = Math.acos(val);
                    if (isDegreeMode) result = Math.toDegrees(result);
                } else {
                    result = Math.cos(isDegreeMode ? Math.toRadians(val) : val);
                }
            } else if (id == R.id.btnTan) {
                if (isInverseMode) {
                    result = Math.atan(val);
                    if (isDegreeMode) result = Math.toDegrees(result);
                } else {
                    result = Math.tan(isDegreeMode ? Math.toRadians(val) : val);
                }
            } else if (id == R.id.btnSinh) result = Math.sinh(val);
            else if (id == R.id.btnCosh) result = Math.cosh(val);
            else if (id == R.id.btnTanh) result = Math.tanh(val);
            else if (id == R.id.btnLog) result = Math.log10(val);
            else if (id == R.id.btnLn) result = Math.log(val);

            displayResult(result);
            currentExpression.setLength(0);
            currentExpression.append(tvResult.getText().toString().replace("= ", "").replace(",", ""));
            tvExpression.setText(""); 
            isCalculated = true;
        } catch (Exception e) {
            tvResult.setText("Error");
        }
    }

    private void clear() {
        currentExpression.setLength(0);
        tvExpression.setText("");
        tvResult.setText("0");
        isOperatorClicked = false;
        isCalculated = false;
    }

    private void deleteLast() {
        if (isCalculated) {
            clear();
            return;
        }
        if (currentExpression.length() > 0) {
            currentExpression.deleteCharAt(currentExpression.length() - 1);
            tvExpression.setText(currentExpression.toString());
            
            if (currentExpression.length() > 0) {
                char lastChar = currentExpression.charAt(currentExpression.length() - 1);
                isOperatorClicked = "+-*/".indexOf(lastChar) != -1;
            } else {
                isOperatorClicked = false;
            }
        }
    }

    private void appendNumber(String number) {
        if (isCalculated || tvResult.getText().toString().equals("Error")) {
            clear();
        }
        currentExpression.append(number);
        tvExpression.setText(currentExpression.toString());
        isOperatorClicked = false;
        
        // Auto-evaluate for visual feedback (optional, but good for UX)
        evaluateIntermediate();
    }

    private void evaluateIntermediate() {
        String expr = currentExpression.toString();
        if (expr.isEmpty() || isOperatorClicked) return;
        try {
            String[] tokens = expr.split("(?<=[-+*/])|(?=[-+*/])");
            if (tokens.length >= 3) {
                double res = Double.parseDouble(tokens[0]);
                for (int i = 1; i < tokens.length; i += 2) {
                    if (i + 1 >= tokens.length) break;
                    String op = tokens[i];
                    double next = Double.parseDouble(tokens[i+1]);
                    if (op.equals("+")) res += next;
                    else if (op.equals("-")) res -= next;
                    else if (op.equals("*")) res *= next;
                    else if (op.equals("/")) res /= next;
                }
                displayResult(res);
            } else if (tokens.length == 1) {
                displayResult(Double.parseDouble(tokens[0]));
            }
        } catch (Exception ignored) {}
    }

    private void appendOperator(String operator) {
        if (tvResult.getText().toString().equals("Error")) return;
        
        if (isCalculated) {
            String lastResult = tvResult.getText().toString().replace("= ", "").replace(",", "");
            currentExpression.setLength(0);
            currentExpression.append(lastResult);
            isCalculated = false;
        }

        if (currentExpression.length() == 0) {
            if (operator.equals("-")) {
                currentExpression.append(operator);
                tvExpression.setText(currentExpression.toString());
            }
            return;
        }

        char lastChar = currentExpression.charAt(currentExpression.length() - 1);
        if ("+-*/".indexOf(lastChar) != -1) {
            currentExpression.setCharAt(currentExpression.length() - 1, operator.charAt(0));
        } else {
            currentExpression.append(operator);
        }
        tvExpression.setText(currentExpression.toString());
        isOperatorClicked = true;
    }

    private void calculateResult() {
        evaluateIntermediate();
        isCalculated = true;
    }

    private void displayResult(double result) {
        if (Double.isInfinite(result) || Double.isNaN(result)) {
            tvResult.setText("Error");
        } else if (result == (long) result) {
            tvResult.setText(String.format("= %,d", (long) result));
        } else {
            tvResult.setText(String.format("= %,.4g", result));
        }
    }
}