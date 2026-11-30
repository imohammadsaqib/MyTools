package com.example.mytools;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {
    ImageView iv;
    ProgressBar p1;
    private int progressStatus = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        iv = findViewById(R.id.imageView);
        p1 = findViewById(R.id.progressBar);

        startLogoAnimation();
        startProgressAndLaunch();
    }

    private void startLogoAnimation() {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(iv, "scaleX", 0.8f, 1.0f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(iv, "scaleY", 0.8f, 1.0f);
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(iv, "alpha", 0.0f, 1.0f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY, fadeIn);
        set.setDuration(1200);
        set.start();
    }

    private void startProgressAndLaunch() {
        Runnable progressRunnable = new Runnable() {
            @Override
            public void run() {
                if (progressStatus < 100) {
                    progressStatus += 1;
                    p1.setProgress(progressStatus);
                    handler.postDelayed(this, 30);
                } else if (!isFinishing() && !isDestroyed()) {
                    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                    Intent i;
                    if (currentUser != null && currentUser.isEmailVerified()) {
                        i = new Intent(MainActivity.this, Fifth.class);
                    } else {
                        i = new Intent(MainActivity.this, Sec.class);
                    }
                    startActivity(i);
                    finish();
                }
            }
        };
        handler.post(progressRunnable);
    }
}