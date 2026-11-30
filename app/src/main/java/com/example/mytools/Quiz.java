package com.example.mytools;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class Quiz extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        AppCompatButton btnStartQuiz = findViewById(R.id.btnStartQuiz);
        AppCompatButton btnBack = findViewById(R.id.btnBack);

        btnStartQuiz.setOnClickListener(v -> {
            Intent intent = new Intent(Quiz.this, QuizQ1.class);
            startActivity(intent);
        });

        btnBack.setOnClickListener(v -> finish());
    }
}