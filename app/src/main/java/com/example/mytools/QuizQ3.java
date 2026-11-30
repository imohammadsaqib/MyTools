package com.example.mytools;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class QuizQ3 extends AppCompatActivity {

    private RadioGroup rgOptions;
    private RadioButton rbOptionB; // Correct answer: AndroidManifest.xml
    private AppCompatButton btnSubmit;
    private int currentScore = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_q3);

        currentScore = getIntent().getIntExtra("SCORE", 0);

        rgOptions = findViewById(R.id.rgOptions);
        rbOptionB = findViewById(R.id.rbOptionB);
        btnSubmit = findViewById(R.id.btnSubmit);

        btnSubmit.setOnClickListener(v -> {
            int selectedId = rgOptions.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show();
                return;
            }

            int scoreDelta = (selectedId == rbOptionB.getId()) ? 5 : -5;
            int finalScore = currentScore + scoreDelta;

            Intent intent = new Intent(QuizQ3.this, QuizResult.class);
            intent.putExtra("FINAL_SCORE", finalScore);
            startActivity(intent);
            finish();
        });
    }
}