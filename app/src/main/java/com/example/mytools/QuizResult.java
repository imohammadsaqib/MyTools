package com.example.mytools;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class QuizResult extends AppCompatActivity {

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_result);

        int finalScore = getIntent().getIntExtra("FINAL_SCORE", 0);

        TextView tvFinalScore = findViewById(R.id.tvFinalScore);
        TextView tvVerdict = findViewById(R.id.tvVerdict);
        AppCompatButton btnRetake = findViewById(R.id.btnRetake);
        AppCompatButton btnExit = findViewById(R.id.btnExit);

        tvFinalScore.setText("Score: " + finalScore + " / 15");

        if (finalScore >= 5) {
            tvVerdict.setText("Status: PASSED");
            tvVerdict.setTextColor(0xFF10B981); // Emerald green
        } else {
            tvVerdict.setText("Status: FAILED");
            tvVerdict.setTextColor(0xFFEF4444); // Crimson red
        }

        btnRetake.setOnClickListener(v -> {
            Intent intent = new Intent(QuizResult.this, QuizQ1.class);
            startActivity(intent);
            finish();
        });

        btnExit.setOnClickListener(v -> finish());
    }
}