package com.example.mytools;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

public class ImageCapture extends AppCompatActivity {

    private ImageView imgCaptured;
    private AppCompatButton btnCapturePhoto, btnBack;

    // Camera action launcher
    private final ActivityResultLauncher<Void> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) {
                    imgCaptured.setImageTintList(null); // Clear tint placeholder
                    imgCaptured.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    imgCaptured.setImageBitmap(bitmap);
                }
            });

    // Permission launcher
    private final ActivityResultLauncher<String> requestCameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    takePictureLauncher.launch(null);
                } else {
                    Toast.makeText(this, "Camera permission is required", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_capture);

        initViews();
        setupListeners();
    }

    private void initViews() {
        imgCaptured = findViewById(R.id.imgCaptured);
        btnCapturePhoto = findViewById(R.id.btnCapturePhoto);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupListeners() {
        btnCapturePhoto.setOnClickListener(v -> checkPermissionAndCapture());
        btnBack.setOnClickListener(v -> finish());
    }

    private void checkPermissionAndCapture() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            takePictureLauncher.launch(null);
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }
}