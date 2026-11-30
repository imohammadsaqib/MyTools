package com.example.mytools;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class QuizQ1 extends AppCompatActivity {

    private RadioGroup rgOptions;
    private RadioButton rbOptionB; // Correct answer: Service
    private AppCompatButton btnNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_q1);

        rgOptions = findViewById(R.id.rgOptions);
        rbOptionB = findViewById(R.id.rbOptionB);
        btnNext = findViewById(R.id.btnNext);

        btnNext.setOnClickListener(v -> {
            int selectedId = rgOptions.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show();
                return;
            }

            int score = (selectedId == rbOptionB.getId()) ? 5 : -5;

            Intent intent = new Intent(QuizQ1.this, QuizQ2.class);
            intent.putExtra("SCORE", score);
            startActivity(intent);
            finish();
        });
    }
}