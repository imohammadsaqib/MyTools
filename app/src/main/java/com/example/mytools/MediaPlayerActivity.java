package com.example.mytools;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.util.Locale;

public class MediaPlayerActivity extends AppCompatActivity {

    private ImageButton btnPlayPause, btnRewind, btnForward;
    private SeekBar seekBarAudio;
    private TextView tvTrackStatus, tvCurrentTime, tvTotalTime;
    private AppCompatButton btnBack;

    private MediaPlayer mediaPlayer;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isUserSeeking = false;

    // Runnable to sync progress bar and timestamp with playback
    private final Runnable updateSeekBarRunnable = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && mediaPlayer.isPlaying() && !isUserSeeking) {
                int currentPos = mediaPlayer.getCurrentPosition();
                seekBarAudio.setProgress(currentPos);
                tvCurrentTime.setText(formatTime(currentPos));
                handler.postDelayed(this, 500);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_media_player);

        initViews();
        setupMediaPlayer();
        setupListeners();
    }

    private void initViews() {
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnRewind = findViewById(R.id.btnRewind);
        btnForward = findViewById(R.id.btnForward);
        seekBarAudio = findViewById(R.id.seekBarAudio);
        tvTrackStatus = findViewById(R.id.tvTrackStatus);
        tvCurrentTime = findViewById(R.id.tvCurrentTime);
        tvTotalTime = findViewById(R.id.tvTotalTime);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupMediaPlayer() {
        // Loads "sample_audio.mp3" from res/raw/
        mediaPlayer = MediaPlayer.create(this, R.raw.sample_audio);

        if (mediaPlayer != null) {
            int duration = mediaPlayer.getDuration();
            seekBarAudio.setMax(duration);
            tvTotalTime.setText(formatTime(duration));

            mediaPlayer.setOnCompletionListener(mp -> {
                btnPlayPause.setImageResource(android.R.drawable.ic_media_play);
                tvTrackStatus.setText("Playback completed");
                seekBarAudio.setProgress(0);
                tvCurrentTime.setText("00:00");
                handler.removeCallbacks(updateSeekBarRunnable);
            });
        } else {
            tvTrackStatus.setText("File not found in res/raw/");
            btnPlayPause.setEnabled(false);
            Toast.makeText(this, "Add 'sample_audio.mp3' to res/raw/", Toast.LENGTH_LONG).show();
        }
    }

    private void setupListeners() {
        btnPlayPause.setOnClickListener(v -> togglePlayback());

        btnRewind.setOnClickListener(v -> {
            if (mediaPlayer != null) {
                int newPos = Math.max(mediaPlayer.getCurrentPosition() - 10000, 0);
                mediaPlayer.seekTo(newPos);
                seekBarAudio.setProgress(newPos);
                tvCurrentTime.setText(formatTime(newPos));
            }
        });

        btnForward.setOnClickListener(v -> {
            if (mediaPlayer != null) {
                int newPos = Math.min(mediaPlayer.getCurrentPosition() + 10000, mediaPlayer.getDuration());
                mediaPlayer.seekTo(newPos);
                seekBarAudio.setProgress(newPos);
                tvCurrentTime.setText(formatTime(newPos));
            }
        });

        seekBarAudio.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    tvCurrentTime.setText(formatTime(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                isUserSeeking = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                isUserSeeking = false;
                if (mediaPlayer != null) {
                    mediaPlayer.seekTo(seekBar.getProgress());
                }
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void togglePlayback() {
        if (mediaPlayer == null) return;

        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            btnPlayPause.setImageResource(android.R.drawable.ic_media_play);
            tvTrackStatus.setText("Paused");
            handler.removeCallbacks(updateSeekBarRunnable);
        } else {
            mediaPlayer.start();
            btnPlayPause.setImageResource(android.R.drawable.ic_media_pause);
            tvTrackStatus.setText("Playing");
            handler.post(updateSeekBarRunnable);
        }
    }

    private String formatTime(int millis) {
        int minutes = (millis / 1000) / 60;
        int seconds = (millis / 1000) % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            btnPlayPause.setImageResource(android.R.drawable.ic_media_play);
            tvTrackStatus.setText("Paused");
        }
        handler.removeCallbacks(updateSeekBarRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        handler.removeCallbacks(updateSeekBarRunnable);
    }
}