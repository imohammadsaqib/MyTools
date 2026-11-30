package com.example.mytools;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class QuizQ2 extends AppCompatActivity {

    private RadioGroup rgOptions;
    private RadioButton rbOptionC; // Correct answer: Port 80
    private AppCompatButton btnNext;
    private int currentScore = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_q2);

        currentScore = getIntent().getIntExtra("SCORE", 0);

        rgOptions = findViewById(R.id.rgOptions);
        rbOptionC = findViewById(R.id.rbOptionC);
        btnNext = findViewById(R.id.btnNext);

        btnNext.setOnClickListener(v -> {
            int selectedId = rgOptions.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show();
                return;
            }

            int scoreDelta = (selectedId == rbOptionC.getId()) ? 5 : -5;
            int totalScore = currentScore + scoreDelta;

            Intent intent = new Intent(QuizQ2.this, QuizQ3.class);
            intent.putExtra("SCORE", totalScore);
            startActivity(intent);
            finish();
        });
    }
}