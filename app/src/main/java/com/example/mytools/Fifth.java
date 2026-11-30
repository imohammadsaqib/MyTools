package com.example.mytools;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.firebase.auth.FirebaseAuth;

public class Fifth extends AppCompatActivity {

    private AppCompatButton btnWifi, btnBluetooth, btnTorch, btnBrowser;
    private AppCompatButton btnImageCapture, btnVideoCapture, btnMediaPlayer;
    private AppCompatButton btnCalculator;
    private AppCompatButton btnNextQuiz;
    private TextView tvSignOut;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fifth);

        initViews();
        setupListeners();
    }

    private void initViews() {
        btnWifi = findViewById(R.id.btnWifi);
        btnBluetooth = findViewById(R.id.btnBluetooth);
        btnTorch = findViewById(R.id.btnTorch);
        btnBrowser = findViewById(R.id.btnBrowser);
        btnImageCapture = findViewById(R.id.btnImageCapture);
        btnVideoCapture = findViewById(R.id.btnVideoCapture);
        btnMediaPlayer = findViewById(R.id.btnMediaPlayer);
        btnCalculator = findViewById(R.id.btnCalculator);
        btnNextQuiz = findViewById(R.id.btnNextQuiz);
        tvSignOut = findViewById(R.id.tvSignOut);
    }

    private void setupListeners() {
        btnWifi.setOnClickListener(v ->
                startActivity(new Intent(Fifth.this, Wifi.class)));

        btnBluetooth.setOnClickListener(v ->
                startActivity(new Intent(Fifth.this, Bt.class)));

        btnTorch.setOnClickListener(v ->
                startActivity(new Intent(Fifth.this, Torch.class)));

        btnBrowser.setOnClickListener(v ->
                startActivity(new Intent(Fifth.this, InAppBrowser.class)));

        btnImageCapture.setOnClickListener(v ->
                startActivity(new Intent(Fifth.this, ImageCapture.class)));

        btnVideoCapture.setOnClickListener(v ->
                startActivity(new Intent(Fifth.this, VideoCapture.class)));

        btnMediaPlayer.setOnClickListener(v ->
                startActivity(new Intent(Fifth.this, MediaPlayerActivity.class)));

        btnCalculator.setOnClickListener(v ->
                startActivity(new Intent(Fifth.this, Calc.class)));

        btnNextQuiz.setOnClickListener(v ->
                startActivity(new Intent(Fifth.this, Quiz.class)));

        tvSignOut.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Toast.makeText(Fifth.this, "Signed out successfully", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(Fifth.this, Sec.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}