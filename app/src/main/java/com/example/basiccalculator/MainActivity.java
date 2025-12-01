package com.example.basiccalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // Declare variables
    private EditText etDisplay;
    private TextView tvCalculationInfo;

    private String currentInput = "";
    private double firstNumber = 0;
    private double secondNumber = 0;
    private String currentOperator = "";
    private boolean isNewCalculation = true;
    private boolean hasDecimal = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        initViews();

        // Set up click listeners
        setupClickListeners();

        // Initialize calculation info display
        updateCalculationInfo("0");
    }

    /**
     * Initialize all views
     */
    private void initViews() {
        etDisplay = findViewById(R.id.etDisplay);
        tvCalculationInfo = findViewById(R.id.tvCalculationInfo);
    }

    /**
     * Set up click listeners for all buttons
     */
    private void setupClickListeners() {
        // Number buttons 0-9
        int[] numberButtonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3,
                R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7,
                R.id.btn8, R.id.btn9
        };

        for (int id : numberButtonIds) {
            findViewById(id).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onNumberClicked(((Button) v).getText().toString());
                }
            });
        }

        // Operator buttons
        findViewById(R.id.btnAdd).setOnClickListener(v -> onOperatorClicked("+"));
        findViewById(R.id.btnSubtract).setOnClickListener(v -> onOperatorClicked("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> onOperatorClicked("×"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> onOperatorClicked("÷"));

        // Function buttons
        findViewById(R.id.btnEquals).setOnClickListener(v -> onEqualsClicked());
        findViewById(R.id.btnClear).setOnClickListener(v -> onClearClicked());
        findViewById(R.id.btnBackspace).setOnClickListener(v -> onBackspaceClicked());
        findViewById(R.id.btnDecimal).setOnClickListener(v -> onDecimalClicked());
    }

    /**
     * Handle number button clicks
     */
    private void onNumberClicked(String number) {
        if (isNewCalculation) {
            currentInput = "";
            isNewCalculation = false;
        }

        // Limit input length
        if (currentInput.length() < 15) {
            currentInput += number;
            updateDisplay(currentInput);

            // Update calculation info with current expression
            if (currentOperator.isEmpty()) {
                updateCalculationInfo(currentInput);
            } else {
                updateCalculationInfo(firstNumber + " " + currentOperator + " " + currentInput);
            }
        }
    }

    /**
     * Handle operator button clicks
     */
    private void onOperatorClicked(String operator) {
        if (!currentInput.isEmpty()) {
            if (!currentOperator.isEmpty()) {
                // If operator already exists, perform calculation first
                onEqualsClicked();
            }

            firstNumber = Double.parseDouble(currentInput);
            currentOperator = operator;
            currentInput = "";
            hasDecimal = false;

            // Show operator on main display temporarily
            etDisplay.setText(operator);
            // Show full expression in calculation info
            updateCalculationInfo(firstNumber + " " + currentOperator);
        }
    }

    /**
     * Handle equals button click
     */
    private void onEqualsClicked() {
        if (!currentOperator.isEmpty() && !currentInput.isEmpty()) {
            try {
                secondNumber = Double.parseDouble(currentInput);
                double result = performCalculation(firstNumber, secondNumber, currentOperator);

                // Display the full calculation expression
                String calculationExpression = firstNumber + " " + currentOperator + " " + secondNumber + " =";
                updateCalculationInfo(calculationExpression);

                displayResult(result);

                // Prepare for next calculation
                currentInput = String.valueOf(result);
                currentOperator = "";
                isNewCalculation = true;
                hasDecimal = String.valueOf(result).contains(".");

            } catch (NumberFormatException e) {
                etDisplay.setText("Error");
                updateCalculationInfo("Error");
                clearCalculator();
            }
        }
    }

    /**
     * Handle clear button click
     */
    private void onClearClicked() {
        clearCalculator();
        updateDisplay("0");
        updateCalculationInfo("0");
    }

    /**
     * Handle backspace button click
     */
    private void onBackspaceClicked() {
        if (!currentInput.isEmpty()) {
            // Check if deleting decimal point
            if (currentInput.charAt(currentInput.length() - 1) == '.') {
                hasDecimal = false;
            }

            currentInput = currentInput.substring(0, currentInput.length() - 1);

            if (currentInput.isEmpty()) {
                updateDisplay("0");
                isNewCalculation = true;
                updateCalculationInfo("0");
            } else {
                updateDisplay(currentInput);
                // Update calculation info with current expression
                if (currentOperator.isEmpty()) {
                    updateCalculationInfo(currentInput);
                } else {
                    updateCalculationInfo(firstNumber + " " + currentOperator + " " + currentInput);
                }
            }
        }
    }

    /**
     * Handle decimal point button click
     */
    private void onDecimalClicked() {
        if (isNewCalculation) {
            currentInput = "0";
            isNewCalculation = false;
        }

        if (!hasDecimal && currentInput.length() < 14) {
            currentInput += ".";
            hasDecimal = true;
            updateDisplay(currentInput);

            // Update calculation info with current expression
            if (currentOperator.isEmpty()) {
                updateCalculationInfo(currentInput);
            } else {
                updateCalculationInfo(firstNumber + " " + currentOperator + " " + currentInput);
            }
        }
    }

    /**
     * Perform calculation based on operator
     */
    private double performCalculation(double first, double second, String operator) {
        switch (operator) {
            case "+":
                return first + second;
            case "-":
                return first - second;
            case "×":
                return first * second;
            case "÷":
                if (second == 0) {
                    runOnUiThread(() -> {
                        etDisplay.setText("Cannot divide by zero");
                        updateCalculationInfo("Error: Division by zero");
                    });
                    clearCalculator();
                    return 0;
                }
                return first / second;
            default:
                return second;
        }
    }

    /**
     * Display the calculation result
     */
    private void displayResult(double result) {
        if (result == Double.POSITIVE_INFINITY || result == Double.NEGATIVE_INFINITY) {
            etDisplay.setText("Error");
            updateCalculationInfo("Error");
            clearCalculator();
        } else if (result == (long) result) {
            // Display as integer if possible
            etDisplay.setText(String.valueOf((long) result));
        } else {
            // Display as decimal
            String resultStr = String.valueOf(result);
            // Limit decimal places
            if (resultStr.length() > 10) {
                resultStr = String.format("%.6f", result);
                // Remove trailing zeros
                resultStr = resultStr.replaceAll("0*$", "").replaceAll("\\.$", "");
            }
            etDisplay.setText(resultStr);
        }
    }

    /**
     * Update the main display
     */
    private void updateDisplay(String text) {
        etDisplay.setText(text);
    }

    /**
     * Update the calculation information display - SIMPLIFIED VERSION
     */
    private void updateCalculationInfo(String info) {
        if (tvCalculationInfo != null) {
            tvCalculationInfo.setText(info);
        }
    }

    /**
     * Clear all calculator data
     */
    private void clearCalculator() {
        currentInput = "";
        firstNumber = 0;
        secondNumber = 0;
        currentOperator = "";
        isNewCalculation = true;
        hasDecimal = false;
    }
}