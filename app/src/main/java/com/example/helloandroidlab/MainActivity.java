package com.example.helloandroidlab;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.lang.Math;

public class MainActivity extends AppCompatActivity {

    private TextView textViewFormula;
    private TextView textViewResult;
    private String currentInput = "";
    private String formula = "";
    private String operator = "";
    private double firstOperand = 0.0;
    private boolean isNewInput = true;
    private boolean errorState = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        textViewFormula = findViewById(R.id.textViewFormula);
        textViewResult = findViewById(R.id.textViewResult);

        setupDigitButtons();
        setupOperatorButtons();
        setupAdvancedButtons();

        // Initial display
        updateDisplay();
    }

    private void setupDigitButtons() {
        int[] digitIds = {R.id.button0, R.id.button1, R.id.button2, R.id.button3, R.id.button4,
                R.id.button5, R.id.button6, R.id.button7, R.id.button8, R.id.button9};
        for (int id : digitIds) {
            Button button = findViewById(id);
            if (button != null) {
                button.setOnClickListener(v -> {
                    if (errorState) resetCalculator();
                    if (isNewInput) {
                        currentInput = "";
                        isNewInput = false;
                    }
                    currentInput += ((Button) v).getText().toString();
                    updateDisplay();
                });
            }
        }

        // Decimal point
        Button dotButton = findViewById(R.id.buttonDot);
        if (dotButton != null) {
            dotButton.setOnClickListener(v -> {
                if (errorState) resetCalculator();
                if (isNewInput) {
                    currentInput = "0";
                    isNewInput = false;
                }
                if (!currentInput.contains(".")) {
                    currentInput += ".";
                }
                updateDisplay();
            });
        }
    }

    private void setupOperatorButtons() {
        int[] operatorIds = {R.id.buttonAdd, R.id.buttonSub, R.id.buttonMul, R.id.buttonDiv};
        String[] operators = {"+", "-", "×", "÷"};
        for (int i = 0; i < operatorIds.length; i++) {
            int id = operatorIds[i];
            Button button = findViewById(id);
            if (button != null) {
                final String op = operators[i];
                button.setOnClickListener(v -> {
                    if (errorState) resetCalculator();
                    if (!currentInput.isEmpty()) {
                        double currentValue = Double.parseDouble(currentInput);
                        if (!operator.isEmpty()) {
                            // Perform intermediate calculation
                            double result = calculate(firstOperand, currentValue, operator);
                            if (Double.isNaN(result) || Double.isInfinite(result)) {
                                handleError();
                                return;
                            }
                            appendToFormula(currentInput + " " + op + " ");
                            firstOperand = result;
                        } else {
                            firstOperand = currentValue;
                            appendToFormula(currentInput + " " + op + " ");
                        }
                        operator = op;
                        currentInput = "";
                        isNewInput = true;
                        updateDisplay();
                    }
                });
            }
        }

        // Equals button
        Button equalButton = findViewById(R.id.buttonEqual);
        if (equalButton != null) {
            equalButton.setOnClickListener(v -> {
                if (errorState) resetCalculator();
                if (!currentInput.isEmpty() && !operator.isEmpty()) {
                    double secondOperand = Double.parseDouble(currentInput);
                    double result = calculate(firstOperand, secondOperand, operator);
                    if (Double.isNaN(result) || Double.isInfinite(result)) {
                        handleError();
                        return;
                    }
                    appendToFormula(currentInput + " =");
                    currentInput = String.valueOf(result);
                    firstOperand = result;
                    operator = "";
                    isNewInput = true;
                    updateDisplay();
                }
            });
        }
    }

    private void setupAdvancedButtons() {
        // Sign change
        Button signButton = findViewById(R.id.buttonSign);
        if (signButton != null) {
            signButton.setOnClickListener(v -> {
                if (errorState) resetCalculator();
                if (!currentInput.isEmpty()) {
                    double value = Double.parseDouble(currentInput);
                    currentInput = String.valueOf(-value);
                    updateDisplay();
                }
            });
        }

        // Percentage
        Button percentButton = findViewById(R.id.buttonPercent);
        if (percentButton != null) {
            percentButton.setOnClickListener(v -> {
                if (errorState) resetCalculator();
                if (!currentInput.isEmpty()) {
                    double value = Double.parseDouble(currentInput);
                    currentInput = String.valueOf(value / 100);
                    updateDisplay();
                }
            });
        }

        // Square root
        Button sqrtButton = findViewById(R.id.buttonSqrt);
        if (sqrtButton != null) {
            sqrtButton.setOnClickListener(v -> {
                if (errorState) resetCalculator();
                if (!currentInput.isEmpty()) {
                    double value = Double.parseDouble(currentInput);
                    if (value < 0) {
                        handleError("Invalid for √");
                        return;
                    }
                    currentInput = String.valueOf(Math.sqrt(value));
                    updateDisplay();
                }
            });
        }

        // Square
        Button squareButton = findViewById(R.id.buttonSquare);
        if (squareButton != null) {
            squareButton.setOnClickListener(v -> {
                if (errorState) resetCalculator();
                if (!currentInput.isEmpty()) {
                    double value = Double.parseDouble(currentInput);
                    currentInput = String.valueOf(value * value);
                    updateDisplay();
                }
            });
        }

        // Clear button
        Button clearButton = findViewById(R.id.buttonDelete);
        if (clearButton != null) {
            clearButton.setOnClickListener(v -> resetCalculator());
        }
    }

    private void appendToFormula(String part) {
        formula += part;
        textViewFormula.setText(formula);
    }

    private void updateDisplay() {
        if (errorState) {
            textViewResult.setText("Error");
            return;
        }
        String displayValue = currentInput.isEmpty() ? "0" : currentInput;
        textViewResult.setText(displayValue);
    }

    private double calculate(double first, double second, String op) {
        switch (op) {
            case "+":
                return first + second;
            case "-":
                return first - second;
            case "×":
                return first * second;
            case "÷":
                if (second == 0) {
                    handleError();
                    return 0;
                }
                return first / second;
            default:
                return 0;
        }
    }

    private void handleError() {
        errorState = true;
        formula = "";
        currentInput = "";
        operator = "";
        firstOperand = 0;
        textViewFormula.setText("");
        updateDisplay();
    }

    private void handleError(String message) {
        errorState = true;
        textViewResult.setText(message);
        formula = "";
        currentInput = "";
        operator = "";
        firstOperand = 0;
        textViewFormula.setText("");
    }

    private void resetCalculator() {
        currentInput = "";
        formula = "";
        operator = "";
        firstOperand = 0.0;
        isNewInput = true;
        errorState = false;
        textViewFormula.setText("");
        updateDisplay();
    }
}