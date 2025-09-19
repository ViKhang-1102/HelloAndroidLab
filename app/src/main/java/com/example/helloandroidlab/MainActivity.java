package com.example.helloandroidlab;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private TextView textView;
    private String currentInput = "";
    private String operator = "";
    private double firstOperand = 0.0;
    private boolean isNewInput = true;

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

        textView = findViewById(R.id.textView);

        // Digit buttons
        int[] digitIds = {R.id.button0, R.id.button1, R.id.button2, R.id.button3, R.id.button4,
                R.id.button5, R.id.button6, R.id.button7, R.id.button8, R.id.button9};
        for (int id : digitIds) {
            Button button = findViewById(id);
            button.setOnClickListener(v -> {
                if (isNewInput) {
                    currentInput = "";
                    isNewInput = false;
                }
                currentInput += button.getText().toString();
                textView.setText(currentInput);
            });
        }

        // Decimal point
        findViewById(R.id.buttonDot).setOnClickListener(v -> {
            if (!currentInput.contains(".")) {
                currentInput += currentInput.isEmpty() ? "0." : ".";
                textView.setText(currentInput);
            }
        });

        // Operator buttons
        int[] operatorIds = {R.id.buttonAdd, R.id.buttonSub, R.id.buttonMul, R.id.buttonDiv};
        for (int id : operatorIds) {
            Button button = findViewById(id);
            button.setOnClickListener(v -> {
                if (!currentInput.isEmpty()) {
                    firstOperand = Double.parseDouble(currentInput);
                    operator = button.getText().toString();
                    currentInput = "";
                    isNewInput = true;
                    textView.setText(String.valueOf(firstOperand) + " " + operator);
                }
            });
        }

        // Equals button
        findViewById(R.id.buttonEqual).setOnClickListener(v -> {
            if (!currentInput.isEmpty() && !operator.isEmpty()) {
                double secondOperand = Double.parseDouble(currentInput);
                double result = calculate(firstOperand, secondOperand, operator);
                currentInput = String.valueOf(result);
                textView.setText(currentInput);
                operator = "";
                isNewInput = true;
            }
        });

        // Delete (Clear) button
        findViewById(R.id.buttonDelete).setOnClickListener(v -> {
            currentInput = "";
            operator = "";
            firstOperand = 0.0;
            isNewInput = true;
            textView.setText("0");
        });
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
                if (second != 0) {
                    return first / second;
                } else {
                    textView.setText("Error");
                    currentInput = "";
                    isNewInput = true;
                    return 0;
                }
            default:
                return 0;
        }
    }
}