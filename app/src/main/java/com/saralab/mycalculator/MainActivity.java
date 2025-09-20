package com.saralab.mycalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.EvaluatorException; // For more specific Rhino errors

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    TextView resultTv, solutionTv;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        resultTv = findViewById(R.id.result_tv);
        solutionTv = findViewById(R.id.solution_tv);

        // Set click listeners for all buttons
        // Using a helper method makes this cleaner
        assignClickListener(R.id.button_c);
        assignClickListener(R.id.button_open_bracket);
        assignClickListener(R.id.button_close_bracket);
        assignClickListener(R.id.button_divide);
        assignClickListener(R.id.butto_multi); 
        assignClickListener(R.id.button_plus);
        assignClickListener(R.id.button_sub);
        assignClickListener(R.id.button_equal);
        assignClickListener(R.id.button_zero);
        assignClickListener(R.id.button_one);
        assignClickListener(R.id.button_two);
        assignClickListener(R.id.button_three);
        assignClickListener(R.id.button_four);
        assignClickListener(R.id.button_five);
        assignClickListener(R.id.button_six);
        assignClickListener(R.id.button_seven);
        assignClickListener(R.id.button_eight);
        assignClickListener(R.id.button_nine);
        assignClickListener(R.id.button_AC);
        assignClickListener(R.id.button_dot);
    }

    void assignClickListener(int id) {
        MaterialButton button = findViewById(id);
        if (button != null) {
            button.setOnClickListener(this);
        }
    }

    @Override
    public void onClick(View view) {
        MaterialButton button = (MaterialButton) view;
        String buttonText = button.getText().toString();
        String currentSolution = solutionTv.getText().toString();
        String newSolution;

        switch (buttonText) {
            case "AC":
                solutionTv.setText("");
                resultTv.setText("0");
                break;

            case "C":
                if (!currentSolution.isEmpty()) {
                    newSolution = currentSolution.substring(0, currentSolution.length() - 1);
                    solutionTv.setText(newSolution);
                    if (newSolution.isEmpty()) {
                        resultTv.setText("0");
                    } else {
                        updateResult(newSolution);
                    }
                }
                break;

            case "=":
                if (!currentSolution.isEmpty()) {
                    // Evaluate the current solution
                    String result = evaluateExpression(currentSolution);
                    solutionTv.setText(result);
                    resultTv.setText(result);
                }
                break;

            default:
                if (buttonText.equals(".") && currentSolution.endsWith(".")) {
                    break;
                }
                if (buttonText.equals("0") && currentSolution.equals("0")) {
                    break;
                }
                if (currentSolution.equals("0") && !buttonText.equals(".")) {
                    newSolution = buttonText;
                } else {
                    newSolution = currentSolution + buttonText;
                }

                solutionTv.setText(newSolution);
                updateResult(newSolution);
                break;
        }
    }

    private void updateResult(String expression) {
        if (expression.isEmpty()) {
            resultTv.setText("0");
            return;
        }

        char lastChar = expression.charAt(expression.length() - 1);
        if (isOperator(lastChar) && lastChar != ')') { // Allow closing bracket
            return;
        }

        String result = evaluateExpression(expression);
        if (!result.equals("Error")) {
            resultTv.setText(result);
        }
    }


    // Evaluates the mathematical expression
    String evaluateExpression(String data) {
        if (data == null || data.isEmpty()) {
            return "0"; // Or ""
        }
        if (data.equals("Error")){
            Toast.makeText(this, "Please enter valid input", Toast.LENGTH_SHORT).show();
            return "Error";
        }

        try {
            Context rhinoContext = Context.enter();
            rhinoContext.setOptimizationLevel(-1); // Essential for Rhino
            Scriptable scope = rhinoContext.initStandardObjects();

            Object evalResult = rhinoContext.evaluateString(scope, data, "JavaScript", 1, null);
            String resultString = Context.toString(evalResult);

            if (resultString.equals("Infinity") || resultString.equals("-Infinity") || resultString.equals("NaN")) {
                return "Error"; // Handle division by zero or invalid operations
            }

            // Remove trailing ".0" for whole numbers for cleaner display
            if (resultString.endsWith(".0")) {
                resultString = resultString.substring(0, resultString.length() - 2);
            }
            return resultString;

        } catch (EvaluatorException e) { // Rhino's specific exception for script errors
            return "Error";
        } catch (Exception e) {
            return "Error"; // Catch any other unexpected errors
        } finally {
            Context.exit();
        }
    }

    private boolean isOperator(char character) {
        return character == '+' || character == '-' || character == '*' || character == '/';
    }
}
