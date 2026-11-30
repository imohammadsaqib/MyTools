package com.example.mytools;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.text.DecimalFormat;

public class Calc extends AppCompatActivity {

    private TextView tvExpression, tvResult;
    private AppCompatButton btnBack;

    private double firstValue = Double.NaN;
    private double secondValue;
    private char currentOp = ' ';
    private final DecimalFormat decimalFormat = new DecimalFormat("#.######");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calc);

        initViews();
        setupKeypad();
    }

    private void initViews() {
        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupKeypad() {
        int[] digitIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };

        for (int id : digitIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> {
                String current = tvResult.getText().toString();
                if (current.equals("0")) {
                    tvResult.setText(btn.getText());
                } else {
                    tvResult.append(btn.getText());
                }
            });
        }

        findViewById(R.id.btn00).setOnClickListener(v -> {
            String current = tvResult.getText().toString();
            if (!current.equals("0")) {
                tvResult.append("00");
            }
        });

        findViewById(R.id.btnDot).setOnClickListener(v -> {
            if (!tvResult.getText().toString().contains(".")) {
                tvResult.append(".");
            }
        });

        findViewById(R.id.btnClear).setOnClickListener(v -> {
            firstValue = Double.NaN;
            secondValue = Double.NaN;
            currentOp = ' ';
            tvExpression.setText("");
            tvResult.setText("0");
        });

        findViewById(R.id.btnBackspace).setOnClickListener(v -> {
            String text = tvResult.getText().toString();
            if (text.length() > 1) {
                tvResult.setText(text.substring(0, text.length() - 1));
            } else {
                tvResult.setText("0");
            }
        });

        findViewById(R.id.btnPercent).setOnClickListener(v -> {
            double val = Double.parseDouble(tvResult.getText().toString()) / 100.0;
            tvResult.setText(decimalFormat.format(val));
        });

        findViewById(R.id.btnPlus).setOnClickListener(v -> setOperator('+'));
        findViewById(R.id.btnMinus).setOnClickListener(v -> setOperator('-'));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> setOperator('×'));
        findViewById(R.id.btnDivide).setOnClickListener(v -> setOperator('÷'));

        findViewById(R.id.btnEquals).setOnClickListener(v -> calculate());
    }

    private void setOperator(char op) {
        if (!Double.isNaN(firstValue)) {
            calculate();
        } else {
            firstValue = Double.parseDouble(tvResult.getText().toString());
        }
        currentOp = op;
        tvExpression.setText(decimalFormat.format(firstValue) + " " + currentOp);
        tvResult.setText("0");
    }

    private void calculate() {
        if (!Double.isNaN(firstValue)) {
            secondValue = Double.parseDouble(tvResult.getText().toString());
            tvExpression.setText(decimalFormat.format(firstValue) + " " + currentOp + " " + decimalFormat.format(secondValue));

            switch (currentOp) {
                case '+':
                    firstValue = firstValue + secondValue;
                    break;
                case '-':
                    firstValue = firstValue - secondValue;
                    break;
                case '×':
                    firstValue = firstValue * secondValue;
                    break;
                case '÷':
                    if (secondValue != 0) {
                        firstValue = firstValue / secondValue;
                    } else {
                        tvResult.setText("Error");
                        firstValue = Double.NaN;
                        return;
                    }
                    break;
            }

            tvResult.setText(decimalFormat.format(firstValue));
            firstValue = Double.NaN;
            currentOp = ' ';
        }
    }
}